package com.smartmall.order.controller;

import com.smartmall.common.api.PageResult;
import com.smartmall.common.api.Result;
import com.smartmall.order.dto.OrderCreateDTO;
import com.smartmall.order.dto.OrderPreviewDTO;
import com.smartmall.order.dto.OrderQuery;
import com.smartmall.order.service.OrderService;
import com.smartmall.order.vo.OrderDetailVO;
import com.smartmall.order.vo.OrderPreviewVO;
import com.smartmall.order.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单接口
 */
@Tag(name = "订单")
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 下单
     */
    @Operation(summary = "下单")
    @PostMapping
    public Result<OrderVO> create(@RequestBody @Valid OrderCreateDTO dto) {
        return Result.success(orderService.create(dto));
    }

    /**
     * 订单预览
     */
    @Operation(summary = "订单预览")
    @PostMapping("/preview")
    public Result<OrderPreviewVO> preview(@RequestBody @Valid OrderPreviewDTO dto) {
        return Result.success(orderService.preview(dto));
    }

    /**
     * 我的订单
     */
    @Operation(summary = "我的订单")
    @GetMapping("/page")
    public Result<PageResult<OrderVO>> page(@Valid OrderQuery query) {
        return Result.success(orderService.page(query));
    }

    /**
     * 订单详情
     */
    @Operation(summary = "订单详情")
    @GetMapping("/{orderNo}")
    public Result<OrderDetailVO> detail(@PathVariable String orderNo) {
        return Result.success(orderService.detail(orderNo));
    }

    /**
     * 模拟支付
     */
    @Operation(summary = "模拟支付")
    @PostMapping("/{orderNo}/pay")
    public Result<Void> pay(@PathVariable String orderNo) {
        orderService.pay(orderNo);
        return Result.success("支付成功", null);
    }

    /**
     * 取消订单
     */
    @Operation(summary = "取消订单")
    @PostMapping("/{orderNo}/cancel")
    public Result<Void> cancel(@PathVariable String orderNo) {
        orderService.cancel(orderNo);
        return Result.success();
    }
}
