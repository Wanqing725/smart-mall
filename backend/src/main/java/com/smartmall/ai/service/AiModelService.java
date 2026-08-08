package com.smartmall.ai.service;

import com.smartmall.ai.dto.ModelDTO;
import com.smartmall.ai.entity.AiModel;
import com.smartmall.ai.vo.ModelVO;
import com.smartmall.common.service.BaseService;

import java.util.List;

/**
 * AI 模型服务
 */
public interface AiModelService extends BaseService<AiModel> {

    /**
     * 模型列表
     *
     * @return 模型列表
     */
    List<ModelVO> listModels();

    /**
     * 新增模型
     *
     * @param dto 模型参数
     */
    void add(ModelDTO dto);

    /**
     * 修改模型
     *
     * @param dto 模型参数
     */
    void update(ModelDTO dto);

    /**
     * 删除模型
     *
     * @param id 模型ID
     */
    void delete(Long id);

    /**
     * 设置默认模型（仅保留一个默认）
     *
     * @param id 模型ID
     */
    void setDefault(Long id);
}
