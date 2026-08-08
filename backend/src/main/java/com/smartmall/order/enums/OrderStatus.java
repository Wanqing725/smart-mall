package com.smartmall.order.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 订单状态
 */
@Getter
@AllArgsConstructor
public enum OrderStatus {

    /**
     * 待支付
     */
    PENDING_PAYMENT(0, "待支付"),

    /**
     * 待发货
     */
    PENDING_DELIVERY(1, "待发货"),

    /**
     * 已发货
     */
    SHIPPED(2, "已发货"),

    /**
     * 已完成
     */
    COMPLETED(3, "已完成"),

    /**
     * 已取消
     */
    CANCELLED(4, "已取消"),

    /**
     * 已关闭（超时未支付自动关闭）
     */
    CLOSED(5, "已关闭");

    private final Integer code;
    private final String description;

    /**
     * 根据状态码获取描述
     */
    public static String getDescription(Integer code) {
        for (OrderStatus status : values()) {
            if (status.code.equals(code)) {
                return status.description;
            }
        }
        return null;
    }
}
