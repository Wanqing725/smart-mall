package com.smartmall.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.smartmall.ai.dto.ModelDTO;
import com.smartmall.ai.entity.AiModel;
import com.smartmall.ai.mapper.AiModelMapper;
import com.smartmall.ai.service.AiModelService;
import com.smartmall.ai.vo.ModelVO;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.common.service.impl.BaseServiceImpl;
import com.smartmall.common.utils.BeanCopyUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * AI 模型服务实现
 */
@Service
@RequiredArgsConstructor
public class AiModelServiceImpl extends BaseServiceImpl<AiModelMapper, AiModel> implements AiModelService {

    @Override
    public List<ModelVO> listModels() {
        List<AiModel> models = baseMapper.selectList(new LambdaQueryWrapper<AiModel>()
                .orderByDesc(AiModel::getIsDefault)
                .orderByAsc(AiModel::getSortOrder)
                .orderByAsc(AiModel::getId));
        return BeanCopyUtils.copyList(models, ModelVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(ModelDTO dto) {
        AssertUtil.isTrue(baseMapper.selectCount(new LambdaQueryWrapper<AiModel>()
                .eq(AiModel::getCode, dto.getCode())) == 0, "模型编码已存在");
        AiModel model = BeanCopyUtils.copy(dto, AiModel.class);
        model.setId(null);
        if (model.getIsDefault() != null && model.getIsDefault() == 1) {
            clearDefault();
        }
        baseMapper.insert(model);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ModelDTO dto) {
        AssertUtil.notNull(dto.getId(), "模型ID不能为空");
        AssertUtil.notNull(baseMapper.selectById(dto.getId()), "模型不存在");
        AiModel model = BeanCopyUtils.copy(dto, AiModel.class);
        if (model.getIsDefault() != null && model.getIsDefault() == 1) {
            clearDefault();
        }
        baseMapper.updateById(model);
    }

    @Override
    public void delete(Long id) {
        AssertUtil.notNull(id, "模型ID不能为空");
        AssertUtil.notNull(baseMapper.selectById(id), "模型不存在");
        baseMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long id) {
        AssertUtil.notNull(id, "模型ID不能为空");
        AssertUtil.notNull(baseMapper.selectById(id), "模型不存在");
        clearDefault();
        AiModel update = new AiModel();
        update.setId(id);
        update.setIsDefault(1);
        baseMapper.updateById(update);
    }

    /**
     * 取消所有默认模型
     */
    private void clearDefault() {
        baseMapper.update(null, new LambdaUpdateWrapper<AiModel>()
                .set(AiModel::getIsDefault, 0));
    }
}
