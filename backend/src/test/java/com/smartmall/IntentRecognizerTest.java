package com.smartmall;

import com.smartmall.ai.agent.Intent;
import com.smartmall.ai.agent.IntentRecognizer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 意图识别器单元测试
 */
class IntentRecognizerTest {

    private final IntentRecognizer recognizer = new IntentRecognizer();

    @Test
    void recognizeAllIntents() {
        Assertions.assertEquals(Intent.PRODUCT_RECOMMEND, recognizer.recognize("预算300推荐耳机"));
        Assertions.assertEquals(Intent.PRODUCT_SEARCH, recognizer.recognize("搜索一下手机"));
        Assertions.assertEquals(Intent.STOCK_QUERY, recognizer.recognize("耳机还有货吗"));
        Assertions.assertEquals(Intent.ORDER_QUERY, recognizer.recognize("我的订单发货了吗"));
        Assertions.assertEquals(Intent.COUPON_QUERY, recognizer.recognize("我有什么优惠券"));
        Assertions.assertEquals(Intent.AFTER_SALE, recognizer.recognize("我要退货"));
        Assertions.assertEquals(Intent.SHOPPING_GUIDE, recognizer.recognize("怎么选手机"));
    }

    @Test
    void extractParams() {
        Map<String, Object> recommend = recognizer.extractParams("预算300推荐耳机", Intent.PRODUCT_RECOMMEND);
        Assertions.assertEquals(new BigDecimal("300"), recommend.get("budget"));
        Assertions.assertEquals("耳机", recommend.get("keyword"));

        Map<String, Object> search = recognizer.extractParams("搜索一下手机", Intent.PRODUCT_SEARCH);
        Assertions.assertEquals("手机", search.get("keyword"));
    }
}
