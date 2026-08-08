package com.smartmall.ai.agent.tool;

import com.smartmall.ai.agent.AgentTool;
import com.smartmall.ai.agent.Intent;
import com.smartmall.ai.agent.tool.support.AiProductQuerySupport;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 库存查询工具：从数据库查询商品 SKU 库存
 */
@Component
@RequiredArgsConstructor
public class StockQueryTool implements AgentTool {

    private final AiProductQuerySupport productQuerySupport;

    @Override
    public Intent intent() {
        return Intent.STOCK_QUERY;
    }

    @Override
    public Object execute(Long userId, Map<String, Object> params) {
        String keyword = (String) params.get("keyword");
        return productQuerySupport.querySkuStock(keyword);
    }
}
