package com.dating.post.service;

import com.dating.post.client.UserClient;
import com.dating.post.config.RedisKeyConfig;
import com.dating.post.entity.Post;
import com.dating.post.entity.PostImage;
import com.dating.post.entity.PostStats;
import com.dating.post.exception.BizException;
import com.dating.post.manager.PostCommentManager;
import com.dating.post.manager.PostManager;
import com.dating.post.vo.PostDetailVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 帖子写服务.
 * 负责发帖、删帖等写操作.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostWriteService {

    private final PostManager postManager;
    private final PostCommentManager commentManager;
    private final UserClient userClient;
    private final RedisKeyConfig redisKeyConfig;
    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 创建帖子.
     *
     * @param userId    用户ID
     * @param content    内容
     * @param imageKeys  图片key列表
     * @return postId
     */
    @Transactional(rollbackFor = Exception.class)
    public long createPost(Long userId, String content, List<String> imageKeys) {
        // 1. 参数校验
        if (content == null || content.isBlank()) {
            throw BizException.contentEmpty();
        }
        if (content.length() > 1024) {
            throw BizException.contentTooLong();
        }
        if (imageKeys != null && imageKeys.size() > 9) {
            throw BizException.imageCountExceed();
        }

        // 2. 生成雪花ID
        long postId = generatePostId();

        // 3. 插入帖子主表
        Post post = new Post();
        post.setPostId(postId);
        post.setUserId(userId);
        post.setContent(content);
        post.setStatus(1);
        post.setDeleted(0);
        postManager.insert(post);

        // 4. 插入图片
        if (imageKeys != null && !imageKeys.isEmpty()) {
            for (int i = 0; i < imageKeys.size(); i++) {
                PostImage image = new PostImage();
                image.setPostId(postId);
                image.setSortOrder((short) i);
                image.setImageKey(imageKeys.get(i));
                postManager.insertImages(List.of(image));
            }
        }

        // 5. 创建计数记录
        postManager.createStats(postId);

        // 6. 加入冷启动池（同步）
        boolean isMale = userClient.isMale(userId);
        String coldStartKey = redisKeyConfig.coldStartPoolKey(isMale);
        stringRedisTemplate.opsForZSet().add(coldStartKey, 
                String.valueOf(postId), System.currentTimeMillis() / 1000.0);

        log.info("Post created: postId={} userId={} images={}", postId, userId, 
                imageKeys != null ? imageKeys.size() : 0);
        return postId;
    }

    /**
     * 删除帖子.
     *
     * @param userId 用户ID（必须为帖子作者）
     * @param postId 帖子ID
     */
    public boolean deletePost(Long userId, Long postId) {
        Post post = postManager.getByPostId(postId);
        if (post == null) {
            throw BizException.postNotFound(postId);
        }
        if (!post.getUserId().equals(userId)) {
            throw BizException.forbidden();
        }

        // 逻辑删除
        boolean deleted = postManager.deleteByPostId(postId);

        if (deleted) {
            // 删除缓存
            stringRedisTemplate.delete(redisKeyConfig.postDetailKey(postId));
            
            // 从冷启动池移除
            boolean isMale = userClient.isMale(userId);
            stringRedisTemplate.opsForZSet()
                    .remove(redisKeyConfig.coldStartPoolKey(isMale), postId.toString());
            
            // 标记待刷盘
            stringRedisTemplate.opsForSet()
                    .add(redisKeyConfig.updatedSetKey(), postId.toString());
        }

        log.info("Post deleted: postId={} userId={}", postId, userId);
        return deleted;
    }

    /**
     * 生成雪花ID.
     * 实际项目中应使用 SnowflakeIdGenerator.
     */
    private long generatePostId() {
        // 简单实现：时间戳 + 随机数
        // 实际应使用 Twitter Snowflake 算法
        return System.currentTimeMillis() * 1000 + (long) (Math.random() * 1000);
    }
}