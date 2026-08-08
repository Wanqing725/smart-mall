package com.smartmall.common.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 分页返回结果
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "分页返回结果")
public class PageResult<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "当前页数据")
    private List<T> records = Collections.emptyList();

    @Schema(description = "总条数")
    private Long total = 0L;

    @Schema(description = "当前页码")
    private Long pageNum = 1L;

    @Schema(description = "每页条数")
    private Long pageSize = 10L;

    @Schema(description = "总页数")
    private Long pages = 0L;

    public static <T> PageResult<T> of(List<T> records, Long total, Long pageNum, Long pageSize) {
        long pages = pageSize == null || pageSize == 0 ? 0L : (total + pageSize - 1) / pageSize;
        return new PageResult<>(records, total, pageNum, pageSize, pages);
    }

    /**
     * 由 MyBatis-Plus 分页对象转换
     *
     * @param page 分页对象
     * @param <T>  数据类型
     * @return 分页结果
     */
    public static <T> PageResult<T> of(IPage<T> page) {
        return of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }
}
