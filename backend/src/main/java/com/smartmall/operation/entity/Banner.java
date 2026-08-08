package com.smartmall.operation.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartmall.common.model.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 轮播图实体
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("banner")
public class Banner extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 轮播图标题
     */
    @TableField("title")
    private String title;

    /**
     * 图片URL
     */
    @TableField("image_url")
    private String imageUrl;

    /**
     * 跳转链接
     */
    @TableField("link_url")
    private String linkUrl;

    /**
     * 排序值（越小越靠前）
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 上架时间
     */
    @TableField("start_time")
    private LocalDateTime startTime;

    /**
     * 下架时间
     */
    @TableField("end_time")
    private LocalDateTime endTime;

    /**
     * 状态：0-下线 1-上线
     */
    @TableField("status")
    private Integer status;
}
