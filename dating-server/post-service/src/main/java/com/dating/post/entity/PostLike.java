package com.dating.post.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 点赞记录表实体.
 * 联合主键 (user_id, post_id) 保证幂等.
 * 状态变更用UPDATE而非DELETE，避免重复INSERT冲突.
 */
@Data
@TableName("post_likes")
public class PostLike {

    /**
     * 用户ID，联合主键.
     */
    private Long userId;

    /**
     * 帖子ID，联合主键.
     */
    private Long postId;

    /**
     * 状态：1=已赞/0=已取消.
     */
    private Integer status;

    /**
     * 创建时间.
     */
    private OffsetDateTime createdAt;

    /**
     * 更新时间.
     */
    private OffsetDateTime updatedAt;
}