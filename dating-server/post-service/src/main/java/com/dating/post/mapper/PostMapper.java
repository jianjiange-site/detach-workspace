package com.dating.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dating.post.entity.Post;
import org.apache.ibatis.annotations.Mapper;

/**
 * 帖子 Mapper.
 * 一张表一个 Mapper，禁多表 JOIN.
 */
@Mapper
public interface PostMapper extends BaseMapper<Post> {

    /**
     * 根据 post_id 查询帖子（含未删除）.
     *
     * @param postId 业务主键
     * @return 帖子实体
     */
    Post selectByPostId(Long postId);

    /**
     * 根据 user_id 和游标分页查询帖子列表.
     *
     * @param userId 用户ID
     * @param cursor 游标（post_id）
     * @param limit  每页数量
     * @return 帖子列表
     */
    java.util.List<Post> selectByUserIdWithCursor(Long userId, Long cursor, int limit);
}