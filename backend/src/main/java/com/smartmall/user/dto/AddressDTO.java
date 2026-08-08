package com.smartmall.user.dto;

import com.smartmall.common.validation.ValidationGroups;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 收货地址请求参数（新增/修改共用，通过校验分组区分）
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "收货地址请求参数")
public class AddressDTO {

    /**
     * 地址ID（修改时必填，新增时为空）
     */
    @Null(groups = ValidationGroups.Create.class, message = "新增时不需要传ID")
    @NotNull(groups = ValidationGroups.Update.class, message = "地址ID不能为空")
    @Schema(description = "地址ID")
    private Long id;

    /**
     * 收货人姓名
     */
    @NotBlank(groups = ValidationGroups.Create.class, message = "收货人姓名不能为空")
    @Size(max = 32, message = "收货人姓名长度不能超过32位")
    @Schema(description = "收货人姓名")
    private String receiverName;

    /**
     * 收货人电话
     */
    @NotBlank(groups = ValidationGroups.Create.class, message = "收货人电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Schema(description = "收货人电话")
    private String receiverPhone;

    /**
     * 省
     */
    @NotBlank(groups = ValidationGroups.Create.class, message = "省份不能为空")
    @Size(max = 32, message = "省份长度不能超过32位")
    @Schema(description = "省")
    private String province;

    /**
     * 市
     */
    @NotBlank(groups = ValidationGroups.Create.class, message = "城市不能为空")
    @Size(max = 32, message = "城市长度不能超过32位")
    @Schema(description = "市")
    private String city;

    /**
     * 区/县
     */
    @NotBlank(groups = ValidationGroups.Create.class, message = "区县不能为空")
    @Size(max = 32, message = "区县长度不能超过32位")
    @Schema(description = "区/县")
    private String district;

    /**
     * 详细地址
     */
    @NotBlank(groups = ValidationGroups.Create.class, message = "详细地址不能为空")
    @Size(max = 255, message = "详细地址长度不能超过255位")
    @Schema(description = "详细地址")
    private String detailAddress;

    /**
     * 邮政编码
     */
    @Size(max = 10, message = "邮政编码长度不能超过10位")
    @Schema(description = "邮政编码")
    private String postalCode;

    /**
     * 标签（家/公司等）
     */
    @Size(max = 16, message = "标签长度不能超过16位")
    @Schema(description = "标签")
    private String tag;

    /**
     * 是否默认地址：0-否 1-是
     */
    @Schema(description = "是否默认地址：0-否 1-是")
    private Integer isDefault;
}
