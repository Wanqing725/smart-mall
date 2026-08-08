package com.smartmall.order.dto;

import com.smartmall.common.model.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 后台订单分页查询参数
 */
@Getter
@Setter
@Schema(description = "后台订单分页查询参数")
public class OrderAdminQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 订单状态
     */
    @Schema(description = "订单状态")
    private Integer status;

    /**
     * 订单号（模糊）
     */
    @Schema(description = "订单号")
    private String orderNo;
}
