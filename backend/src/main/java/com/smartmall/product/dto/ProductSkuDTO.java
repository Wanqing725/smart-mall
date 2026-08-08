package com.smartmall.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 商品SKU请求参数
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "商品SKU请求参数")
public class ProductSkuDTO {

    /**
     * SKU ID（修改时必填，新增时为空）
     */
    @Schema(description = "SKU ID")
    private Long id;

    /**
     * SKU编码
     */
    @NotBlank(message = "SKU编码不能为空")
    @Size(max = 64, message = "SKU编码长度不能超过64位")
    @Schema(description = "SKU编码")
    private String skuCode;

    /**
     * SKU标题
     */
    @NotBlank(message = "SKU标题不能为空")
    @Size(max = 128, message = "SKU标题长度不能超过128位")
    @Schema(description = "SKU标题")
    private String name;

    /**
     * 规格（JSON串）
     */
    @Size(max = 255, message = "规格长度不能超过255位")
    @Schema(description = "规格（JSON串）")
    private String specs;

    /**
     * 销售价
     */
    @NotNull(message = "销售价不能为空")
    @DecimalMin(value = "0.00", message = "销售价不能小于0")
    @Schema(description = "销售价")
    private BigDecimal price;

    /**
     * 划线价/原价
     */
    @DecimalMin(value = "0.00", message = "划线价不能小于0")
    @Schema(description = "划线价/原价")
    private BigDecimal originalPrice;

    /**
     * 库存
     */
    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能小于0")
    @Schema(description = "库存")
    private Integer stock;

    /**
     * 锁定库存
     */
    @Min(value = 0, message = "锁定库存不能小于0")
    @Schema(description = "锁定库存")
    private Integer lockStock;

    /**
     * SKU图片URL
     */
    @Size(max = 255, message = "图片地址长度不能超过255位")
    @Schema(description = "SKU图片URL")
    private String image;

    /**
     * 状态：0-停售 1-在售
     */
    @Schema(description = "状态：0-停售 1-在售")
    private Integer status;
}
