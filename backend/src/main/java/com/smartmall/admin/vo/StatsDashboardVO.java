package com.smartmall.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Dashboard 统计视图对象
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dashboard 统计")
public class StatsDashboardVO {

    @Schema(description = "今日订单")
    private Long todayOrders;

    @Schema(description = "今日销售额")
    private BigDecimal todaySales;

    @Schema(description = "今日活跃用户")
    private Long activeUsers;

    @Schema(description = "AI 调用次数")
    private Long aiCalls;

    @Schema(description = "Token 消耗")
    private Long tokenUsage;

    @Schema(description = "热门商品")
    private List<Map<String, Object>> hotProducts;
}
