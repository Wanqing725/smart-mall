package com.smartmall.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.smartmall.admin.service.AdminStatsService;
import com.smartmall.admin.vo.StatsDashboardVO;
import com.smartmall.admin.vo.StatsOverviewVO;
import com.smartmall.ai.entity.AiChat;
import com.smartmall.ai.mapper.AiChatMapper;
import com.smartmall.category.entity.Category;
import com.smartmall.category.mapper.CategoryMapper;
import com.smartmall.order.entity.Orders;
import com.smartmall.order.mapper.OrdersMapper;
import com.smartmall.product.entity.Product;
import com.smartmall.product.entity.ProductSku;
import com.smartmall.product.mapper.BrandMapper;
import com.smartmall.product.mapper.ProductMapper;
import com.smartmall.product.mapper.ProductSkuMapper;
import com.smartmall.user.entity.LoginLog;
import com.smartmall.user.mapper.LoginLogMapper;
import com.smartmall.user.entity.User;
import com.smartmall.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * 数据统计服务实现
 */
@Service
@RequiredArgsConstructor
public class AdminStatsServiceImpl implements AdminStatsService {

    private final UserMapper userMapper;
    private final ProductMapper productMapper;
    private final ProductSkuMapper productSkuMapper;
    private final CategoryMapper categoryMapper;
    private final BrandMapper brandMapper;
    private final OrdersMapper ordersMapper;
    private final LoginLogMapper loginLogMapper;
    private final AiChatMapper aiChatMapper;

    @Override
    public StatsOverviewVO overview() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        Map<String, Object> totalSalesMap = ordersMapper.selectMaps(new QueryWrapper<Orders>()
                .select("COALESCE(SUM(pay_amount), 0) AS total")
                .in("status", 1, 2, 3)).stream().findFirst().orElse(Map.of());
        BigDecimal totalSalesValue = toBigDecimal(totalSalesMap.get("total"));
        Map<String, Object> todaySalesMap = ordersMapper.selectMaps(new QueryWrapper<Orders>()
                .select("COALESCE(SUM(pay_amount), 0) AS total")
                .in("status", 1, 2, 3)
                .ge("pay_time", todayStart)).stream().findFirst().orElse(Map.of());
        BigDecimal todaySalesValue = toBigDecimal(todaySalesMap.get("total"));

        return StatsOverviewVO.builder()
                .totalUsers(userMapper.selectCount(null))
                .totalProducts(productMapper.selectCount(null))
                .totalCategories(categoryMapper.selectCount(null))
                .totalBrands(brandMapper.selectCount(null))
                .totalOrders(ordersMapper.selectCount(null))
                .totalSales(totalSalesValue)
                .todayOrders(ordersMapper.selectCount(new LambdaQueryWrapper<Orders>()
                        .ge(Orders::getCreateTime, todayStart)))
                .todaySales(todaySalesValue)
                .pendingPaymentOrders(ordersMapper.selectCount(new LambdaQueryWrapper<Orders>()
                        .eq(Orders::getStatus, 0)))
                .lowStockSkus(productSkuMapper.selectCount(new LambdaQueryWrapper<ProductSku>()
                        .le(ProductSku::getStock, 5)))
                .build();
    }

    @Override
    public List<Map<String, Object>> trend(int days) {
        int d = days <= 0 ? 7 : days;
        LocalDateTime start = LocalDate.now().minusDays(d - 1L).atStartOfDay();
        return ordersMapper.selectMaps(new QueryWrapper<Orders>()
                .select("DATE(create_time) AS day", "COUNT(*) AS orderCount",
                        "COALESCE(SUM(CASE WHEN status IN (1,2,3) THEN pay_amount ELSE 0 END), 0) AS sales")
                .ge("create_time", start)
                .groupBy("DATE(create_time)")
                .orderByAsc("day"));
    }

    @Override
    public StatsDashboardVO dashboard() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();

        Long todayOrders = ordersMapper.selectCount(new LambdaQueryWrapper<Orders>()
                .ge(Orders::getCreateTime, todayStart));
        Map<String, Object> todaySalesMap = ordersMapper.selectMaps(new QueryWrapper<Orders>()
                .select("COALESCE(SUM(pay_amount), 0) AS total")
                .in("status", 1, 2, 3)
                .ge("pay_time", todayStart)).stream().findFirst().orElse(Map.of());
        BigDecimal todaySales = toBigDecimal(todaySalesMap.get("total"));

        // 今日活跃用户：今日有登录日志的用户数
        Long activeUsers = loginLogMapper.selectMaps(new QueryWrapper<LoginLog>()
                        .select("COUNT(DISTINCT user_id) AS cnt")
                        .isNotNull("user_id")
                        .ge("login_time", todayStart))
                .stream()
                .findFirst()
                .map(map -> ((Number) map.get("cnt")).longValue())
                .orElse(0L);

        Long aiCalls = aiChatMapper.selectCount(new LambdaQueryWrapper<AiChat>()
                .eq(AiChat::getRole, 2));
        Map<String, Object> tokenMap = aiChatMapper.selectMaps(new QueryWrapper<AiChat>()
                        .select("COALESCE(SUM(completion_tokens), 0) AS total")
                        .eq("role", 2))
                .stream()
                .findFirst()
                .orElse(Map.of());
        Long tokenUsage = tokenMap.get("total") == null
                ? 0L : ((Number) tokenMap.get("total")).longValue();

        List<Map<String, Object>> hotProducts = new java.util.ArrayList<>();
        List<Product> products = productMapper.selectList(new LambdaQueryWrapper<Product>()
                .orderByDesc(Product::getSales)
                .last("LIMIT 5"));
        for (Product product : products) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", product.getId());
            item.put("name", product.getName());
            item.put("mainImage", product.getMainImage());
            item.put("sales", product.getSales());
            hotProducts.add(item);
        }

        return StatsDashboardVO.builder()
                .todayOrders(todayOrders)
                .todaySales(todaySales)
                .activeUsers(activeUsers)
                .aiCalls(aiCalls)
                .tokenUsage(tokenUsage)
                .hotProducts(hotProducts)
                .build();
    }

    private BigDecimal toBigDecimal(Object value) {
        return value == null ? BigDecimal.ZERO : new BigDecimal(value.toString());
    }
}
