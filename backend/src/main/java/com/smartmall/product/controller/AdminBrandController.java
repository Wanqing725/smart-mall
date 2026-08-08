package com.smartmall.product.controller;

import com.smartmall.common.api.PageResult;
import com.smartmall.common.api.Result;
import com.smartmall.common.model.PageQuery;
import com.smartmall.product.dto.BrandDTO;
import com.smartmall.product.service.BrandService;
import com.smartmall.product.vo.BrandVO;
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
 * 后台品牌管理接口
 */
@Tag(name = "后台-品牌管理")
@RestController
@RequestMapping("/api/admin/brand")
@RequiredArgsConstructor
public class AdminBrandController {

    private final BrandService brandService;

    /**
     * 分页查询品牌
     */
    @Operation(summary = "分页查询品牌")
    @GetMapping("/page")
    public Result<PageResult<BrandVO>> page(@Valid PageQuery query) {
        return Result.success(brandService.page(query));
    }

    /**
     * 新增品牌
     */
    @Operation(summary = "新增品牌")
    @PostMapping
    public Result<Void> add(@RequestBody @Valid BrandDTO dto) {
        brandService.add(dto);
        return Result.success();
    }

    /**
     * 修改品牌
     */
    @Operation(summary = "修改品牌")
    @PutMapping
    public Result<Void> update(@RequestBody @Valid BrandDTO dto) {
        brandService.update(dto);
        return Result.success();
    }

    /**
     * 删除品牌
     */
    @Operation(summary = "删除品牌")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        brandService.delete(id);
        return Result.success();
    }
}
