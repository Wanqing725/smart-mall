package com.smartmall.ai.agent.tool.support;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.smartmall.product.entity.Product;
import com.smartmall.product.entity.ProductSku;
import com.smartmall.product.mapper.ProductMapper;
import com.smartmall.product.mapper.ProductSkuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Agent 商品数据查询支持：统一查询在售商品并附带最低售价
 */
@Component
@RequiredArgsConstructor
public class AiProductQuerySupport {

    private final ProductMapper productMapper;
    private final ProductSkuMapper productSkuMapper;

    /**
     * 查询在售商品（含最低价）
     *
     * @param keyword 关键词（可空）
     * @param budget  预算上限（可空）
     * @param limit   条数
     * @return 商品数据
     */
    public List<Map<String, Object>> queryOnSaleProducts(String keyword, BigDecimal budget, int limit) {
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1);
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like("name", keyword).or().like("subtitle", keyword));
        }
        if (budget != null) {
            wrapper.inSql("id", "SELECT product_id FROM product_sku WHERE deleted = 0 AND price <= "
                    + budget.toPlainString());
        }
        wrapper.orderByDesc("is_hot").orderByDesc("is_recommend")
                .orderByDesc("create_time").last("LIMIT " + limit);
        List<Product> products = productMapper.selectList(wrapper);
        return buildProductData(products);
    }

    /**
     * 组装商品数据（含最低售价）
     */
    public List<Map<String, Object>> buildProductData(List<Product> products) {
        if (products.isEmpty()) {
            return List.of();
        }
        List<Long> productIds = products.stream().map(Product::getId).toList();
        Map<Long, BigDecimal> minPriceMap = productSkuMapper.selectMaps(new QueryWrapper<ProductSku>()
                        .select("product_id", "MIN(price) AS min_price")
                        .in("product_id", productIds)
                        .groupBy("product_id"))
                .stream()
                .collect(Collectors.toMap(
                        map -> ((Number) map.get("product_id")).longValue(),
                        map -> new BigDecimal(map.get("min_price").toString())));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Product product : products) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("productId", product.getId());
            item.put("name", product.getName());
            item.put("subtitle", product.getSubtitle());
            item.put("mainImage", product.getMainImage());
            item.put("minPrice", minPriceMap.get(product.getId()));
            item.put("isHot", product.getIsHot());
            item.put("isNew", product.getIsNew());
            item.put("isRecommend", product.getIsRecommend());
            item.put("status", product.getStatus());
            result.add(item);
        }
        return result;
    }

    /**
     * 查询商品的 SKU 库存数据
     */
    public List<Map<String, Object>> querySkuStock(String keyword) {
        QueryWrapper<Product> productWrapper = new QueryWrapper<>();
        productWrapper.eq("status", 1);
        if (StrUtil.isNotBlank(keyword)) {
            productWrapper.and(w -> w.like("name", keyword).or().like("subtitle", keyword));
        }
        productWrapper.last("LIMIT 3");
        List<Product> products = productMapper.selectList(productWrapper);
        if (products.isEmpty()) {
            return List.of();
        }
        List<Long> productIds = products.stream().map(Product::getId).toList();
        List<ProductSku> skus = productSkuMapper.selectList(new QueryWrapper<ProductSku>()
                .in("product_id", productIds));
        Map<Long, String> productNames = products.stream()
                .collect(Collectors.toMap(Product::getId, Product::getName));
        List<Map<String, Object>> result = new ArrayList<>();
        for (ProductSku sku : skus) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("productName", productNames.get(sku.getProductId()));
            item.put("skuCode", sku.getSkuCode());
            item.put("skuName", sku.getName());
            item.put("specs", sku.getSpecs());
            item.put("price", sku.getPrice());
            item.put("stock", sku.getStock());
            item.put("lockStock", sku.getLockStock());
            item.put("status", sku.getStatus());
            result.add(item);
        }
        return result;
    }
}
