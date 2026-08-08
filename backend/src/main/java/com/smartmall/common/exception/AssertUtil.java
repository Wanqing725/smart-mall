package com.smartmall.common.exception;

import cn.hutool.core.util.StrUtil;
import com.smartmall.exception.BusinessException;

/**
 * 断言工具：校验失败直接抛出 BusinessException
 */
public final class AssertUtil {

    private AssertUtil() {
    }

    /**
     * 断言对象不为空
     *
     * @param object  对象
     * @param message 失败提示
     */
    public static void notNull(Object object, String message) {
        if (object == null) {
            throw new BusinessException(message);
        }
    }

    /**
     * 断言表达式为真
     *
     * @param expression 表达式
     * @param message    失败提示
     */
    public static void isTrue(boolean expression, String message) {
        if (!expression) {
            throw new BusinessException(message);
        }
    }

    /**
     * 断言字符串不为空
     *
     * @param text    字符串
     * @param message 失败提示
     */
    public static void notBlank(CharSequence text, String message) {
        if (StrUtil.isBlank(text)) {
            throw new BusinessException(message);
        }
    }
}
