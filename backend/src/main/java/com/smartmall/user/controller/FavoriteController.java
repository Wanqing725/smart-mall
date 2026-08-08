package com.smartmall.user.controller;

import com.smartmall.common.api.PageResult;
import com.smartmall.common.api.Result;
import com.smartmall.common.model.PageQuery;
import com.smartmall.user.dto.FavoriteDTO;
import com.smartmall.user.service.FavoriteService;
import com.smartmall.user.vo.FavoriteVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品收藏接口
 */
@Tag(name = "商品收藏")
@RestController
@RequestMapping("/api/user/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    /**
     * 收藏商品
     */
    @Operation(summary = "收藏商品")
    @PostMapping
    public Result<Void> add(@RequestBody @Valid FavoriteDTO dto) {
        favoriteService.add(dto);
        return Result.success();
    }

    /**
     * 取消收藏（按收藏ID）
     */
    @Operation(summary = "取消收藏（按收藏ID）")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        favoriteService.remove(id);
        return Result.success();
    }

    /**
     * 取消收藏（按商品ID）
     */
    @Operation(summary = "取消收藏（按商品ID）")
    @DeleteMapping("/product/{productId}")
    public Result<Void> removeByProduct(@PathVariable Long productId) {
        favoriteService.removeByProduct(productId);
        return Result.success();
    }

    /**
     * 分页查询收藏列表
     */
    @Operation(summary = "分页查询收藏列表")
    @GetMapping("/page")
    public Result<PageResult<FavoriteVO>> page(@Valid PageQuery query) {
        return Result.success(favoriteService.page(query));
    }

    /**
     * 判断是否已收藏
     */
    @Operation(summary = "判断是否已收藏")
    @GetMapping("/check")
    public Result<Boolean> check(@RequestParam Long productId) {
        return Result.success(favoriteService.isFavorite(productId));
    }
}
