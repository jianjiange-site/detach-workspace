package com.dating.post.constant;

/**
 * 错误码定义.
 * 与 proto 中的 code 保持一致.
 */
public interface ErrorCode {

    // 成功
    int OK = 0;

    // 请求错误 4001-4099
    int CONTENT_EMPTY = 4001;
    int CONTENT_TOO_LONG = 4002;
    int IMAGE_COUNT_EXCEED = 4003;
    int IMAGE_KEY_EMPTY = 4004;

    // 资源不存在 4501-4599
    int POST_NOT_FOUND = 4005;
    int COMMENT_NOT_FOUND = 4006;

    // 评论错误 4701-4799
    int COMMENT_CONTENT_EMPTY = 4007;
    int COMMENT_CONTENT_TOO_LONG = 4008;

    // 权限错误 4030
    int FORBIDDEN = 4030;

    // 内部错误 5000
    int INTERNAL_ERROR = 5000;

    // 资源忙
    int RESOURCE_BUSY = 5001;
}