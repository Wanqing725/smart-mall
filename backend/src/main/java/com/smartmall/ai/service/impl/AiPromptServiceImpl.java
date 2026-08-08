package com.smartmall.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartmall.ai.dto.PromptDTO;
import com.smartmall.ai.entity.AiPrompt;
import com.smartmall.ai.mapper.AiPromptMapper;
import com.smartmall.ai.service.AiPromptService;
import com.smartmall.ai.vo.PromptVO;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.common.service.impl.BaseServiceImpl;
import com.smartmall.common.utils.BeanCopyUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * AI 提示词服务实现
 */
@Service
@RequiredArgsConstructor
public class AiPromptServiceImpl extends BaseServiceImpl<AiPromptMapper, AiPrompt> implements AiPromptService {

    @Override
    public List<PromptVO> listPrompts() {
        List<AiPrompt> prompts = baseMapper.selectList(new LambdaQueryWrapper<AiPrompt>()
                .orderByAsc(AiPrompt::getId));
        return BeanCopyUtils.copyList(prompts, PromptVO.class);
    }

    @Override
    public void add(PromptDTO dto) {
        AssertUtil.isTrue(baseMapper.selectCount(new LambdaQueryWrapper<AiPrompt>()
                .eq(AiPrompt::getCode, dto.getCode())) == 0, "提示词标识已存在");
        AiPrompt prompt = BeanCopyUtils.copy(dto, AiPrompt.class);
        prompt.setId(null);
        prompt.setVersion(1);
        baseMapper.insert(prompt);
    }

    @Override
    public void update(PromptDTO dto) {
        AssertUtil.notNull(dto.getId(), "提示词ID不能为空");
        AiPrompt exists = baseMapper.selectById(dto.getId());
        AssertUtil.notNull(exists, "提示词不存在");
        AiPrompt prompt = BeanCopyUtils.copy(dto, AiPrompt.class);
        prompt.setVersion(exists.getVersion() == null ? 1 : exists.getVersion() + 1);
        baseMapper.updateById(prompt);
    }

    @Override
    public void delete(Long id) {
        AssertUtil.notNull(id, "提示词ID不能为空");
        AssertUtil.notNull(baseMapper.selectById(id), "提示词不存在");
        baseMapper.deleteById(id);
    }
}
