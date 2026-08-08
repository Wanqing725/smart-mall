package com.smartmall.operation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartmall.common.api.PageResult;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.common.model.PageQuery;
import com.smartmall.common.service.impl.BaseServiceImpl;
import com.smartmall.common.utils.BeanCopyUtils;
import com.smartmall.operation.dto.BannerDTO;
import com.smartmall.operation.entity.Banner;
import com.smartmall.operation.mapper.BannerMapper;
import com.smartmall.operation.service.BannerService;
import com.smartmall.operation.vo.BannerVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 轮播图服务实现
 */
@Service
@RequiredArgsConstructor
public class BannerServiceImpl extends BaseServiceImpl<BannerMapper, Banner> implements BannerService {

    @Override
    public PageResult<BannerVO> page(PageQuery query) {
        Page<Banner> result = baseMapper.selectPage(query.toPage(),
                new LambdaQueryWrapper<Banner>()
                        .orderByAsc(Banner::getSortOrder)
                        .orderByAsc(Banner::getId));
        List<BannerVO> records = BeanCopyUtils.copyList(result.getRecords(), BannerVO.class);
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public List<BannerVO> listEnabled() {
        List<Banner> banners = baseMapper.selectList(new LambdaQueryWrapper<Banner>()
                .eq(Banner::getStatus, 1)
                .orderByAsc(Banner::getSortOrder)
                .orderByAsc(Banner::getId));
        return BeanCopyUtils.copyList(banners, BannerVO.class);
    }

    @Override
    public void add(BannerDTO dto) {
        Banner banner = BeanCopyUtils.copy(dto, Banner.class);
        banner.setId(null);
        baseMapper.insert(banner);
    }

    @Override
    public void update(BannerDTO dto) {
        AssertUtil.notNull(dto.getId(), "轮播图ID不能为空");
        AssertUtil.notNull(baseMapper.selectById(dto.getId()), "轮播图不存在");
        Banner banner = BeanCopyUtils.copy(dto, Banner.class);
        baseMapper.updateById(banner);
    }

    @Override
    public void delete(Long id) {
        AssertUtil.notNull(id, "轮播图ID不能为空");
        AssertUtil.notNull(baseMapper.selectById(id), "轮播图不存在");
        baseMapper.deleteById(id);
    }
}
