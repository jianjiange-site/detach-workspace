package com.dating.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dating.post.entity.PostComment;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 评论 Mapper.
 */
@Mapper
public interface PostCommentMapper extends BaseMapper<PostComment> {

    /**
     * 根据 post_id 和游标分页查询一级评论.
     *
     * @param postId 帖子ID
     * @param cursor 游标（comment_id）
     * @param limit  每页数量
     * @return 评论列表
     */
    List<PostComment> selectByPostIdWithCursor(Long postId, Long cursor, int limit);

    /**
     * 根据 comment_id 查询评论.
     *
     * @param commentId 评论业务主键
     * @return 评论实体
     */
    PostComment selectByCommentId(Long commentId);

    /**
     * 批量查询评论.
     *
     * @param commentIds 评论ID列表
     * @return 评论列表
     */
    List<PostComment> selectBatchByCommentIds(List<Long> commentIds);
}