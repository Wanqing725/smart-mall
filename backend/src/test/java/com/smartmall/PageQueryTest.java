package com.smartmall;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartmall.common.model.PageQuery;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * 分页参数单元测试
 */
class PageQueryTest {

    @Test
    void pageSizeClampedToMax() {
        PageQuery query = new PageQuery();
        query.setPageSize(1000L);
        Page<Object> page = query.toPage();
        Assertions.assertEquals(100L, page.getSize());
    }

    @Test
    void defaultValues() {
        PageQuery query = new PageQuery();
        Page<Object> page = query.toPage();
        Assertions.assertEquals(1L, page.getCurrent());
        Assertions.assertEquals(10L, page.getSize());
    }

    @Test
    void orderApplied() {
        PageQuery query = new PageQuery();
        query.setOrderByColumn("create_time");
        query.setOrderBy("desc");
        Page<Object> page = query.toPage();
        Assertions.assertFalse(page.orders().isEmpty());
        Assertions.assertFalse(page.orders().get(0).isAsc());
    }
}
