package com.smartmall.ai.agent.tool;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartmall.ai.agent.AgentTool;
import com.smartmall.ai.agent.Intent;
import com.smartmall.ai.agent.tool.support.AiProductQuerySupport;
import com.smartmall.category.entity.Category;
import com.smartmall.category.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 智能导购工具：从数据库获取品类与热销商品，给出购买建议
 */
@Component
@RequiredArgsConstructor
public class ShoppingGuideTool implements AgentTool {

    private final AiProductQuerySupport productQuerySupport;
    private final CategoryMapper categoryMapper;

    @Override
    public Intent intent() {
        return Intent.SHOPPING_GUIDE;
    }

    @Override
    public Object execute(Long userId, Map<String, Object> params) {
        String keyword = (String) params.get("keyword");
        BigDecimal budget = (BigDecimal) params.get("budget");

        List<Category> categories = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSortOrder)
                .last("LIMIT 10"));
        List<String> categoryNames = categories.stream().map(Category::getName).toList();
        List<Map<String, Object>> products =
                productQuerySupport.queryOnSaleProducts(keyword, budget, 5);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("categories", categoryNames);
        result.put("products", products);
        return result;
    }
}
