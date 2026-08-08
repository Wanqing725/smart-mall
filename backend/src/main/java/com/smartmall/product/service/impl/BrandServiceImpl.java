package com.smartmall.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartmall.common.api.PageResult;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.common.model.PageQuery;
import com.smartmall.common.service.impl.BaseServiceImpl;
import com.smartmall.common.utils.BeanCopyUtils;
import com.smartmall.product.dto.BrandDTO;
import com.smartmall.product.entity.Brand;
import com.smartmall.product.entity.Product;
import com.smartmall.product.mapper.BrandMapper;
import com.smartmall.product.mapper.ProductMapper;
import com.smartmall.product.service.BrandService;
import com.smartmall.product.vo.BrandVO;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 品牌服务实现
 */
@Service
@RequiredArgsConstructor
public class BrandServiceImpl extends BaseServiceImpl<BrandMapper, Brand> implements BrandService {

    private final ProductMapper productMapper;

    @Override
    public PageResult<BrandVO> page(PageQuery query) {
        Page<Brand> result = baseMapper.selectPage(query.toPage(),
                new LambdaQueryWrapper<Brand>()
                        .orderByAsc(Brand::getSortOrder)
                        .orderByAsc(Brand::getId));
        List<BrandVO> records = BeanCopyUtils.copyList(result.getRecords(), BrandVO.class);
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Cacheable(cacheNames = "brandList")
    public List<BrandVO> listEnabled() {
        List<Brand> brands = baseMapper.selectList(new LambdaQueryWrapper<Brand>()
                .eq(Brand::getStatus, 1)
                .orderByAsc(Brand::getSortOrder)
                .orderByAsc(Brand::getId));
        return BeanCopyUtils.copyList(brands, BrandVO.class);
    }

    @Override
    @CacheEvict(cacheNames = "brandList", allEntries = true)
    public void add(BrandDTO dto) {
        AssertUtil.isTrue(baseMapper.selectCount(new LambdaQueryWrapper<Brand>()
                .eq(Brand::getName, dto.getName())) == 0, "品牌名称已存在");
        Brand brand = BeanCopyUtils.copy(dto, Brand.class);
        brand.setId(null);
        baseMapper.insert(brand);
    }

    @Override
    @CacheEvict(cacheNames = "brandList", allEntries = true)
    public void update(BrandDTO dto) {
        AssertUtil.notNull(dto.getId(), "品牌ID不能为空");
        AssertUtil.notNull(baseMapper.selectById(dto.getId()), "品牌不存在");
        Brand brand = BeanCopyUtils.copy(dto, Brand.class);
        baseMapper.updateById(brand);
    }

    @Override
    @CacheEvict(cacheNames = "brandList", allEntries = true)
    public void delete(Long id) {
        AssertUtil.notNull(id, "品牌ID不能为空");
        AssertUtil.notNull(baseMapper.selectById(id), "品牌不存在");
        AssertUtil.isTrue(productMapper.selectCount(new LambdaQueryWrapper<Product>()
                .eq(Product::getBrandId, id)) == 0, "品牌下存在商品，无法删除");
        baseMapper.deleteById(id);
    }
}
