package com.smartmall.order.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartmall.common.model.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券实体
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("coupon")
public class Coupon extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 优惠券名称
     */
    @TableField("name")
    private String name;

    /**
     * 类型：1-满减券 2-折扣券 3-无门槛券
     */
    @TableField("type")
    private Integer type;

    /**
     * 减免金额（满减/无门槛券）
     */
    @TableField("amount")
    private BigDecimal amount;

    /**
     * 折扣（如 8.80 表示 8.8 折）
     */
    @TableField("discount")
    private BigDecimal discount;

    /**
     * 使用门槛金额（0-无门槛）
     */
    @TableField("min_amount")
    private BigDecimal minAmount;

    /**
     * 发行总量
     */
    @TableField("total_count")
    private Integer totalCount;

    /**
     * 每人限领数量
     */
    @TableField("per_user_limit")
    private Integer perUserLimit;

    /**
     * 生效时间
     */
    @TableField("start_time")
    private LocalDateTime startTime;

    /**
     * 失效时间
     */
    @TableField("end_time")
    private LocalDateTime endTime;

    /**
     * 适用范围：1-全场 2-指定分类 3-指定商品
     */
    @TableField("scope_type")
    private Integer scopeType;

    /**
     * 状态：0-未发布 1-已发布 2-已失效
     */
    @TableField("status")
    private Integer status;
}
