package com.smartmall.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartmall.ai.entity.AiPrompt;
import org.apache.ibatis.annotations.Mapper;

/**
 * AI提示词配置 Mapper
 */
@Mapper
public interface AiPromptMapper extends BaseMapper<AiPrompt> {

}
