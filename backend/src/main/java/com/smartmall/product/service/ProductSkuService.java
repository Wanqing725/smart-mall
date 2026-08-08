package com.smartmall.product.service;

import com.smartmall.common.service.BaseService;
import com.smartmall.product.dto.ProductSkuDTO;
import com.smartmall.product.entity.ProductSku;
import com.smartmall.product.vo.ProductSkuVO;

import java.util.List;

/**
 * 商品SKU服务
 */
public interface ProductSkuService extends BaseService<ProductSku> {

    /**
     * 新增 SKU
     *
     * @param productId 商品ID
     * @param dto       SKU 参数
     */
    void add(Long productId, ProductSkuDTO dto);

    /**
     * 修改 SKU
     *
     * @param dto SKU 参数
     */
    void update(ProductSkuDTO dto);

    /**
     * 删除 SKU
     *
     * @param id SKU ID
     */
    void delete(Long id);

    /**
     * 查询商品下 SKU 列表
     *
     * @param productId 商品ID
     * @return SKU 列表
     */
    List<ProductSkuVO> listByProduct(Long productId);
}
