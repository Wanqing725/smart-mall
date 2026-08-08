package com.smartmall.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Collection;

/**
 * 控制器请求日志切面（AOP 日志）
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class LogAspect {

    private final ObjectMapper objectMapper;

    @Around("execution(* com.smartmall..controller..*(..))")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String method = joinPoint.getSignature().toShortString();
        String args = maskArgs(joinPoint.getArgs());
        log.info("请求开始：{} 参数：{}", method, args);
        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Throwable e) {
            log.error("请求异常：{} 耗时：{}ms", method, System.currentTimeMillis() - start, e);
            throw e;
        }
        log.info("请求完成：{} 耗时：{}ms 返回：{}", method, System.currentTimeMillis() - start, describe(result));
        return result;
    }

    /**
     * 参数脱敏序列化（密码/密钥不落日志）
     */
    private String maskArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }
        try {
            String json = objectMapper.writeValueAsString(args);
            return json.replaceAll("(\"(?:oldPassword|newPassword|password|confirmPassword|apiKey|secretKey)\"\\s*:\\s*\")[^\"]*(\")",
                    "$1***$2");
        } catch (Exception e) {
            return "[unserializable]";
        }
    }

    /**
     * 结果摘要
     */
    private String describe(Object result) {
        if (result == null) {
            return "null";
        }
        if (result instanceof SseEmitter) {
            return "SSE";
        }
        if (result instanceof Collection<?> collection) {
            return result.getClass().getSimpleName() + "(size=" + collection.size() + ")";
        }
        String text = String.valueOf(result);
        return text.length() > 300 ? text.substring(0, 300) + "..." : text;
    }
}
