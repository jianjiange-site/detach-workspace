package com.dating.post.manager;

import com.dating.post.config.RedisKeyConfig;
import com.dating.post.entity.PostComment;
import com.dating.post.mapper.PostCommentMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 评论管理.
 * 处理评论 ZSet 窗口和增量计数.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PostCommentManager {

    private static final int MAX_COMMENTS_IN_ZSET = 200;

    private final PostCommentMapper postCommentMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final RedisKeyConfig redisKeyConfig;

    /**
     * 创建评论.
     *
     * @param comment 评论实体
     */
    public void createComment(PostComment comment) {
        // 1. 插入数据库
        postCommentMapper.insert(comment);
        
        // 2. 加入 Redis ZSet（score = commentId，用于游标分页）
        String zsetKey = redisKeyConfig.commentsKey(comment.getPostId());
        stringRedisTemplate.opsForZSet().add(zsetKey, 
                comment.getCommentId().toString(), comment.getCommentId());
        
        // 3. 裁剪到 200 条
        Long size = stringRedisTemplate.opsForZSet().size(zsetKey);
        if (size != null && size > MAX_COMMENTS_IN_ZSET) {
            stringRedisTemplate.opsForZSet().removeRange(zsetKey, 0, size - MAX_COMMENTS_IN_ZSET - 1);
        }
        
        // 4. 增量计数
        String incrKey = redisKeyConfig.commentIncrKey(comment.getPostId());
        stringRedisTemplate.opsForValue().increment(incrKey, 1);
        
        // 5. 标记待刷盘
        stringRedisTemplate.opsForSet().add(redisKeyConfig.updatedSetKey(), comment.getPostId().toString());
    }

    /**
     * 获取评论列表（优先从 ZSet，ZSet 空则回源 DB）.
     */
    public List<PostComment> listComments(Long postId, Long cursor, int limit) {
        String zsetKey = redisKeyConfig.commentsKey(postId);
        
        // 1. 尝试从 ZSet 获取
        if (cursor > 0) {
            // 反向获取（comment_id < cursor）
            var results = stringRedisTemplate.opsForZSet()
                    .reverseRangeByScore(zsetKey, 0, cursor - 1, 0, limit);
            if (results != null && !results.isEmpty()) {
                List<Long> commentIds = results.stream()
                        .map(Long::parseLong)
                        .toList();
                return postCommentMapper.selectBatchByCommentIds(commentIds);
            }
        }
        
        // 2. ZSet 空或首次查询，回源 DB
        return postCommentMapper.selectByPostIdWithCursor(postId, cursor, limit);
    }

    /**
     * 根据 comment_id 查询评论.
     */
    public PostComment getByCommentId(Long commentId) {
        return postCommentMapper.selectByCommentId(commentId);
    }

    /**
     * 逻辑删除评论.
     */
    public boolean deleteByCommentId(Long commentId, Long postId) {
        int updated = postCommentMapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<
                        com.dating.post.entity.PostComment>()
                        .eq(com.dating.post.entity.PostComment::getCommentId, commentId)
                        .set(com.dating.post.entity.PostComment::getDeleted, 1)
                        .set(com.dating.post.entity.PostComment::getStatus, 2));
        
        if (updated > 0) {
            // 从 ZSet 移除
            stringRedisTemplate.opsForZSet()
                    .remove(redisKeyConfig.commentsKey(postId), commentId.toString());
            
            // 减量计数
            String incrKey = redisKeyConfig.commentIncrKey(postId);
            stringRedisTemplate.opsForValue().increment(incrKey, -1);
            
            // 标记待刷盘
            stringRedisTemplate.opsForSet().add(redisKeyConfig.updatedSetKey(), postId.toString());
            
            return true;
        }
        return false;
    }

    /**
     * 获取 Redis 增量评论数.
     */
    public int getIncrComments(Long postId) {
        String incrKey = redisKeyConfig.commentIncrKey(postId);
        String val = stringRedisTemplate.opsForValue().get(incrKey);
        return val != null ? Integer.parseInt(val) : 0;
    }
}