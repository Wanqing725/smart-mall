package com.smartmall.common.model;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartmall.common.constant.CommonConstant;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 分页查询基类
 */
@Getter
@Setter
public class PageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 当前页码，从 1 开始
     */
    private Long pageNum = CommonConstant.DEFAULT_PAGE_NUM;

    /**
     * 每页条数（自动限制最大 100）
     */
    private Long pageSize = CommonConstant.DEFAULT_PAGE_SIZE;

    /**
     * 排序字段（数据库列名，业务侧需校验白名单防止 SQL 注入）
     */
    private String orderByColumn;

    /**
     * 排序方式：asc-升序 desc-降序
     */
    private String orderBy = "desc";

    /**
     * 设置每页条数并自动限制最大值
     *
     * @param pageSize 每页条数
     */
    public void setPageSize(Long pageSize) {
        if (pageSize != null && pageSize > CommonConstant.MAX_PAGE_SIZE) {
            pageSize = CommonConstant.MAX_PAGE_SIZE;
        }
        this.pageSize = pageSize;
    }

    /**
     * 转换为 MyBatis-Plus 分页对象
     *
     * @param <T> 查询实体类型
     * @return 分页对象
     */
    public <T> Page<T> toPage() {
        long current = pageNum == null ? CommonConstant.DEFAULT_PAGE_NUM : pageNum;
        long size = pageSize == null ? CommonConstant.DEFAULT_PAGE_SIZE : pageSize;
        if (size > CommonConstant.MAX_PAGE_SIZE) {
            size = CommonConstant.MAX_PAGE_SIZE;
        }
        Page<T> page = new Page<>(current, size);
        if (StrUtil.isNotBlank(orderByColumn)) {
            boolean isAsc = !"desc".equalsIgnoreCase(orderBy);
            page.addOrder(new OrderItem().setColumn(orderByColumn).setAsc(isAsc));
        }
        return page;
    }
}
