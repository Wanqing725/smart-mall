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
 * 公告请求参数
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "公告请求参数")
public class NoticeDTO {

    /**
     * 公告ID（修改时必填）
     */
    @Schema(description = "公告ID")
    private Long id;

    /**
     * 公告标题
     */
    @NotBlank(message = "公告标题不能为空")
    @Size(max = 128, message = "公告标题长度不能超过128位")
    @Schema(description = "公告标题")
    private String title;

    /**
     * 公告内容
     */
    @NotBlank(message = "公告内容不能为空")
    @Schema(description = "公告内容")
    private String content;

    /**
     * 类型：1-系统公告 2-活动公告
     */
    @Schema(description = "类型：1-系统公告 2-活动公告")
    private Integer type;

    /**
     * 状态：0-草稿 1-已发布
     */
    @Schema(description = "状态：0-草稿 1-已发布")
    private Integer status;

    /**
     * 发布时间
     */
    @Schema(description = "发布时间")
    private LocalDateTime publishTime;
}
