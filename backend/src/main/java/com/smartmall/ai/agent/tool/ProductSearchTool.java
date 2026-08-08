package com.smartmall.ai.agent.tool;

import com.smartmall.ai.agent.AgentTool;
import com.smartmall.ai.agent.Intent;
import com.smartmall.ai.agent.tool.support.AiProductQuerySupport;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 商品搜索工具：按关键词从数据库搜索在售商品
 */
@Component
@RequiredArgsConstructor
public class ProductSearchTool implements AgentTool {

    private final AiProductQuerySupport productQuerySupport;

    @Override
    public Intent intent() {
        return Intent.PRODUCT_SEARCH;
    }

    @Override
    public Object execute(Long userId, Map<String, Object> params) {
        String keyword = (String) params.get("keyword");
        return productQuerySupport.queryOnSaleProducts(keyword, null, 5);
    }
}
