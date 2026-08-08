package com.smartmall.ai.agent;

import java.util.Map;

/**
 * 业务工具：Agent 识别意图后调用，数据必须来自数据库
 */
public interface AgentTool {

    /**
     * 工具对应的意图
     *
     * @return 意图
     */
    Intent intent();

    /**
     * 执行工具查询
     *
     * @param userId 当前用户ID
     * @param params 提取的参数（预算、关键词等）
     * @return 业务数据（序列化为 JSON 后注入 Prompt，供 LLM 生成回复）
     */
    Object execute(Long userId, Map<String, Object> params);
}
