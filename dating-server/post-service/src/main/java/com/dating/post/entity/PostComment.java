package com.dating.post.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 评论表实体.
 * 预留楼中楼字段（root_id, parent_id, reply_to_user_id）.
 */
@Data
@TableName("post_comments")
public class PostComment {

    /**
     * 内部物理主键，不对外暴露.
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 雪花ID，业务主键，对外暴露.
     */
    private Long commentId;

    /**
     * 帖子业务主键.
     */
    private Long postId;

    /**
     * 评论用户ID.
     */
    private Long userId;

    /**
     * 根评论ID，一级评论为0.
     */
    private Long rootId;

    /**
     * 直接父评论ID.
     */
    private Long parentId;

    /**
     * 被回复用户ID.
     */
    private Long replyToUserId;

    /**
     * 评论内容，最大512字符.
     */
    private String content;

    /**
     * 状态：1=正常/2=已删.
     */
    private Integer status;

    /**
     * 逻辑删除标记.
     */
    @TableLogic
    private Integer deleted;

    /**
     * 创建时间.
     */
    @TableField(fill = FieldFill.INSERT)
    private OffsetDateTime createdAt;
}