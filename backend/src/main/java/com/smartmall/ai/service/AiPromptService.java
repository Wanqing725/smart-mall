package com.smartmall.ai.service;

import com.smartmall.ai.dto.PromptDTO;
import com.smartmall.ai.entity.AiPrompt;
import com.smartmall.ai.vo.PromptVO;
import com.smartmall.common.service.BaseService;

import java.util.List;

/**
 * AI 提示词服务
 */
public interface AiPromptService extends BaseService<AiPrompt> {

    /**
     * 提示词列表
     *
     * @return 提示词列表
     */
    List<PromptVO> listPrompts();

    /**
     * 新增提示词
     *
     * @param dto 提示词参数
     */
    void add(PromptDTO dto);

    /**
     * 修改提示词（版本号自增）
     *
     * @param dto 提示词参数
     */
    void update(PromptDTO dto);

    /**
     * 删除提示词
     *
     * @param id 提示词ID
     */
    void delete(Long id);
}
