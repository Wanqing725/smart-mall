package com.smartmall.product.controller;

import com.smartmall.common.api.PageResult;
import com.smartmall.common.api.Result;
import com.smartmall.product.dto.SearchQuery;
import com.smartmall.product.service.BrandService;
import com.smartmall.product.service.CategoryService;
import com.smartmall.product.service.ProductService;
import com.smartmall.product.vo.BrandVO;
import com.smartmall.product.vo.CategoryVO;
import com.smartmall.product.vo.ProductDetailVO;
import com.smartmall.product.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 前台商品浏览接口
 */
@Tag(name = "前台-商品浏览")
@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {

    private final CategoryService categoryService;
    private final BrandService brandService;
    private final ProductService productService;

    /**
     * 启用分类树
     */
    @Operation(summary = "启用分类树")
    @GetMapping("/category/tree")
    public Result<List<CategoryVO>> categoryTree() {
        return Result.success(categoryService.tree(true));
    }

    /**
     * 启用品牌列表
     */
    @Operation(summary = "启用品牌列表")
    @GetMapping("/brand/list")
    public Result<List<BrandVO>> brandList() {
        return Result.success(brandService.listEnabled());
    }

    /**
     * 商品搜索
     */
    @Operation(summary = "商品搜索")
    @GetMapping("/search")
    public Result<PageResult<ProductVO>> search(@Valid SearchQuery query) {
        return Result.success(productService.search(query));
    }

    /**
     * 商品详情
     */
    @Operation(summary = "商品详情")
    @GetMapping("/{id}")
    public Result<ProductDetailVO> detail(@PathVariable Long id) {
        return Result.success(productService.detail(id));
    }
}
