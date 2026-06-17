package com.dating.post.vo;

import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 评论 VO.
 */
@Data
@Builder
public class CommentVO {

    private Long commentId;
    private Long postId;
    private Long userId;
    private String content;
    private OffsetDateTime createdAt;
}