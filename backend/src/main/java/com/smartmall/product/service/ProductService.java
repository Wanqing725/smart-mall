package com.smartmall.product.service;

import com.smartmall.common.api.PageResult;
import com.smartmall.common.model.PageQuery;
import com.smartmall.common.service.BaseService;
import com.smartmall.product.dto.ProductDTO;
import com.smartmall.product.dto.AdminProductQuery;
import com.smartmall.product.dto.ProductStatusDTO;
import com.smartmall.product.dto.SearchQuery;
import com.smartmall.product.entity.Product;
import com.smartmall.product.vo.ProductDetailVO;
import com.smartmall.product.vo.ProductVO;

/**
 * 商品服务
 */
public interface ProductService extends BaseService<Product> {

    /**
     * 创建商品（含 SKU 与图片）
     *
     * @param dto 商品参数
     */
    void create(ProductDTO dto);

    /**
     * 修改商品基本信息
     *
     * @param dto 商品参数
     */
    void update(ProductDTO dto);

    /**
     * 删除商品（级联删除 SKU 与图片）
     *
     * @param id 商品ID
     */
    void delete(Long id);

    /**
     * 商品上下架
     *
     * @param id  商品ID
     * @param dto 状态参数
     */
    void updateStatus(Long id, ProductStatusDTO dto);

    /**
     * 后台分页查询商品
     *
     * @param query 分页参数
     * @return 分页结果
     */
    PageResult<ProductVO> adminPage(AdminProductQuery query);

    /**
     * 前台商品搜索（分页、排序、价格区间、分类/品牌筛选、热门/新品/推荐）
     *
     * @param query 搜索参数
     * @return 分页结果
     */
    PageResult<ProductVO> search(SearchQuery query);

    /**
     * 商品详情（仅上架商品）
     *
     * @param id 商品ID
     * @return 商品详情
     */
    ProductDetailVO detail(Long id);
}
