package com.smartmall.ai.controller;

import com.smartmall.ai.dto.ChatRecordQuery;
import com.smartmall.ai.service.AiChatService;
import com.smartmall.ai.vo.ChatRecordVO;
import com.smartmall.common.api.PageResult;
import com.smartmall.common.api.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台聊天记录接口
 */
@Tag(name = "后台-聊天记录")
@RestController
@RequestMapping("/api/admin/ai/chat")
@RequiredArgsConstructor
public class AdminChatRecordController {

    private final AiChatService aiChatService;

    /**
     * 分页查询聊天记录
     */
    @Operation(summary = "分页查询聊天记录")
    @GetMapping("/page")
    public Result<PageResult<ChatRecordVO>> page(@Valid ChatRecordQuery query) {
        return Result.success(aiChatService.page(query));
    }
}
