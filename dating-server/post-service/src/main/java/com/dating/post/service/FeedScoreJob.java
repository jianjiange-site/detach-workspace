package com.dating.post.service;

import com.dating.post.client.UserClient;
import com.dating.post.config.RedisKeyConfig;
import com.dating.post.entity.Post;
import com.dating.post.entity.PostStats;
import com.dating.post.manager.PostCommentManager;
import com.dating.post.manager.PostLikeManager;
import com.dating.post.manager.PostManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Feed 分数重建任务.
 * 每 5 分钟重建推荐池.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FeedScoreJob {

    private static final int POOL_SIZE = 3000;
    private static final int CANDIDATE_DAYS = 3;

    private final PostManager postManager;
    private final PostLikeManager likeManager;
    private final PostCommentManager commentManager;
    private final UserClient userClient;
    private final RedisKeyConfig redisKeyConfig;
    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 重建推荐池.
     * 每 5 分钟全量重建，按 Hacker News 变体打分.
     */
    @Scheduled(fixedRate = 300_000)
    @SchedulerLock(name = "post.feedScore",
            lockAtMostFor = "PT5M",
            lockAtLeastFor = "PT30S")
    public void rebuildRecommendPool() {
        try {
            long start = System.currentTimeMillis();
            
            // 1. 捞取近 3 天所有帖子
            List<Post> recentPosts = postManager.listRecentPosts(CANDIDATE_DAYS);
            if (recentPosts.isEmpty()) {
                log.info("FeedScore: no recent posts");
                return;
            }

            // 2. 批量获取计数
            List<Long> postIds = recentPosts.stream()
                    .map(Post::getPostId)
                    .collect(Collectors.toList());
            Map<Long, PostStats> statsMap = postManager.batchGetStats(postIds);

            // 3. 批量获取性别
            List<Long> userIds = recentPosts.stream()
                    .map(Post::getUserId)
                    .distinct()
                    .collect(Collectors.toList());
            Map<Long, Boolean> genderMap = userClient.getGenders(userIds);

            // 4. 内存打分 + 性别分桶
            List<ScoredPost> malePosts = new java.util.ArrayList<>();
            List<ScoredPost> femalePosts = new java.util.ArrayList<>();

            for (Post post : recentPosts) {
                PostStats stats = statsMap.get(post.getPostId());
                int likes = stats != null ? stats.getLikeCount() : 0;
                int comments = stats != null ? stats.getCommentCount() : 0;

                // 加上 Redis 增量
                likes += likeManager.getIncrLikes(post.getPostId());
                comments += commentManager.getIncrComments(post.getPostId());

                // Hacker News 变体打分
                double score = calculateScore(likes, comments, post.getCreatedAt().toEpochSecond());

                Boolean isMale = genderMap.get(post.getUserId());
                if (isMale == null) {
                    isMale = userId % 2 == 0;  // fallback
                }

                ScoredPost sp = new ScoredPost(post.getPostId(), score);
                if (isMale) {
                    malePosts.add(sp);
                } else {
                    femalePosts.add(sp);
                }
            }

            // 5. 排序并取前 3000
            malePosts.sort((a, b) -> Double.compare(b.score, a.score));
            femalePosts.sort((a, b) -> Double.compare(b.score, a.score));

            // 6. 写入影子 key
            String maleTmpKey = redisKeyConfig.recommendPoolKey(true) + ":tmp";
            String femaleTmpKey = redisKeyConfig.recommendPoolKey(false) + ":tmp";
            
            stringRedisTemplate.delete(maleTmpKey);
            stringRedisTemplate.delete(femaleTmpKey);

            writeToPool(maleTmpKey, malePosts.stream().limit(POOL_SIZE).toList());
            writeToPool(femaleTmpKey, femalePosts.stream().limit(POOL_SIZE).toList());

            // 7. 原子 RENAME
            stringRedisTemplate.rename(maleTmpKey, redisKeyConfig.recommendPoolKey(true));
            stringRedisTemplate.rename(femaleTmpKey, redisKeyConfig.recommendPoolKey(false));

            long duration = System.currentTimeMillis() - start;
            log.info("Feed pool rebuilt, candidates={} male={} female={} duration={}ms",
                    recentPosts.size(), malePosts.size(), femalePosts.size(), duration);
        } catch (Exception e) {
            log.error("Feed score job failed", e);
        }
    }

    /**
     * Hacker News 变体打分.
     */
    private double calculateScore(int likes, int comments, long createdAtEpoch) {
        double hoursDiff = (System.currentTimeMillis() / 1000.0 - createdAtEpoch) / 3600.0;
        return (10.0 + likes + 3.0 * comments) / Math.pow(hoursDiff + 2, 1.5);
    }

    /**
     * 写入池.
     */
    private void writeToPool(String key, List<ScoredPost> posts) {
        for (ScoredPost sp : posts) {
            stringRedisTemplate.opsForZSet().add(key, sp.postId.toString(), sp.score);
        }
        stringRedisTemplate.expire(key, Duration.ofDays(7));
    }

    /**
     * 带分数的帖子.
     */
    private record ScoredPost(Long postId, double score) {}
}public class FeedScoreJob {
    
}
