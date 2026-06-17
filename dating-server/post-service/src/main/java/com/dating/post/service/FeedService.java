package com.dating.post.service;

import com.dating.post.client.UserClient;
import com.dating.post.config.RedisKeyConfig;
import com.dating.post.entity.Post;
import com.dating.post.entity.PostStats;
import com.dating.post.manager.PostCommentManager;
import com.dating.post.manager.PostLikeManager;
import com.dating.post.manager.PostManager;
import com.dating.post.vo.PostDetailVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Feed 服务.
 * 三路池混合推荐.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FeedService {

    private final PostManager postManager;
    private final PostReadService postReadService;
    private final PostLikeManager likeManager;
    private final PostCommentManager commentManager;
    private final UserClient userClient;
    private final RedisKeyConfig redisKeyConfig;
    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 推荐 Feed（三路混合）.
     *
     * @param userId    用户ID
     * @param cursor    游标
     * @param pageSize  每页数量
     * @return 帖子列表
     */
    public FeedResult getRecommendFeed(Long userId, String cursor, int pageSize) {
        // 解析游标
        int[] offsets = parseCursor(cursor);
        int recOffset = offsets[0];
        int csOffset = offsets[1];

        // 获取用户性别（用于取异性池）
        boolean isMale = userClient.isMale(userId);
        boolean oppositeIsMale = !isMale;

        // 并行三路获取
        List<Long> recommendIds = getRecommendPool(oppositeIsMale, recOffset, pageSize + 10);
        List<Long> friendIds = getFriendTimeline(userId, 5);
        List<Long> coldStartIds = getColdStartPool(oppositeIsMale, csOffset, 10);

        // 布隆过滤去重
        Set<Long> readIds = getReadBloomFilter(userId);
        List<Long> filteredRecommend = recommendIds.stream()
                .filter(id -> !readIds.contains(id))
                .limit(pageSize)
                .collect(Collectors.toList());

        // 混排：位置 1,2,4,5,7,8,9,10 = recommend；位置 3 = friend；位置 6 = cold_start
        List<Long> mixedIds = mixFeed(filteredRecommend, friendIds, coldStartIds, pageSize);

        // 获取帖子详情
        List<PostDetailVO> posts = postReadService.batchGetPosts(mixedIds, userId);

        // 更新已读布隆过滤器
        updateReadBloomFilter(userId, mixedIds);

        // 计算下一页游标
        String nextCursor = recOffset + pageSize + ":" + (csOffset + 1);

        return new FeedResult(posts, nextCursor, posts.size() >= pageSize);
    }

    /**
     * 获取推荐池帖子 ID 列表.
     */
    private List<Long> getRecommendPool(boolean genderPoolIsMale, int offset, int limit) {
        String key = redisKeyConfig.recommendPoolKey(genderPoolIsMale);
        Set<String> ids = stringRedisTemplate.opsForZSet()
                .reverseRange(key, offset, offset + limit - 1);
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return ids.stream().map(Long::parseLong).collect(Collectors.toList());
    }

    /**
     * 获取好友时间线帖子 ID 列表.
     */
    private List<Long> getFriendTimeline(Long userId, int limit) {
        String key = redisKeyConfig.timelineKey(userId);
        Set<String> ids = stringRedisTemplate.opsForZSet()
                .reverseRange(key, 0, limit - 1);
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return ids.stream().map(Long::parseLong).collect(Collectors.toList());
    }

    /**
     * 获取冷启动池帖子 ID 列表.
     */
    private List<Long> getColdStartPool(boolean genderPoolIsMale, int offset, int limit) {
        String key = redisKeyConfig.coldStartPoolKey(genderPoolIsMale);
        Set<String> ids = stringRedisTemplate.opsForZSet()
                .reverseRange(key, offset, offset + limit - 1);
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return ids.stream().map(Long::parseLong).collect(Collectors.toList());
    }

    /**
     * 获取用户已读布隆过滤器.
     */
    private Set<Long> getReadBloomFilter(Long userId) {
        // 简化实现：返回空集合
        // 实际应使用 Redisson BloomFilter
        return Set.of();
    }

    /**
     * 更新已读布隆过滤器.
     */
    private void updateReadBloomFilter(Long userId, List<Long> postIds) {
        // 简化实现：不做任何操作
        // 实际应使用 Redisson BloomFilter.add()
    }

    /**
     * 混排 Feed.
     * 位置 1,2,4,5,7,8,9,10 = recommend
     * 位置 3 = friend
     * 位置 6 = cold_start
     */
    private List<Long> mixFeed(List<Long> recommend, List<Long> friend, 
                               List<Long> coldStart, int pageSize) {
        List<Long> result = new ArrayList<>();
        Set<Long> usedIds = new HashSet<>();
        Set<Long> usedFriendIds = new HashSet<>();

        int recommendIdx = 0;
        int friendIdx = 0;
        int coldStartIdx = 0;

        for (int i = 1; i <= pageSize && recommendIdx < recommend.size(); i++) {
            if (i == 3 && friendIdx < friend.size()) {
                // 第3位强插好友
                result.add(friend.get(friendIdx++));
            } else if (i == 6 && coldStartIdx < coldStart.size()) {
                // 第6位冷启动
                result.add(coldStart.get(coldStartIdx++));
            } else if (recommendIdx < recommend.size()) {
                // 其他位置推荐
                result.add(recommend.get(recommendIdx++));
            }
        }

        return result;
    }

    /**
     * 解析游标.
     */
    private int[] parseCursor(String cursor) {
        if (cursor == null || cursor.isEmpty() || "0:0".equals(cursor)) {
            return new int[]{0, 0};
        }
        String[] parts = cursor.split(":");
        return new int[]{
                Integer.parseInt(parts[0]),
                Integer.parseInt(parts[1])
        };
    }

    /**
     * Feed 结果.
     */
    public record FeedResult(List<PostDetailVO> items, String nextCursor, boolean hasMore) {}
}public class FeedService {
    
}
