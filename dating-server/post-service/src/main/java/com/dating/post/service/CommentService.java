package com.dating.post.service;

import com.dating.post.entity.Post;
import com.dating.post.entity.PostComment;
import com.dating.post.exception.BizException;
import com.dating.post.manager.PostCommentManager;
import com.dating.post.manager.PostManager;
import com.dating.post.vo.CommentVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 评论服务.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommentService {

    private final PostManager postManager;
    private final PostCommentManager commentManager;

    /**
     * 创建评论.
     *
     * @param userId  用户ID
     * @param postId  帖子ID
     * @param content 评论内容
     * @return commentId
     */
    public long createComment(Long userId, Long postId, String content) {
        // 1. 检查帖子是否存在
        Post post = postManager.getByPostId(postId);
        if (post == null) {
            throw BizException.postNotFound(postId);
        }

        // 2. 校验内容
        if (content == null || content.isBlank()) {
            throw BizException.commentContentEmpty();
        }
        if (content.length() > 512) {
            throw BizException.commentContentTooLong();
        }

        // 3. 生成雪花ID
        long commentId = System.currentTimeMillis() * 1000 + (long) (Math.random() * 1000);

        // 4. 创建评论（全部是一级评论，root_id = 0）
        PostComment comment = new PostComment();
        comment.setCommentId(commentId);
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setRootId(0L);
        comment.setParentId(0L);
        comment.setReplyToUserId(0L);
        comment.setContent(content);
        comment.setStatus(1);
        comment.setDeleted(0);

        commentManager.createComment(comment);

        log.info("Comment created: commentId={} postId={} userId={}", commentId, postId, userId);
        return commentId;
    }

    /**
     * 获取评论列表（游标分页）.
     *
     * @param postId   帖子ID
     * @param cursor   游标（comment_id）
     * @param pageSize 每页数量
     * @return 评论列表
     */
    public List<CommentVO> listComments(Long postId, Long cursor, int pageSize) {
        List<PostComment> comments = commentManager.listComments(postId, cursor, pageSize);
        return comments.stream()
                .map(c -> CommentVO.builder()
                        .commentId(c.getCommentId())
                        .postId(c.getPostId())
                        .userId(c.getUserId())
                        .content(c.getContent())
                        .createdAt(c.getCreatedAt())
                        .build())
                .toList();
    }

    /**
     * 删除评论.
     *
     * @param userId    用户ID（必须为评论作者）
     * @param commentId 评论ID
     * @return 是否成功
     */
    public boolean deleteComment(Long userId, Long commentId) {
        PostComment comment = commentManager.getByCommentId(commentId);
        if (comment == null) {
            throw BizException.commentNotFound(commentId);
        }
        if (!comment.getUserId().equals(userId)) {
            throw BizException.forbidden();
        }

        return commentManager.deleteByCommentId(commentId, comment.getPostId());
    }
}