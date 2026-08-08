package com.smartmall.order.dto;

import com.smartmall.common.model.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 订单分页查询参数
 */
@Getter
@Setter
@Schema(description = "订单分页查询参数")
public class OrderQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 订单状态：0-待支付 1-待发货 2-已发货 3-已完成 4-已取消 5-已关闭
     */
    @Schema(description = "订单状态")
    private Integer status;
}
