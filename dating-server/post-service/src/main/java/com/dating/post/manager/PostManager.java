package com.dating.post.manager;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dating.post.config.RedisKeyConfig;
import com.dating.post.entity.Post;
import com.dating.post.entity.PostImage;
import com.dating.post.entity.PostStats;
import com.dating.post.mapper.PostImageMapper;
import com.dating.post.mapper.PostMapper;
import com.dating.post.mapper.PostStatsMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 帖子数据访问编排.
 * 包装多次 Mapper 调用 + 缓存读写.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PostManager {

    private final PostMapper postMapper;
    private final PostImageMapper postImageMapper;
    private final PostStatsMapper postStatsMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RedisKeyConfig redisKeyConfig;

    /**
     * 根据 post_id 查询帖子.
     */
    public Post getByPostId(Long postId) {
        return postMapper.selectByPostId(postId);
    }

    /**
     * 根据 user_id 查询帖子列表（游标分页）.
     */
    public List<Post> listByUserId(Long userId, Long cursor, int limit) {
        return postMapper.selectByUserIdWithCursor(userId, cursor, limit);
    }

    /**
     * 插入帖子.
     */
    public void insert(Post post) {
        postMapper.insert(post);
    }

    /**
     * 逻辑删除帖子.
     */
    public boolean deleteByPostId(Long postId) {
        Post post = new Post();
        post.setPostId(postId);
        post.setDeleted(1);
        return postMapper.update(null,
                new LambdaQueryWrapper<Post>().eq(Post::getPostId, postId)
                        .set(Post::getDeleted, 1)) > 0;
    }

    /**
     * 查询帖子图片列表.
     */
    public List<PostImage> listImages(Long postId) {
        return postImageMapper.selectByPostId(postId);
    }

    /**
     * 批量插入图片.
     */
    public void insertImages(List<PostImage> images) {
        images.forEach(postImageMapper::insert);
    }

    /**
     * 查询计数（批量）.
     */
    public Map<Long, PostStats> batchGetStats(List<Long> postIds) {
        if (postIds == null || postIds.isEmpty()) {
            return Map.of();
        }
        List<PostStats> statsList = postStatsMapper.selectBatchByPostIds(postIds);
        return statsList.stream()
                .collect(Collectors.toMap(PostStats::getPostId, s -> s));
    }

    /**
     * 查询单个计数.
     */
    public PostStats getStats(Long postId) {
        return postStatsMapper.selectById(postId);
    }

    /**
     * 创建计数记录.
     */
    public void createStats(Long postId) {
        PostStats stats = new PostStats();
        stats.setPostId(postId);
        stats.setLikeCount(0);
        stats.setCommentCount(0);
        postStatsMapper.insert(stats);
    }

    /**
     * 获取实时点赞数（DB底座 + Redis增量）.
     */
    public int getRealTimeLikeCount(Long postId) {
        PostStats stats = postStatsMapper.selectById(postId);
        int baseCount = stats != null ? stats.getLikeCount() : 0;
        
        String incrKey = redisKeyConfig.likeIncrKey(postId);
        String incrStr = (String) redisTemplate.opsForValue().get(incrKey);
        int incr = incrStr != null ? Integer.parseInt(incrStr) : 0;
        
        return baseCount + incr;
    }

    /**
     * 获取实时评论数（DB底座 + Redis增量）.
     */
    public int getRealTimeCommentCount(Long postId) {
        PostStats stats = postStatsMapper.selectById(postId);
        int baseCount = stats != null ? stats.getCommentCount() : 0;
        
        String incrKey = redisKeyConfig.commentIncrKey(postId);
        String incrStr = (String) redisTemplate.opsForValue().get(incrKey);
        int incr = incrStr != null ? Integer.parseInt(incrStr) : 0;
        
        return baseCount + incr;
    }

    /**
     * 查询近3天的帖子（用于 FeedScoreJob）.
     */
    public List<Post> listRecentPosts(int days) {
        return postMapper.selectList(
                new LambdaQueryWrapper<Post>()
                        .eq(Post::getDeleted, 0)
                        .eq(Post::getStatus, 1)
                        .ge(Post::getCreatedAt, 
                                java.time.OffsetDateTime.now().minusDays(days))
                        .orderByDesc(Post::getCreatedAt)
        );
    }
}public class PostManager {
    
}
