package com.smartmall.order.service;

import com.smartmall.order.vo.CouponVO;

import java.util.List;

/**
 * 用户优惠券服务
 */
public interface UserCouponService {

    /**
     * 查询当前用户可用优惠券
     *
     * @return 优惠券列表
     */
    List<CouponVO> listUsable();
}
