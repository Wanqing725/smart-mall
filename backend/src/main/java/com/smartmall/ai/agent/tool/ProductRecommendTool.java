package com.smartmall.ai.agent.tool;

import com.smartmall.ai.agent.AgentTool;
import com.smartmall.ai.agent.Intent;
import com.smartmall.ai.agent.tool.support.AiProductQuerySupport;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 商品推荐工具：按预算/关键词从数据库推荐在售商品
 */
@Component
@RequiredArgsConstructor
public class ProductRecommendTool implements AgentTool {

    private final AiProductQuerySupport productQuerySupport;

    @Override
    public Intent intent() {
        return Intent.PRODUCT_RECOMMEND;
    }

    @Override
    public Object execute(Long userId, Map<String, Object> params) {
        String keyword = (String) params.get("keyword");
        BigDecimal budget = (BigDecimal) params.get("budget");
        return productQuerySupport.queryOnSaleProducts(keyword, budget, 5);
    }
}
