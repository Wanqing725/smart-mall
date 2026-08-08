package com.smartmall.product.service;

import com.smartmall.common.service.BaseService;
import com.smartmall.category.entity.Category;
import com.smartmall.product.dto.CategoryDTO;
import com.smartmall.product.vo.CategoryVO;

import java.util.List;

/**
 * 商品分类服务
 */
public interface CategoryService extends BaseService<Category> {

    /**
     * 分类树
     *
     * @param onlyEnabled 是否只返回启用分类（前台 true，后台 false）
     * @return 分类树
     */
    List<CategoryVO> tree(boolean onlyEnabled);

    /**
     * 新增分类
     *
     * @param dto 分类参数
     */
    void add(CategoryDTO dto);

    /**
     * 修改分类
     *
     * @param dto 分类参数
     */
    void update(CategoryDTO dto);

    /**
     * 删除分类
     *
     * @param id 分类ID
     */
    void delete(Long id);
}
