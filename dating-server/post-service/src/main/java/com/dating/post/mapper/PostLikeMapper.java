package com.dating.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dating.post.entity.PostLike;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 点赞记录 Mapper.
 * 包含 upsert 逻辑保证幂等.
 */
@Mapper
public interface PostLikeMapper extends BaseMapper<PostLike> {

    /**
     * 幂等 upsert 点赞记录.
     * 使用 ON CONFLICT 保证 (user_id, post_id) 唯一.
     *
     * @param userId  用户ID
     * @param postId  帖子ID
     * @param status  状态：1=已赞/0=已取消
     * @return 影响行数（0=已是目标状态，1=状态改变）
     */
    @Update("""
        INSERT INTO post_likes (user_id, post_id, status, created_at, updated_at)
        VALUES (#{userId}, #{postId}, #{status}, NOW(), NOW())
        ON CONFLICT (user_id, post_id)
        DO UPDATE SET status = EXCLUDED.status, updated_at = NOW()
        WHERE post_likes.status <> EXCLUDED.status
        """)
    int upsertLike(@Param("userId") Long userId, @Param("postId") Long postId, @Param("status") Integer status);

    /**
     * 检查用户是否已点赞.
     *
     * @param userId 用户ID
     * @param postId 帖子ID
     * @return 是否已点赞
     */
    boolean existsByUserIdAndPostId(@Param("userId") Long userId, @Param("postId") Long postId);
}