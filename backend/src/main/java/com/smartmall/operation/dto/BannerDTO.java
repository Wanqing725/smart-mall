package com.smartmall.operation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 轮播图请求参数
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "轮播图请求参数")
public class BannerDTO {

    /**
     * 轮播图ID（修改时必填）
     */
    @Schema(description = "轮播图ID")
    private Long id;

    /**
     * 标题
     */
    @Size(max = 64, message = "标题长度不能超过64位")
    @Schema(description = "标题")
    private String title;

    /**
     * 图片URL
     */
    @NotBlank(message = "图片URL不能为空")
    @Size(max = 255, message = "图片URL长度不能超过255位")
    @Schema(description = "图片URL")
    private String imageUrl;

    /**
     * 跳转链接
     */
    @Size(max = 255, message = "跳转链接长度不能超过255位")
    @Schema(description = "跳转链接")
    private String linkUrl;

    /**
     * 排序值
     */
    @Schema(description = "排序值")
    private Integer sortOrder;

    /**
     * 上架时间
     */
    @Schema(description = "上架时间")
    private LocalDateTime startTime;

    /**
     * 下架时间
     */
    @Schema(description = "下架时间")
    private LocalDateTime endTime;

    /**
     * 状态：0-下线 1-上线
     */
    @Schema(description = "状态：0-下线 1-上线")
    private Integer status;
}
