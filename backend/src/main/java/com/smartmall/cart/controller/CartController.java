package com.smartmall.cart.controller;

import com.smartmall.cart.dto.CartAddDTO;
import com.smartmall.cart.dto.CartCheckDTO;
import com.smartmall.cart.dto.CartUpdateDTO;
import com.smartmall.cart.service.CartService;
import com.smartmall.cart.vo.CartVO;
import com.smartmall.common.api.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 购物车接口
 */
@Tag(name = "购物车")
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /**
     * 购物车列表
     */
    @Operation(summary = "购物车列表")
    @GetMapping("/list")
    public Result<List<CartVO>> list() {
        return Result.success(cartService.listCart());
    }

    /**
     * 加入购物车
     */
    @Operation(summary = "加入购物车")
    @PostMapping
    public Result<Void> add(@RequestBody @Valid CartAddDTO dto) {
        cartService.add(dto);
        return Result.success();
    }

    /**
     * 修改数量
     */
    @Operation(summary = "修改数量")
    @PutMapping("/{id}")
    public Result<Void> updateQuantity(@PathVariable Long id, @RequestBody @Valid CartUpdateDTO dto) {
        cartService.updateQuantity(id, dto);
        return Result.success();
    }

    /**
     * 批量勾选/取消勾选
     */
    @Operation(summary = "批量勾选/取消勾选")
    @PutMapping("/check")
    public Result<Void> check(@RequestBody @Valid CartCheckDTO dto) {
        cartService.check(dto);
        return Result.success();
    }

    /**
     * 删除购物车条目
     */
    @Operation(summary = "删除购物车条目")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        cartService.remove(id);
        return Result.success();
    }
}
