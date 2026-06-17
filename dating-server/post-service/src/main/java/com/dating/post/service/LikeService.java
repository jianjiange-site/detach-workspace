package com.dating.post.service;

import com.dating.post.entity.Post;
import com.dating.post.exception.BizException;
import com.dating.post.manager.PostLikeManager;
import com.dating.post.manager.PostManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 点赞服务.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LikeService {

    private final PostManager postManager;
    private final PostLikeManager likeManager;

    /**
     * 点赞/取消点赞.
     *
     * @param userId  用户ID
     * @param postId  帖子ID
     * @param like    true=点赞，false=取消点赞
     * @return 是否成功
     */
    public boolean actionLike(Long userId, Long postId, boolean like) {
        // 检查帖子是否存在
        Post post = postManager.getByPostId(postId);
        if (post == null) {
            throw BizException.postNotFound(postId);
        }

        // 执行点赞
        return likeManager.actionLike(userId, postId, like);
    }
}public class LikeService {
    
}
