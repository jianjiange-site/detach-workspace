package com.dating.post.exception;

import com.dating.post.constant.ErrorCode;
import lombok.Getter;

/**
 * 业务异常.
 * 所有业务异常统一使用此类.
 */
@Getter
public class BizException extends RuntimeException {

    private final int code;
    private final String message;

    public BizException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public static BizException contentEmpty() {
        return new BizException(ErrorCode.CONTENT_EMPTY, "内容不能为空");
    }

    public static BizException contentTooLong() {
        return new BizException(ErrorCode.CONTENT_TOO_LONG, "内容不能超过1024字符");
    }

    public static BizException imageCountExceed() {
        return new BizException(ErrorCode.IMAGE_COUNT_EXCEED, "图片不能超过9张");
    }

    public static BizException imageKeyEmpty() {
        return new BizException(ErrorCode.IMAGE_KEY_EMPTY, "图片key不能为空");
    }

    public static BizException postNotFound(Long postId) {
        return new BizException(ErrorCode.POST_NOT_FOUND, "帖子不存在: " + postId);
    }

    public static BizException commentNotFound(Long commentId) {
        return new BizException(ErrorCode.COMMENT_NOT_FOUND, "评论不存在: " + commentId);
    }

    public static BizException commentContentEmpty() {
        return new BizException(ErrorCode.COMMENT_CONTENT_EMPTY, "评论内容不能为空");
    }

    public static BizException commentContentTooLong() {
        return new BizException(ErrorCode.COMMENT_CONTENT_TOO_LONG, "评论内容不能超过512字符");
    }

    public static BizException forbidden() {
        return new BizException(ErrorCode.FORBIDDEN, "权限不足");
    }

    public static BizException resourceBusy() {
        return new BizException(ErrorCode.RESOURCE_BUSY, "请稍后重试");
    }

    public static BizException internalError(String message) {
        return new BizException(ErrorCode.INTERNAL_ERROR, message);
    }
}