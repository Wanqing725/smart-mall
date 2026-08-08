package com.smartmall.ai.agent.tool;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartmall.ai.agent.AgentTool;
import com.smartmall.ai.agent.Intent;
import com.smartmall.order.entity.Coupon;
import com.smartmall.order.entity.UserCoupon;
import com.smartmall.order.mapper.CouponMapper;
import com.smartmall.order.mapper.UserCouponMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 优惠券查询工具：从数据库查询当前用户可用的优惠券
 */
@Component
@RequiredArgsConstructor
public class CouponQueryTool implements AgentTool {

    private final UserCouponMapper userCouponMapper;
    private final CouponMapper couponMapper;

    @Override
    public Intent intent() {
        return Intent.COUPON_QUERY;
    }

    @Override
    public Object execute(Long userId, Map<String, Object> params) {
        List<UserCoupon> userCoupons = userCouponMapper.selectList(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getStatus, 0)
                .orderByDesc(UserCoupon::getCreateTime)
                .last("LIMIT 10"));
        if (userCoupons.isEmpty()) {
            return List.of();
        }
        List<Long> couponIds = userCoupons.stream().map(UserCoupon::getCouponId).toList();
        Map<Long, Coupon> couponMap = couponMapper.selectBatchIds(couponIds).stream()
                .collect(Collectors.toMap(Coupon::getId, coupon -> coupon));

        List<Map<String, Object>> result = new ArrayList<>();
        for (UserCoupon userCoupon : userCoupons) {
            Coupon coupon = couponMap.get(userCoupon.getCouponId());
            if (coupon == null) {
                continue;
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("couponName", coupon.getName());
            item.put("type", coupon.getType());
            item.put("amount", coupon.getAmount());
            item.put("discount", coupon.getDiscount());
            item.put("minAmount", coupon.getMinAmount());
            item.put("startTime", coupon.getStartTime());
            item.put("endTime", coupon.getEndTime());
            result.add(item);
        }
        return result;
    }
}
