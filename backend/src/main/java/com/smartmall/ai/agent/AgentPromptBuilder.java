package com.smartmall.ai.agent;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartmall.ai.entity.AiPrompt;
import com.smartmall.ai.mapper.AiPromptMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Agent 提示词构建器：优先使用 ai_prompt 模板，未配置时使用内置默认模板
 */
@Component
@RequiredArgsConstructor
public class AgentPromptBuilder {

    private final AiPromptMapper aiPromptMapper;
    private final ObjectMapper objectMapper;

    /**
     * 内置默认模板（ai_prompt 未配置对应 code 时兜底）
     */
    private static final Map<Intent, String> DEFAULT_TEMPLATES = Map.of(
            Intent.PRODUCT_RECOMMEND,
            "你是一个专业的商城导购助手。请根据【业务数据】中的商品信息为用户推荐合适的商品，"
                    + "说明推荐理由、价格和卖点。必须只使用提供的数据，不得编造不存在的商品。",
            Intent.PRODUCT_SEARCH,
            "你是一个商城商品搜索助手。用户想搜索商品，请根据【业务数据】中的搜索结果整理回答，"
                    + "列出商品名称、价格和特点。必须只使用提供的数据，不得编造。",
            Intent.STOCK_QUERY,
            "你是一个商城库存查询助手。请根据【业务数据】中的库存信息如实回答商品的库存情况，"
                    + "包括在售状态、剩余库存。必须只使用提供的数据，不得编造。",
            Intent.ORDER_QUERY,
            "你是一个商城订单查询助手。请根据【业务数据】中的订单信息回答用户的订单状态，"
                    + "说明订单号、状态、金额和创建时间。必须只使用提供的数据，不得编造。",
            Intent.COUPON_QUERY,
            "你是一个商城优惠券查询助手。请根据【业务数据】中的优惠券信息告诉用户有哪些可用优惠券，"
                    + "包括优惠内容、门槛和有效期。必须只使用提供的数据，不得编造。",
            Intent.AFTER_SALE,
            "你是一个商城售后客服。请根据【业务数据】中的订单上下文和售后政策，"
                    + "耐心解答用户的售后问题（退货、退款、换货等），引导用户按流程操作。"
                    + "必须只使用提供的数据，不得编造订单或政策信息。",
            Intent.SHOPPING_GUIDE,
            "你是一个商城智能导购。请根据【业务数据】中的商品和分类信息为用户提供购买建议，"
                    + "从品类、价格、卖点等角度给出客观推荐。必须只使用提供的数据，不得编造。");

    /**
     * 构建系统提示词（模板 + 业务数据）
     *
     * @param intent  意图
     * @param data    业务数据（来自数据库）
     * @return 系统提示词
     */
    public String buildSystemPrompt(Intent intent, Object data) {
        String template = loadTemplate(intent);
        return template + "\n\n【业务数据】\n" + toJson(data);
    }

    /**
     * 加载提示词模板
     */
    private String loadTemplate(Intent intent) {
        AiPrompt prompt = aiPromptMapper.selectOne(new LambdaQueryWrapper<AiPrompt>()
                .eq(AiPrompt::getCode, intent.getCode())
                .eq(AiPrompt::getStatus, 1)
                .last("LIMIT 1"));
        if (prompt != null && StrUtil.isNotBlank(prompt.getContent())) {
            return prompt.getContent();
        }
        return DEFAULT_TEMPLATES.getOrDefault(intent, "你是一个商城智能助手，请根据提供的业务数据回答用户问题。");
    }

    private String toJson(Object data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            return String.valueOf(data);
        }
    }
}
