-- ============================================================
-- post-service 数据库初始化
-- 作者: detach
-- 日期: 2026-06-16
-- ============================================================

-- 1. 帖子主表
CREATE TABLE posts (
    id BIGSERIAL PRIMARY KEY,
    post_id BIGINT NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    content VARCHAR(1024) NOT NULL,
    status SMALLINT DEFAULT 1,
    deleted SMALLINT DEFAULT 0,
    created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_posts_user_created ON posts(user_id, created_at DESC);
CREATE INDEX idx_posts_status_created ON posts(deleted, status, created_at DESC);

COMMENT ON TABLE posts IS '帖子主表';
COMMENT ON COLUMN posts.post_id IS '雪花ID，跨库稳定的业务主键';
COMMENT ON COLUMN posts.status IS '0=已删/1=正常/2=审核中';

-- 2. 帖子图片表
CREATE TABLE post_images (
    post_id BIGINT NOT NULL,
    sort_order SMALLINT NOT NULL,
    image_key VARCHAR(128) NOT NULL,
    created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (post_id, sort_order)
);

COMMENT ON TABLE post_images IS '帖子图片表';
COMMENT ON COLUMN post_images.image_key IS '对象存储key，不存URL';

-- 3. 帖子计数表
CREATE TABLE post_stats (
    post_id BIGINT PRIMARY KEY,
    like_count INT DEFAULT 0,
    comment_count INT DEFAULT 0,
    updated_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_post_stats_like_count ON post_stats(like_count DESC);
CREATE INDEX idx_post_stats_comment_count ON post_stats(comment_count DESC);

COMMENT ON TABLE post_stats IS '帖子计数底座，只存已刷盘部分';

-- 4. 点赞记录表
CREATE TABLE post_likes (
    user_id BIGINT NOT NULL,
    post_id BIGINT NOT NULL,
    status SMALLINT DEFAULT 1,
    created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, post_id)
);

CREATE INDEX idx_post_likes_post_status ON post_likes(post_id) WHERE status = 1;

COMMENT ON TABLE post_likes IS '点赞幂等记录，status=1已赞/0已取消';
COMMENT ON COLUMN post_likes.user_id IS '联合主键，防止重复点赞';

-- 5. 评论表
CREATE TABLE post_comments (
    id BIGSERIAL PRIMARY KEY,
    comment_id BIGINT NOT NULL UNIQUE,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    root_id BIGINT DEFAULT 0,
    parent_id BIGINT DEFAULT 0,
    reply_to_user_id BIGINT DEFAULT 0,
    content VARCHAR(512) NOT NULL,
    status SMALLINT DEFAULT 1,
    deleted SMALLINT DEFAULT 0,
    created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_post_comments_post_root ON post_comments(post_id, root_id, created_at DESC);
CREATE INDEX idx_post_comments_root ON post_comments(root_id, created_at ASC);

COMMENT ON TABLE post_comments IS '评论表，预留楼中楼字段';
COMMENT ON COLUMN post_comments.root_id IS '根评论ID，自身是根则为0';

-- 6. ShedLock 表（定时任务互斥）
CREATE TABLE shedlock (
    name VARCHAR(64) PRIMARY KEY,
    lock_until TIMESTAMPTZ NOT NULL,
    locked_at TIMESTAMPTZ NOT NULL,
    locked_by VARCHAR(255) NOT NULL
);

COMMENT ON TABLE shedlock IS 'ShedLock定时任务互斥锁表';