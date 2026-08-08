package com.smartmall.ai.agent;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户意图
 */
@Getter
@AllArgsConstructor
public enum Intent {

    /**
     * 商品推荐
     */
    PRODUCT_RECOMMEND("PRODUCT_RECOMMEND", "商品推荐"),

    /**
     * 商品搜索
     */
    PRODUCT_SEARCH("PRODUCT_SEARCH", "商品搜索"),

    /**
     * 库存查询
     */
    STOCK_QUERY("STOCK_QUERY", "库存查询"),

    /**
     * 订单查询
     */
    ORDER_QUERY("ORDER_QUERY", "订单查询"),

    /**
     * 优惠券查询
     */
    COUPON_QUERY("COUPON_QUERY", "优惠券查询"),

    /**
     * 售后客服
     */
    AFTER_SALE("AFTER_SALE", "售后客服"),

    /**
     * 智能导购
     */
    SHOPPING_GUIDE("SHOPPING_GUIDE", "智能导购");

    /**
     * 提示词模板标识（对应 ai_prompt.code）
     */
    private final String code;

    private final String description;
}
