package com.smartmall.ai.agent.tool;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartmall.ai.agent.AgentTool;
import com.smartmall.ai.agent.Intent;
import com.smartmall.order.entity.Orders;
import com.smartmall.order.enums.OrderStatus;
import com.smartmall.order.mapper.OrdersMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单查询工具：从数据库查询当前用户的订单
 */
@Component
@RequiredArgsConstructor
public class OrderQueryTool implements AgentTool {

    private final OrdersMapper ordersMapper;

    @Override
    public Intent intent() {
        return Intent.ORDER_QUERY;
    }

    @Override
    public Object execute(Long userId, Map<String, Object> params) {
        String orderNo = (String) params.get("orderNo");
        List<Orders> orders = ordersMapper.selectList(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getUserId, userId)
                .eq(orderNo != null, Orders::getOrderNo, orderNo)
                .orderByDesc(Orders::getCreateTime)
                .last("LIMIT 5"));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Orders order : orders) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("orderNo", order.getOrderNo());
            item.put("status", OrderStatus.getDescription(order.getStatus()));
            item.put("totalAmount", order.getTotalAmount());
            item.put("payAmount", order.getPayAmount());
            item.put("payType", order.getPayType());
            item.put("createTime", order.getCreateTime());
            item.put("payTime", order.getPayTime());
            result.add(item);
        }
        return result;
    }
}
