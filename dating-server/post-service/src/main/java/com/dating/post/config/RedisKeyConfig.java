package com.dating.post.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Redis Key 前缀配置.
 * 统一注入，防止硬编码.
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "app.cache")
public class RedisKeyConfig {

    /**
     * Redis key 前缀，默认为 detach.
     */
    private String keyPrefix = "detach";

    /**
     * 帖子详情缓存 key.
     */
    public String postDetailKey(Long postId) {
        return keyPrefix + ":post:detail:" + postId;
    }

    /**
     * 点赞增量 key.
     */
    public String likeIncrKey(Long postId) {
        return keyPrefix + ":post:stat:incr:" + postId + ":likes";
    }

    /**
     * 评论增量 key.
     */
    public String commentIncrKey(Long postId) {
        return keyPrefix + ":post:stat:incr:" + postId + ":comments";
    }

    /**
     * 评论 ZSet key.
     */
    public String commentsKey(Long postId) {
        return keyPrefix + ":post:comments:" + postId;
    }

    /**
     * 待刷盘帖子集合 key.
     */
    public String updatedSetKey() {
        return keyPrefix + ":post:updated_set";
    }

    /**
     * 用户时间线 key.
     */
    public String timelineKey(Long userId) {
        return keyPrefix + ":user:timeline:" + userId;
    }

    /**
     * 推荐池 key（按性别）.
     */
    public String recommendPoolKey(boolean isMale) {
        return keyPrefix + ":feed:pool:recommend:" + (isMale ? "male" : "female");
    }

    /**
     * 冷启动池 key（按性别）.
     */
    public String coldStartPoolKey(boolean isMale) {
        return keyPrefix + ":feed:cold_start:pool:" + (isMale ? "male" : "female");
    }

    /**
     * 用户已读布隆过滤器 key.
     */
    public String readBloomKey(Long userId) {
        return keyPrefix + ":user:read:bloom:" + userId;
    }

    /**
     * 分布式锁 key.
     */
    public String lockKey(String resource) {
        return keyPrefix + ":lock:post:" + resource;
    }
}