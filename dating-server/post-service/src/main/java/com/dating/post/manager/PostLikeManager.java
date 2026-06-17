package com.dating.post.manager;

import com.dating.post.config.RedisKeyConfig;
import com.dating.post.constant.LikeStatus;
import com.dating.post.entity.PostLike;
import com.dating.post.mapper.PostLikeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 点赞管理.
 * 处理点赞幂等和 Redis 增量累加.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PostLikeManager {

    private final PostLikeMapper postLikeMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final RedisKeyConfig redisKeyConfig;

    /**
     * 执行点赞/取消点赞.
     * 返回是否真正改变了状态.
     *
     * @param userId 用户ID
     * @param postId 帖子ID
     * @param like   true=点赞，false=取消点赞
     * @return 是否状态改变
     */
    public boolean actionLike(Long userId, Long postId, boolean like) {
        int targetStatus = like ? LikeStatus.LIKED : LikeStatus.UNLIKED;
        
        // 1. 数据库 upsert（幂等）
        int affected = postLikeMapper.upsertLike(userId, postId, targetStatus);
        
        if (affected > 0) {
            // 2. 状态真正改变，累加 Redis 增量
            String incrKey = redisKeyConfig.likeIncrKey(postId);
            int delta = like ? 1 : -1;
            
            // INCR/DECR 是原子操作
            if (like) {
                stringRedisTemplate.opsForValue().increment(incrKey, delta);
            } else {
                stringRedisTemplate.opsForValue().increment(incrKey, delta);
            }
            
            // 3. 标记该 post_id 待刷盘
            stringRedisTemplate.opsForSet().add(redisKeyConfig.updatedSetKey(), postId.toString());
            
            log.info("Like action: userId={} postId={} liked={}", userId, postId, like);
            return true;
        }
        
        // 状态未改变（已是目标状态），幂等返回
        return false;
    }

    /**
     * 检查用户是否已点赞.
     */
    public boolean isLiked(Long userId, Long postId) {
        return postLikeMapper.existsByUserIdAndPostId(userId, postId);
    }

    /**
     * 获取帖子的点赞数（从 Redis 增量计算）.
     */
    public int getIncrLikes(Long postId) {
        String incrKey = redisKeyConfig.likeIncrKey(postId);
        String val = stringRedisTemplate.opsForValue().get(incrKey);
        return val != null ? Integer.parseInt(val) : 0;
    }
}