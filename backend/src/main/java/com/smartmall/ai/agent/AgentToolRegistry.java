package com.smartmall.ai.agent;

import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 工具注册表：按意图路由到对应工具，新增工具只需实现 AgentTool 并注册为 Bean
 */
@Component
public class AgentToolRegistry {

    private final Map<Intent, AgentTool> tools = new EnumMap<>(Intent.class);

    public AgentToolRegistry(List<AgentTool> toolList) {
        for (AgentTool tool : toolList) {
            tools.put(tool.intent(), tool);
        }
    }

    /**
     * 获取意图对应的工具
     *
     * @param intent 意图
     * @return 工具，未注册时返回 null
     */
    public AgentTool get(Intent intent) {
        return tools.get(intent);
    }
}
