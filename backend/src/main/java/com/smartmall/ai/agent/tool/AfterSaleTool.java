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
 * 售后客服工具：查询用户最近订单作为售后上下文，政策由 Prompt 模板提供
 */
@Component
@RequiredArgsConstructor
public class AfterSaleTool implements AgentTool {

    private final OrdersMapper ordersMapper;

    @Override
    public Intent intent() {
        return Intent.AFTER_SALE;
    }

    @Override
    public Object execute(Long userId, Map<String, Object> params) {
        List<Orders> orders = ordersMapper.selectList(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getUserId, userId)
                .orderByDesc(Orders::getCreateTime)
                .last("LIMIT 3"));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Orders order : orders) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("orderNo", order.getOrderNo());
            item.put("status", OrderStatus.getDescription(order.getStatus()));
            item.put("payAmount", order.getPayAmount());
            item.put("createTime", order.getCreateTime());
            item.put("receiverName", order.getReceiverName());
            result.add(item);
        }
        return result;
    }
}
