package com.smartmall.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 用户主页视图对象
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户主页")
public class UserHomeVO {

    /**
     * 用户信息
     */
    @Schema(description = "用户信息")
    private UserVO user;

    /**
     * 收货地址数量
     */
    @Schema(description = "收货地址数量")
    private Long addressCount;

    /**
     * 收藏数量
     */
    @Schema(description = "收藏数量")
    private Long favoriteCount;

    /**
     * 浏览记录数量
     */
    @Schema(description = "浏览记录数量")
    private Long browseCount;
}
