package com.smartmall.ai.agent;

import cn.hutool.core.util.StrUtil;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 意图识别器：基于关键词规则识别意图并提取参数
 */
@Component
public class IntentRecognizer {

    private static final Pattern BUDGET_PATTERN = Pattern.compile("\\d+(\\.\\d+)?");
    private static final Pattern ORDER_NO_PATTERN = Pattern.compile("\\d{15,}");

    private static final List<String> AFTER_SALE_WORDS =
            List.of("退货", "退款", "售后", "换货", "坏了", "质量问题", "投诉", "维修", "假货", "不满意");
    private static final List<String> COUPON_WORDS =
            List.of("优惠券", "满减", "折扣", "领券", "优惠");
    private static final List<String> STOCK_WORDS =
            List.of("库存", "有货", "现货", "缺货", "还有货", "货吗");
    private static final List<String> ORDER_WORDS =
            List.of("订单", "发货", "物流", "快递", "到哪", "买了什么", "我的单");
    private static final List<String> GUIDE_WORDS =
            List.of("怎么选", "选什么", "哪个好", "对比", "建议");
    private static final List<String> RECOMMEND_WORDS =
            List.of("推荐", "预算", "什么好", "性价比", "买什么", "适合");
    private static final List<String> SEARCH_WORDS =
            List.of("搜索", "查找", "有没有", "找一下", "看看", "详情");

    /**
     * 关键词剔除（用于提取商品关键词）
     */
    private static final List<String> STOP_WORDS = List.of(
            "预算", "推荐", "搜索", "一下", "看看", "有没有", "还有", "货吗", "有货", "现货", "库存",
            "怎么选", "选什么", "哪个好", "什么好", "什么", "哪个", "好", "买什么", "买", "请", "帮",
            "我", "想要", "想", "要", "的", "了", "吗", "呢", "元", "以内", "左右", "该", "吧");

    /**
     * 识别意图
     */
    public Intent recognize(String message) {
        if (containsAny(message, AFTER_SALE_WORDS)) {
            return Intent.AFTER_SALE;
        }
        if (containsAny(message, COUPON_WORDS)) {
            return Intent.COUPON_QUERY;
        }
        if (containsAny(message, STOCK_WORDS)) {
            return Intent.STOCK_QUERY;
        }
        if (containsAny(message, ORDER_WORDS)) {
            return Intent.ORDER_QUERY;
        }
        if (containsAny(message, GUIDE_WORDS)) {
            return Intent.SHOPPING_GUIDE;
        }
        if (containsAny(message, RECOMMEND_WORDS)) {
            return Intent.PRODUCT_RECOMMEND;
        }
        if (containsAny(message, SEARCH_WORDS)) {
            return Intent.PRODUCT_SEARCH;
        }
        return Intent.SHOPPING_GUIDE;
    }

    /**
     * 提取参数
     */
    public Map<String, Object> extractParams(String message, Intent intent) {
        Map<String, Object> params = new HashMap<>();
        if (intent == Intent.PRODUCT_RECOMMEND || intent == Intent.SHOPPING_GUIDE) {
            Matcher matcher = BUDGET_PATTERN.matcher(message);
            if (matcher.find()) {
                params.put("budget", new BigDecimal(matcher.group()));
            }
        }
        if (intent == Intent.PRODUCT_RECOMMEND || intent == Intent.PRODUCT_SEARCH
                || intent == Intent.STOCK_QUERY || intent == Intent.SHOPPING_GUIDE) {
            String keyword = extractKeyword(message);
            if (StrUtil.isNotBlank(keyword)) {
                params.put("keyword", keyword);
            }
        }
        if (intent == Intent.ORDER_QUERY) {
            Matcher matcher = ORDER_NO_PATTERN.matcher(message);
            if (matcher.find()) {
                params.put("orderNo", matcher.group());
            }
        }
        return params;
    }

    /**
     * 从消息中提取商品关键词
     */
    private String extractKeyword(String message) {
        String text = message.replaceAll("预算\\s*\\d+(\\.\\d+)?", " ")
                .replaceAll("\\d+(\\.\\d+)?", " ");
        for (String word : STOP_WORDS) {
            text = text.replace(word, " ");
        }
        text = text.replaceAll("\\s+", " ").trim();
        return text;
    }

    private boolean containsAny(String message, List<String> words) {
        return words.stream().anyMatch(message::contains);
    }
}
