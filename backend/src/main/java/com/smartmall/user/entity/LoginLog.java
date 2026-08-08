package com.smartmall.user.entity;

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
 * 登录日志实体
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("login_log")
public class LoginLog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID（登录失败且用户不存在时为空）
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 登录用户名
     */
    @TableField("username")
    private String username;

    /**
     * 登录方式：1-密码登录
     */
    @TableField("login_type")
    private Integer loginType;

    /**
     * 登录IP
     */
    @TableField("ip")
    private String ip;

    /**
     * User-Agent
     */
    @TableField("user_agent")
    private String userAgent;

    /**
     * 状态：0-失败 1-成功
     */
    @TableField("status")
    private Integer status;

    /**
     * 结果描述
     */
    @TableField("message")
    private String message;

    /**
     * 登录时间
     */
    @TableField("login_time")
    private LocalDateTime loginTime;
}
