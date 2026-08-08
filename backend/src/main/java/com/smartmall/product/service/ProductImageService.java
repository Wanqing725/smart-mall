package com.smartmall.product.service;

import com.smartmall.common.service.BaseService;
import com.smartmall.product.dto.ProductImageDTO;
import com.smartmall.product.entity.ProductImage;
import com.smartmall.product.vo.ProductImageVO;

import java.util.List;

/**
 * 商品图片服务
 */
public interface ProductImageService extends BaseService<ProductImage> {

    /**
     * 新增图片
     *
     * @param productId 商品ID
     * @param dto       图片参数
     */
    void add(Long productId, ProductImageDTO dto);

    /**
     * 删除图片
     *
     * @param id 图片ID
     */
    void delete(Long id);

    /**
     * 查询商品图片列表
     *
     * @param productId 商品ID
     * @return 图片列表
     */
    List<ProductImageVO> listByProduct(Long productId);
}
