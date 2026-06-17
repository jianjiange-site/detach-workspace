package com.dating.post.service;

import com.dating.post.config.RedisKeyConfig;
import com.dating.post.mapper.PostStatsMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 评论刷盘任务.
 * 每分钟将 Redis 增量刷到 PG.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CommentFlushJob {

    private final StringRedisTemplate stringRedisTemplate;
    private final RedisKeyConfig redisKeyConfig;
    private final PostStatsMapper postStatsMapper;

    /**
     * 评论刷盘.
     * 每 60 秒执行一次，使用 ShedLock 防止多实例重复执行.
     */
    @Scheduled(fixedRate = 60_000)
    @SchedulerLock(name = "post.commentFlush",
            lockAtMostFor = "PT2M",
            lockAtLeastFor = "PT5S")
    public void flushComments() {
        try {
            // 1. 从待刷盘集合中随机取 100 个 post_id
            String updatedSetKey = redisKeyConfig.updatedSetKey();
            var postIds = stringRedisTemplate.opsForSet()
                    .distinctRandomMembers(updatedSetKey, 100);
            
            if (postIds == null || postIds.isEmpty()) {
                log.info("Comment flush: no posts to process");
                return;
            }

            int processed = 0;
            for (String postIdStr : postIds) {
                Long postId = Long.parseLong(postIdStr);
                
                // 2. Lua 原子获取增量并归零
                String incrKey = redisKeyConfig.commentIncrKey(postId);
                String deltaStr = stringRedisTemplate.opsForValue().getAndSet(incrKey, "0");
                
                if (deltaStr == null || "0".equals(deltaStr)) {
                    // 没有增量，从待刷盘集合移除
                    stringRedisTemplate.opsForSet().remove(updatedSetKey, postIdStr);
                    continue;
                }

                int delta = Integer.parseInt(deltaStr);
                
                // 3. 增量更新 PG
                int updated = postStatsMapper.incrCommentCount(postId, delta);
                if (updated > 0) {
                    processed++;
                    // 4. 从待刷盘集合移除
                    stringRedisTemplate.opsForSet().remove(updatedSetKey, postIdStr);
                }
            }

            log.info("Comment flush completed, processed={} total={}", processed, postIds.size());
        } catch (Exception e) {
            log.error("Comment flush failed", e);
        }
    }
}