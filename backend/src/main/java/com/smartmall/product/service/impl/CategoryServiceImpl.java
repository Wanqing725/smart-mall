package com.smartmall.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartmall.category.entity.Category;
import com.smartmall.category.mapper.CategoryMapper;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.common.service.impl.BaseServiceImpl;
import com.smartmall.common.utils.BeanCopyUtils;
import com.smartmall.product.dto.CategoryDTO;
import com.smartmall.product.service.CategoryService;
import com.smartmall.product.vo.CategoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商品分类服务实现
 */
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl extends BaseServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Override
    @Cacheable(cacheNames = "categoryTree", key = "#onlyEnabled")
    public List<CategoryVO> tree(boolean onlyEnabled) {
        List<Category> categories = baseMapper.selectList(new LambdaQueryWrapper<Category>()
                .orderByAsc(Category::getSortOrder)
                .orderByAsc(Category::getId));
        Map<Long, List<CategoryVO>> childrenMap = categories.stream()
                .map(category -> BeanCopyUtils.copy(category, CategoryVO.class))
                .collect(Collectors.groupingBy(CategoryVO::getParentId));
        return buildTree(0L, childrenMap, onlyEnabled);
    }

    @Override
    @CacheEvict(cacheNames = "categoryTree", allEntries = true)
    public void add(CategoryDTO dto) {
        if (dto.getParentId() != 0) {
            AssertUtil.notNull(baseMapper.selectById(dto.getParentId()), "父分类不存在");
        }
        Category category = BeanCopyUtils.copy(dto, Category.class);
        category.setId(null);
        baseMapper.insert(category);
    }

    @Override
    @CacheEvict(cacheNames = "categoryTree", allEntries = true)
    public void update(CategoryDTO dto) {
        AssertUtil.notNull(dto.getId(), "分类ID不能为空");
        AssertUtil.notNull(baseMapper.selectById(dto.getId()), "分类不存在");
        Category category = BeanCopyUtils.copy(dto, Category.class);
        baseMapper.updateById(category);
    }

    @Override
    @CacheEvict(cacheNames = "categoryTree", allEntries = true)
    public void delete(Long id) {
        AssertUtil.notNull(id, "分类ID不能为空");
        AssertUtil.notNull(baseMapper.selectById(id), "分类不存在");
        AssertUtil.isTrue(baseMapper.selectCount(new LambdaQueryWrapper<Category>()
                .eq(Category::getParentId, id)) == 0, "存在子分类，无法删除");
        baseMapper.deleteById(id);
    }

    /**
     * 递归构建分类树
     */
    private List<CategoryVO> buildTree(Long parentId, Map<Long, List<CategoryVO>> childrenMap, boolean onlyEnabled) {
        return childrenMap.getOrDefault(parentId, List.of()).stream()
                .filter(node -> !onlyEnabled || node.getStatus() == 1)
                .peek(node -> node.setChildren(buildTree(node.getId(), childrenMap, onlyEnabled)))
                .toList();
    }
}
