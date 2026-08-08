package com.smartmall.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 数据统计概览视图对象
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "数据统计概览")
public class StatsOverviewVO {

    @Schema(description = "用户总数")
    private Long totalUsers;

    @Schema(description = "商品总数")
    private Long totalProducts;

    @Schema(description = "分类总数")
    private Long totalCategories;

    @Schema(description = "品牌总数")
    private Long totalBrands;

    @Schema(description = "订单总数")
    private Long totalOrders;

    @Schema(description = "累计销售额")
    private BigDecimal totalSales;

    @Schema(description = "今日新增订单")
    private Long todayOrders;

    @Schema(description = "今日销售额")
    private BigDecimal todaySales;

    @Schema(description = "待支付订单数")
    private Long pendingPaymentOrders;

    @Schema(description = "低库存SKU数（<=5）")
    private Long lowStockSkus;
}
