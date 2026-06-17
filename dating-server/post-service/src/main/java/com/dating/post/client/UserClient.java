package com.dating.post.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * User-service gRPC 客户端.
 * 用于获取用户信息（好友列表、性别等）.
 */
@Slf4j
@Component
public class UserClient {

    /**
     * 获取用户的好友列表.
     * 暂时返回空列表（桩实现），等 user-service 实现后替换.
     *
     * @param userId 用户ID
     * @return 好友用户ID列表
     */
    public List<Long> getFriendUserIds(Long userId) {
        // TODO: 等 user-service 实现后，通过 gRPC 获取
        log.info("UserClient.getFriendUserIds: userId={}, returning empty (stub)", userId);
        return List.of();
    }

    /**
     * 判断用户是否为男性.
     * 使用 Caffeine 30秒本地缓存.
     *
     * @param userId 用户ID
     * @return true=男，false=女
     */
    @Cacheable(value = "gender", key = "#userId", cacheManager = "caffeineCacheManager")
    public boolean isMale(Long userId) {
        // TODO: 等 user-service 实现后，通过 gRPC 获取
        // 暂时用 userId 奇偶性模拟测试
        boolean isMale = userId % 2 == 0;
        log.info("UserClient.isMale: userId={}, returning {} (stub)", userId, isMale);
        return isMale;
    }

    /**
     * 批量获取用户性别.
     *
     * @param userIds 用户ID列表
     * @return userId -> isMale 映射
     */
    @Cacheable(value = "genders", key = "#userIds", cacheManager = "caffeineCacheManager")
    public Map<Long, Boolean> getGenders(List<Long> userIds) {
        // TODO: 等 user-service 实现后，通过 gRPC 批量获取
        log.info("UserClient.getGenders: userIds size={}, returning stub", userIds.size());
        return userIds.stream()
                .collect(java.util.stream.Collectors.toMap(
                        id -> id,
                        id -> id % 2 == 0  // 模拟
                ));
    }
}