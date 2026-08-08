package com.smartmall.cart.service;

import com.smartmall.cart.dto.CartAddDTO;
import com.smartmall.cart.dto.CartCheckDTO;
import com.smartmall.cart.dto.CartUpdateDTO;
import com.smartmall.cart.entity.Cart;
import com.smartmall.cart.vo.CartVO;
import com.smartmall.common.service.BaseService;

import java.util.List;

/**
 * 购物车服务
 */
public interface CartService extends BaseService<Cart> {

    /**
     * 查询当前用户购物车列表
     *
     * @return 购物车列表
     */
    List<CartVO> listCart();

    /**
     * 加入购物车（已存在则累加数量）
     *
     * @param dto 加购参数
     */
    void add(CartAddDTO dto);

    /**
     * 修改数量
     *
     * @param id  购物车ID
     * @param dto 数量参数
     */
    void updateQuantity(Long id, CartUpdateDTO dto);

    /**
     * 批量勾选/取消勾选
     *
     * @param dto 勾选参数
     */
    void check(CartCheckDTO dto);

    /**
     * 删除购物车条目
     *
     * @param id 购物车ID
     */
    void remove(Long id);
}
