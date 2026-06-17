package com.dating.post.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 帖子计数表实体.
 * 只存储已刷盘的计数，实时值 = 底座 + Redis增量.
 */
@Data
@TableName("post_stats")
public class PostStats {

    /**
     * 帖子业务主键.
     */
    @TableId(type = IdType.INPUT)
    private Long postId;

    /**
     * 已刷盘的点赞数.
     */
    private Integer likeCount;

    /**
     * 已刷盘的评论数.
     */
    private Integer commentCount;

    /**
     * 更新时间.
     */
    private OffsetDateTime updatedAt;
}