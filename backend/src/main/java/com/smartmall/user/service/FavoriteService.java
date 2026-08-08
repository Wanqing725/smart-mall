package com.smartmall.user.service;

import com.smartmall.common.api.PageResult;
import com.smartmall.common.model.PageQuery;
import com.smartmall.common.service.BaseService;
import com.smartmall.user.dto.FavoriteDTO;
import com.smartmall.user.entity.Favorite;
import com.smartmall.user.vo.FavoriteVO;

/**
 * 商品收藏服务
 */
public interface FavoriteService extends BaseService<Favorite> {

    /**
     * 收藏商品
     *
     * @param dto 收藏参数
     */
    void add(FavoriteDTO dto);

    /**
     * 取消收藏（按收藏ID）
     *
     * @param id 收藏ID
     */
    void remove(Long id);

    /**
     * 取消收藏（按商品ID）
     *
     * @param productId 商品ID
     */
    void removeByProduct(Long productId);

    /**
     * 分页查询收藏列表
     *
     * @param query 分页参数
     * @return 分页结果
     */
    PageResult<FavoriteVO> page(PageQuery query);

    /**
     * 判断是否已收藏
     *
     * @param productId 商品ID
     * @return 是否已收藏
     */
    boolean isFavorite(Long productId);
}
