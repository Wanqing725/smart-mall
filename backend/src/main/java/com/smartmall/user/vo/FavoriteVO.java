package com.smartmall.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 商品收藏视图对象
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "商品收藏")
public class FavoriteVO {

    /**
     * 收藏ID
     */
    @Schema(description = "收藏ID")
    private Long id;

    /**
     * 商品ID
     */
    @Schema(description = "商品ID")
    private Long productId;

    /**
     * 商品名称
     */
    @Schema(description = "商品名称")
    private String productName;

    /**
     * 商品主图
     */
    @Schema(description = "商品主图")
    private String productImage;

    /**
     * 商品状态：0-下架 1-上架 2-草稿
     */
    @Schema(description = "商品状态：0-下架 1-上架 2-草稿")
    private Integer productStatus;

    /**
     * 收藏时间
     */
    @Schema(description = "收藏时间")
    private LocalDateTime createTime;
}
