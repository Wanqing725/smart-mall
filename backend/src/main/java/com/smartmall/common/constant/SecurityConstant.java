package com.smartmall.common.constant;

/**
 * 安全相关常量
 */
public final class SecurityConstant {

    private SecurityConstant() {
    }

    /**
     * 认证请求头
     */
    public static final String TOKEN_HEADER = "Authorization";

    /**
     * Token 前缀
     */
    public static final String TOKEN_PREFIX = "Bearer ";

    /**
     * 普通用户角色
     */
    public static final String ROLE_USER = "ROLE_USER";

    /**
     * 管理员角色
     */
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
}
