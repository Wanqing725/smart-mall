package com.smartmall.common.utils;

import cn.hutool.core.util.StrUtil;
import jakarta.servlet.http.HttpServletRequest;

/**
 * IP 工具类
 */
public final class IpUtils {

    private IpUtils() {
    }

    /**
     * 获取客户端 IP（支持反向代理头）
     *
     * @param request HTTP 请求
     * @return 客户端 IP
     */
    public static String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // X-Forwarded-For 可能为逗号分隔的多个 IP，取第一个
        return StrUtil.isNotBlank(ip) ? ip.split(",")[0].trim() : null;
    }
}
