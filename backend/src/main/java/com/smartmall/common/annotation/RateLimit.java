package com.smartmall.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口限流注解（固定窗口，按 IP + 方法维度）
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {

    /**
     * 窗口内最大请求次数
     */
    int limit() default 10;

    /**
     * 窗口时长（秒）
     */
    long window() default 60;

    /**
     * 自定义 key 前缀
     */
    String key() default "";
}
