package com.smartmall.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单详情视图对象
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订单详情")
public class OrderDetailVO {

    /**
     * 订单ID
     */
    @Schema(description = "订单ID")
    private Long id;

    /**
     * 订单号
     */
    @Schema(description = "订单号")
    private String orderNo;

    /**
     * 状态：0-待支付 1-待发货 2-已发货 3-已完成 4-已取消 5-已关闭
     */
    @Schema(description = "订单状态")
    private Integer status;

    /**
     * 状态描述
     */
    @Schema(description = "状态描述")
    private String statusDesc;

    /**
     * 商品总额
     */
    @Schema(description = "商品总额")
    private BigDecimal totalAmount;

    /**
     * 优惠金额
     */
    @Schema(description = "优惠金额")
    private BigDecimal discountAmount;

    /**
     * 运费
     */
    @Schema(description = "运费")
    private BigDecimal freightAmount;

    /**
     * 实付金额
     */
    @Schema(description = "实付金额")
    private BigDecimal payAmount;

    /**
     * 支付方式
     */
    @Schema(description = "支付方式")
    private Integer payType;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /**
     * 支付时间
     */
    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    /**
     * 收货人姓名（下单快照）
     */
    @Schema(description = "收货人姓名")
    private String receiverName;

    /**
     * 收货人电话（下单快照）
     */
    @Schema(description = "收货人电话")
    private String receiverPhone;

    /**
     * 收货地址（下单快照）
     */
    @Schema(description = "收货地址")
    private String receiverAddress;

    /**
     * 订单备注
     */
    @Schema(description = "订单备注")
    private String remark;

    /**
     * 订单商品列表
     */
    @Schema(description = "订单商品列表")
    private List<OrderItemVO> items = new ArrayList<>();

    /**
     * 支付记录列表
     */
    @Schema(description = "支付记录列表")
    private List<PaymentVO> payments = new ArrayList<>();
}
