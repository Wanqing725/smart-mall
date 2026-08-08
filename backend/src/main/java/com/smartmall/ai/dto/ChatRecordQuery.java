package com.smartmall.ai.dto;

import com.smartmall.common.model.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 聊天记录分页查询参数
 */
@Getter
@Setter
@Schema(description = "聊天记录分页查询参数")
public class ChatRecordQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 会话ID
     */
    @Schema(description = "会话ID")
    private String sessionId;

    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Long userId;
}
