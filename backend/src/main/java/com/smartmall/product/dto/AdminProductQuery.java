package com.smartmall.product.dto;

import com.smartmall.common.model.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 后台商品分页查询参数
 */
@Getter
@Setter
@Schema(description = "后台商品分页查询参数")
public class AdminProductQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品名称关键词")
    private String keyword;

    @Schema(description = "状态：0-下架 1-上架 2-草稿")
    private Integer status;
}
