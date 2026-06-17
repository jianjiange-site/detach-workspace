package com.dating.post.vo;

import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * 帖子详情 VO.
 */
@Data
@Builder
public class PostDetailVO {

    private Long postId;
    private Long userId;
    private String content;
    private List<String> imageKeys;
    private int likeCount;
    private int commentCount;
    private boolean isLiked;
    private OffsetDateTime createdAt;
}