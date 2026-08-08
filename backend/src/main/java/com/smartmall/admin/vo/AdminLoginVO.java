package com.smartmall.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 管理员登录结果视图对象
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "管理员登录结果")
public class AdminLoginVO {

    /**
     * Access Token（有效期 2 小时）
     */
    @Schema(description = "Access Token（有效期 2 小时）")
    private String accessToken;

    /**
     * Refresh Token（有效期 7 天）
     */
    @Schema(description = "Refresh Token（有效期 7 天）")
    private String refreshToken;

    /**
     * Token 类型
     */
    @Schema(description = "Token 类型")
    private String tokenType;

    /**
     * Access Token 有效期（秒）
     */
    @Schema(description = "Access Token 有效期（秒）")
    private Long expiresIn;

    /**
     * 管理员信息
     */
    @Schema(description = "管理员信息")
    private AdminUserVO admin;
}
