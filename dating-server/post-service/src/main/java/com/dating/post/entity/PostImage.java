package com.dating.post.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 帖子图片表实体.
 * 联合主键 (post_id, sort_order).
 */
@Data
@TableName("post_images")
public class PostImage {

    /**
     * 帖子业务主键.
     */
    private Long postId;

    /**
     * 图片排序序号，0-8.
     */
    private Short sortOrder;

    /**
     * 对象存储key，不存储完整URL.
     */
    private String imageKey;

    /**
     * 创建时间.
     */
    private OffsetDateTime createdAt;
}