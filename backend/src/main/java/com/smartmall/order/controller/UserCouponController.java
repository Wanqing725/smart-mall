package com.smartmall.order.controller;

import com.smartmall.common.api.Result;
import com.smartmall.order.service.UserCouponService;
import com.smartmall.order.vo.CouponVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户优惠券接口
 */
@Tag(name = "用户优惠券")
@RestController
@RequestMapping("/api/user/coupon")
@RequiredArgsConstructor
public class UserCouponController {

    private final UserCouponService userCouponService;

    @Operation(summary = "可用优惠券列表")
    @GetMapping("/list")
    public Result<List<CouponVO>> list() {
        return Result.success(userCouponService.listUsable());
    }
}
