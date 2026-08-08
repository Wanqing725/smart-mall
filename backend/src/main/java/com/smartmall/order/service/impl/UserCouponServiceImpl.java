package com.smartmall.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.order.entity.Coupon;
import com.smartmall.order.entity.UserCoupon;
import com.smartmall.order.mapper.CouponMapper;
import com.smartmall.order.mapper.UserCouponMapper;
import com.smartmall.order.service.UserCouponService;
import com.smartmall.order.vo.CouponVO;
import com.smartmall.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户优惠券服务实现
 */
@Service
@RequiredArgsConstructor
public class UserCouponServiceImpl implements UserCouponService {

    private final UserCouponMapper userCouponMapper;
    private final CouponMapper couponMapper;

    @Override
    public List<CouponVO> listUsable() {
        Long userId = SecurityUtils.getUserId();
        AssertUtil.notNull(userId, "未登录或登录已过期");
        List<UserCoupon> userCoupons = userCouponMapper.selectList(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getStatus, 0)
                .orderByDesc(UserCoupon::getCreateTime));
        if (userCoupons.isEmpty()) {
            return List.of();
        }
        List<Long> couponIds = userCoupons.stream().map(UserCoupon::getCouponId).toList();
        Map<Long, Coupon> couponMap = couponMapper.selectBatchIds(couponIds).stream()
                .collect(Collectors.toMap(Coupon::getId, coupon -> coupon));

        LocalDateTime now = LocalDateTime.now();
        List<CouponVO> result = new ArrayList<>();
        for (UserCoupon userCoupon : userCoupons) {
            Coupon coupon = couponMap.get(userCoupon.getCouponId());
            if (coupon == null || coupon.getStatus() == null || coupon.getStatus() != 1) {
                continue;
            }
            if (coupon.getStartTime() != null && now.isBefore(coupon.getStartTime())) {
                continue;
            }
            if (coupon.getEndTime() != null && now.isAfter(coupon.getEndTime())) {
                continue;
            }
            result.add(CouponVO.builder()
                    .id(userCoupon.getId())
                    .couponId(coupon.getId())
                    .name(coupon.getName())
                    .type(coupon.getType())
                    .amount(coupon.getAmount())
                    .discount(coupon.getDiscount())
                    .minAmount(coupon.getMinAmount())
                    .startTime(coupon.getStartTime())
                    .endTime(coupon.getEndTime())
                    .build());
        }
        return result;
    }
}
