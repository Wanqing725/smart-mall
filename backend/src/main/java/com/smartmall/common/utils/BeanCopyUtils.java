package com.smartmall.common.utils;

import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Bean 拷贝工具类：基于 Spring BeanUtils
 * 支持 Entity → VO、DTO → Entity、List 批量转换
 */
public final class BeanCopyUtils {

    private BeanCopyUtils() {
    }

    /**
     * 拷贝为新对象（Entity → VO、DTO → Entity）
     *
     * @param source      源对象
     * @param targetClass 目标类型
     * @param <T>         目标类型
     * @return 目标对象
     */
    public static <T> T copy(Object source, Class<T> targetClass) {
        if (source == null) {
            return null;
        }
        T target = instantiate(targetClass);
        BeanUtils.copyProperties(source, target);
        return target;
    }

    /**
     * 批量拷贝为 List
     *
     * @param sourceList  源对象集合
     * @param targetClass 目标类型
     * @param <T>         目标类型
     * @return 目标对象列表
     */
    public static <T> List<T> copyList(Collection<?> sourceList, Class<T> targetClass) {
        if (sourceList == null || sourceList.isEmpty()) {
            return Collections.emptyList();
        }
        List<T> targetList = new ArrayList<>(sourceList.size());
        for (Object source : sourceList) {
            targetList.add(copy(source, targetClass));
        }
        return targetList;
    }

    /**
     * 拷贝属性到已有目标对象
     *
     * @param source 源对象
     * @param target 目标对象
     */
    public static void copyProperties(Object source, Object target) {
        BeanUtils.copyProperties(source, target);
    }

    private static <T> T instantiate(Class<T> targetClass) {
        try {
            return targetClass.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("实例化目标对象失败：" + targetClass.getName(), e);
        }
    }
}
