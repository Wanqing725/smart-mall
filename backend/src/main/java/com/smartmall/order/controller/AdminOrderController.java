package com.smartmall.order.controller;

import com.smartmall.common.api.PageResult;
import com.smartmall.common.api.Result;
import com.smartmall.order.dto.OrderAdminQuery;
import com.smartmall.order.service.OrderService;
import com.smartmall.order.vo.OrderDetailVO;
import com.smartmall.order.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台订单管理接口
 */
@Tag(name = "后台-订单管理")
@RestController
@RequestMapping("/api/admin/order")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    /**
     * 分页查询订单
     */
    @Operation(summary = "分页查询订单")
    @GetMapping("/page")
    public Result<PageResult<OrderVO>> page(@Valid OrderAdminQuery query) {
        return Result.success(orderService.adminPage(query));
    }

    /**
     * 订单详情
     */
    @Operation(summary = "订单详情")
    @GetMapping("/{orderNo}")
    public Result<OrderDetailVO> detail(@PathVariable String orderNo) {
        return Result.success(orderService.adminDetail(orderNo));
    }

    /**
     * 发货
     */
    @Operation(summary = "发货")
    @PostMapping("/{orderNo}/ship")
    public Result<Void> ship(@PathVariable String orderNo) {
        orderService.ship(orderNo);
        return Result.success();
    }

    /**
     * 完成订单
     */
    @Operation(summary = "完成订单")
    @PostMapping("/{orderNo}/complete")
    public Result<Void> complete(@PathVariable String orderNo) {
        orderService.complete(orderNo);
        return Result.success();
    }
}
