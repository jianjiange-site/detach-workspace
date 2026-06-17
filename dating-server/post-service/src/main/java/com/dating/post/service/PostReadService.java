package com.dating.post.service;

import com.dating.post.entity.Post;
import com.dating.post.entity.PostImage;
import com.dating.post.entity.PostStats;
import com.dating.post.exception.BizException;
import com.dating.post.manager.PostCommentManager;
import com.dating.post.manager.PostLikeManager;
import com.dating.post.manager.PostManager;
import com.dating.post.vo.PostDetailVO;
import com.dating.post.vo.PostItemVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 帖子读服务.
 * 负责获取帖子详情、列表等读操作.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostReadService {

    private final PostManager postManager;
    private final PostLikeManager likeManager;
    private final PostCommentManager commentManager;

    /**
     * 获取帖子详情.
     *
     * @param postId  帖子ID
     * @param userId  当前用户ID（可为null）
     * @return 帖子详情
     */
    public PostDetailVO getPostDetail(Long postId, Long userId) {
        Post post = postManager.getByPostId(postId);
        if (post == null) {
            throw BizException.postNotFound(postId);
        }

        // 获取图片
        List<PostImage> images = postManager.listImages(postId);
        List<String> imageKeys = images.stream()
                .map(PostImage::getImageKey)
                .collect(Collectors.toList());

        // 获取计数（DB底座 + Redis增量）
        int likeCount = postManager.getRealTimeLikeCount(postId);
        int commentCount = postManager.getRealTimeCommentCount(postId);

        // 检查是否已点赞
        boolean isLiked = userId != null && likeManager.isLiked(userId, postId);

        return PostDetailVO.builder()
                .postId(postId)
                .userId(post.getUserId())
                .content(post.getContent())
                .imageKeys(imageKeys)
                .likeCount(likeCount)
                .commentCount(commentCount)
                .isLiked(isLiked)
                .createdAt(post.getCreatedAt())
                .build();
    }

    /**
     * 获取用户的帖子列表（游标分页）.
     *
     * @param userId    用户ID
     * @param cursor    游标（post_id）
     * @param pageSize  每页数量
     * @return 帖子列表
     */
    public List<PostItemVO> listUserPosts(Long userId, Long cursor, int pageSize) {
        List<Post> posts = postManager.listByUserId(userId, cursor, pageSize);
        if (posts.isEmpty()) {
            return List.of();
        }

        List<Long> postIds = posts.stream()
                .map(Post::getPostId)
                .collect(Collectors.toList());

        // 批量获取计数
        Map<Long, PostStats> statsMap = postManager.batchGetStats(postIds);

        return posts.stream()
                .map(post -> {
                    PostStats stats = statsMap.get(post.getPostId());
                    int likes = stats != null ? stats.getLikeCount() : 0;
                    int comments = stats != null ? stats.getCommentCount() : 0;
                    
                    // 加上 Redis 增量
                    likes += likeManager.getIncrLikes(post.getPostId());
                    comments += commentManager.getIncrComments(post.getPostId());

                    return PostItemVO.builder()
                            .postId(post.getPostId())
                            .userId(post.getUserId())
                            .content(post.getContent())
                            .likeCount(likes)
                            .commentCount(comments)
                            .createdAt(post.getCreatedAt())
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * 根据 post_id 列表获取帖子列表.
     * 用于 Feed 组装.
     */
    public List<PostDetailVO> batchGetPosts(List<Long> postIds, Long userId) {
        List<PostDetailVO> result = new ArrayList<>();
        for (Long postId : postIds) {
            try {
                result.add(getPostDetail(postId, userId));
            } catch (BizException e) {
                // 帖子已被删除，跳过
                log.warn("Skip deleted post: postId={}", postId);
            }
        }
        return result;
    }
}