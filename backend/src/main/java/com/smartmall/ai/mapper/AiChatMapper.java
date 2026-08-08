package com.smartmall.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartmall.ai.entity.AiChat;
import org.apache.ibatis.annotations.Mapper;

/**
 * AI聊天记录 Mapper
 */
@Mapper
public interface AiChatMapper extends BaseMapper<AiChat> {

}
