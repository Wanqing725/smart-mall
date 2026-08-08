package com.smartmall.product.controller;

import com.smartmall.common.api.PageResult;
import com.smartmall.common.api.Result;
import com.smartmall.common.model.PageQuery;
import com.smartmall.product.dto.ProductDTO;
import com.smartmall.product.dto.AdminProductQuery;
import com.smartmall.product.dto.ProductImageDTO;
import com.smartmall.product.dto.ProductSkuDTO;
import com.smartmall.product.dto.ProductStatusDTO;
import com.smartmall.product.service.ProductImageService;
import com.smartmall.product.service.ProductService;
import com.smartmall.product.service.ProductSkuService;
import com.smartmall.product.vo.ProductVO;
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

/**
 * 后台商品管理接口
 */
@Tag(name = "后台-商品管理")
@RestController
@RequestMapping("/api/admin/product")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;
    private final ProductSkuService skuService;
    private final ProductImageService imageService;

    /**
     * 分页查询商品
     */
    @Operation(summary = "分页查询商品")
    @GetMapping("/page")
    public Result<PageResult<ProductVO>> page(@Valid AdminProductQuery query) {
        return Result.success(productService.adminPage(query));
    }

    /**
     * 创建商品（含 SKU 与图片）
     */
    @Operation(summary = "创建商品")
    @PostMapping
    public Result<Void> create(@RequestBody @Valid ProductDTO dto) {
        productService.create(dto);
        return Result.success();
    }

    /**
     * 修改商品基本信息
     */
    @Operation(summary = "修改商品基本信息")
    @PutMapping
    public Result<Void> update(@RequestBody @Valid ProductDTO dto) {
        productService.update(dto);
        return Result.success();
    }

    /**
     * 删除商品
     */
    @Operation(summary = "删除商品")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return Result.success();
    }

    /**
     * 商品上下架
     */
    @Operation(summary = "商品上下架")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody @Valid ProductStatusDTO dto) {
        productService.updateStatus(id, dto);
        return Result.success();
    }

    /**
     * 新增 SKU
     */
    @Operation(summary = "新增 SKU")
    @PostMapping("/{productId}/sku")
    public Result<Void> addSku(@PathVariable Long productId, @RequestBody @Valid ProductSkuDTO dto) {
        skuService.add(productId, dto);
        return Result.success();
    }

    /**
     * 修改 SKU
     */
    @Operation(summary = "修改 SKU")
    @PutMapping("/sku/{id}")
    public Result<Void> updateSku(@PathVariable Long id, @RequestBody @Valid ProductSkuDTO dto) {
        dto.setId(id);
        skuService.update(dto);
        return Result.success();
    }

    /**
     * 删除 SKU
     */
    @Operation(summary = "删除 SKU")
    @DeleteMapping("/sku/{id}")
    public Result<Void> deleteSku(@PathVariable Long id) {
        skuService.delete(id);
        return Result.success();
    }

    /**
     * 新增商品图片
     */
    @Operation(summary = "新增商品图片")
    @PostMapping("/{productId}/image")
    public Result<Void> addImage(@PathVariable Long productId, @RequestBody @Valid ProductImageDTO dto) {
        imageService.add(productId, dto);
        return Result.success();
    }

    /**
     * 删除商品图片
     */
    @Operation(summary = "删除商品图片")
    @DeleteMapping("/image/{id}")
    public Result<Void> deleteImage(@PathVariable Long id) {
        imageService.delete(id);
        return Result.success();
    }
}
