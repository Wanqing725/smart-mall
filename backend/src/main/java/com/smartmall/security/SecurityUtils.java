package com.smartmall.security;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 安全上下文工具类
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * 获取当前登录用户名
     */
    public static String getUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (isInvalid(authentication)) {
            return null;
        }
        return authentication.getName();
    }

    /**
     * 获取当前登录用户ID
     */
    public static Long getUserId() {
        CustomUserDetails userDetails = getCurrentUser();
        return userDetails == null ? null : userDetails.getUserId();
    }

    /**
     * 获取当前登录用户详情
     */
    public static CustomUserDetails getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (isInvalid(authentication) || !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            return null;
        }
        return userDetails;
    }

    private static boolean isInvalid(Authentication authentication) {
        return authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken;
    }
}
