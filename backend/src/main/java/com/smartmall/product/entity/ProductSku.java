package com.smartmall.product.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.smartmall.common.model.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 商品SKU实体
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("product_sku")
public class ProductSku extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 商品ID
     */
    @TableField("product_id")
    private Long productId;

    /**
     * SKU编码
     */
    @TableField("sku_code")
    private String skuCode;

    /**
     * SKU标题
     */
    @TableField("name")
    private String name;

    /**
     * 规格（JSON串，如 {"颜色":"黑色","内存":"128G"}）
     */
    @TableField("specs")
    private String specs;

    /**
     * 销售价
     */
    @TableField("price")
    private BigDecimal price;

    /**
     * 划线价/原价
     */
    @TableField("original_price")
    private BigDecimal originalPrice;

    /**
     * 库存
     */
    @TableField("stock")
    private Integer stock;

    /**
     * 锁定库存（下单未支付占用）
     */
    @TableField("lock_stock")
    private Integer lockStock;

    /**
     * SKU图片URL
     */
    @TableField("image")
    private String image;

    /**
     * 状态：0-停售 1-在售
     */
    @TableField("status")
    private Integer status;

    /**
     * 乐观锁版本号
     */
    @Version
    @TableField("version")
    private Integer version;
}
