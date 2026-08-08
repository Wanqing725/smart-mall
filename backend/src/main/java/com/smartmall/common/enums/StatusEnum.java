package com.smartmall.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通用启用/禁用状态
 */
@Getter
@AllArgsConstructor
public enum StatusEnum {

    /**
     * 禁用
     */
    DISABLED(0, "禁用"),

    /**
     * 启用
     */
    ENABLED(1, "启用");

    private final Integer code;
    private final String description;
}
