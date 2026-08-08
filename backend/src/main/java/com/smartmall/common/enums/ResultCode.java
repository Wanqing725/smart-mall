package com.smartmall.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 统一响应状态码
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    /**
     * 操作成功
     */
    SUCCESS(200, "操作成功"),

    /**
     * 请求参数错误
     */
    BAD_REQUEST(400, "请求参数错误"),

    /**
     * 未登录或登录已过期
     */
    UNAUTHORIZED(401, "未登录或登录已过期"),

    /**
     * 没有操作权限
     */
    FORBIDDEN(403, "没有操作权限"),

    /**
     * 请求资源不存在
     */
    NOT_FOUND(404, "请求资源不存在"),

    /**
     * 系统繁忙，请稍后重试
     */
    SYSTEM_ERROR(500, "系统繁忙，请稍后重试"),

    /**
     * 业务处理失败
     */
    BUSINESS_ERROR(1001, "业务处理失败");

    private final Integer code;
    private final String message;
}
