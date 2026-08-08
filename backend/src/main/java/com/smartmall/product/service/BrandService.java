package com.smartmall.product.service;

import com.smartmall.common.api.PageResult;
import com.smartmall.common.model.PageQuery;
import com.smartmall.common.service.BaseService;
import com.smartmall.product.dto.BrandDTO;
import com.smartmall.product.entity.Brand;
import com.smartmall.product.vo.BrandVO;

import java.util.List;

/**
 * 品牌服务
 */
public interface BrandService extends BaseService<Brand> {

    /**
     * 分页查询品牌
     *
     * @param query 分页参数
     * @return 分页结果
     */
    PageResult<BrandVO> page(PageQuery query);

    /**
     * 查询启用品牌列表（前台）
     *
     * @return 品牌列表
     */
    List<BrandVO> listEnabled();

    /**
     * 新增品牌
     *
     * @param dto 品牌参数
     */
    void add(BrandDTO dto);

    /**
     * 修改品牌
     *
     * @param dto 品牌参数
     */
    void update(BrandDTO dto);

    /**
     * 删除品牌
     *
     * @param id 品牌ID
     */
    void delete(Long id);
}
