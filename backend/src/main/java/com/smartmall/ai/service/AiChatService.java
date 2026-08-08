package com.smartmall.ai.service;

import com.smartmall.ai.dto.ChatDTO;
import com.smartmall.ai.dto.ChatRecordQuery;
import com.smartmall.ai.vo.ChatRecordVO;
import com.smartmall.ai.vo.ChatMessageVO;
import com.smartmall.ai.vo.SessionVO;
import com.smartmall.common.api.PageResult;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

/**
 * AI 聊天服务
 */
public interface AiChatService {

    /**
     * 聊天（SSE 流式返回）
     *
     * @param dto 聊天参数
     * @return SSE 发射器
     */
    SseEmitter chat(ChatDTO dto);

    /**
     * 分页查询聊天记录（后台）
     *
     * @param query 查询参数
     * @return 分页结果
     */
    PageResult<ChatRecordVO> page(ChatRecordQuery query);

    /**
     * 当前用户会话列表
     *
     * @return 会话列表
     */
    List<SessionVO> listSessions();

    /**
     * 会话消息历史
     *
     * @param sessionId 会话ID
     * @return 消息列表
     */
    List<ChatMessageVO> getSessionMessages(String sessionId);
}
