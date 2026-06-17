package com.dating.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dating.post.entity.PostStats;
import org.apache.ibatis.annotations.Mapper;

/**
 * 帖子计数 Mapper.
 */
@Mapper
public interface PostStatsMapper extends BaseMapper<PostStats> {

    /**
     * 批量查询计数.
     *
     * @param postIds 帖子ID列表
     * @return 计数列表
     */
    java.util.List<PostStats> selectBatchByPostIds(List<Long> postIds);

    /**
     * 增量更新点赞数.
     *
     * @param postId 帖子ID
     * @param delta  增量（正负）
     * @return 影响行数
     */
    int incrLikeCount(Long postId, int delta);

    /**
     * 增量更新评论数.
     *
     * @param postId 帖子ID
     * @param delta  增量（正负）
     * @return 影响行数
     */
    int incrCommentCount(Long postId, int delta);
}