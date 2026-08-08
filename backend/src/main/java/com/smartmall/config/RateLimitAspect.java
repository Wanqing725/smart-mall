package com.smartmall.config;

import com.smartmall.common.annotation.RateLimit;
import com.smartmall.common.utils.IpUtils;
import com.smartmall.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 接口限流切面（单机固定窗口；集群环境可替换为 Redis 计数）
 */
@Aspect
@Component
public class RateLimitAspect {

    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint joinPoint, RateLimit rateLimit) throws Throwable {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes == null ? null : attributes.getRequest();
        String ip = request == null ? "unknown" : IpUtils.getClientIp(request);
        String key = rateLimit.key() + ":" + ip + ":" + joinPoint.getSignature().toShortString();

        Window window = windows.computeIfAbsent(key, k -> new Window());
        synchronized (window) {
            long now = System.currentTimeMillis();
            if (now - window.start >= rateLimit.window() * 1000) {
                window.start = now;
                window.count = 0;
            }
            if (window.count >= rateLimit.limit()) {
                throw new BusinessException("请求过于频繁，请稍后再试");
            }
            window.count++;
        }
        return joinPoint.proceed();
    }

    /**
     * 固定窗口计数
     */
    private static class Window {
        private long start = System.currentTimeMillis();
        private int count;
    }
}
