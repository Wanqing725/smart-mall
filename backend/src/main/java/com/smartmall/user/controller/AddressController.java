package com.smartmall.user.controller;

import com.smartmall.common.api.PageResult;
import com.smartmall.common.api.Result;
import com.smartmall.common.model.PageQuery;
import com.smartmall.common.validation.ValidationGroups;
import com.smartmall.user.dto.AddressDTO;
import com.smartmall.user.service.AddressService;
import com.smartmall.user.vo.AddressVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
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
 * 收货地址接口
 */
@Tag(name = "收货地址")
@RestController
@RequestMapping("/api/user/address")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    /**
     * 新增地址
     */
    @Operation(summary = "新增地址")
    @PostMapping
    public Result<Void> add(@Validated(ValidationGroups.Create.class) @RequestBody AddressDTO dto) {
        addressService.add(dto);
        return Result.success();
    }

    /**
     * 修改地址
     */
    @Operation(summary = "修改地址")
    @PutMapping
    public Result<Void> update(@Validated(ValidationGroups.Update.class) @RequestBody AddressDTO dto) {
        addressService.update(dto);
        return Result.success();
    }

    /**
     * 删除地址
     */
    @Operation(summary = "删除地址")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        addressService.delete(id);
        return Result.success();
    }

    /**
     * 分页查询地址
     */
    @Operation(summary = "分页查询地址")
    @GetMapping("/page")
    public Result<PageResult<AddressVO>> page(@Valid PageQuery query) {
        return Result.success(addressService.page(query));
    }

    /**
     * 地址列表
     */
    @Operation(summary = "地址列表")
    @GetMapping("/list")
    public Result<List<AddressVO>> list() {
        return Result.success(addressService.listAddresses());
    }

    /**
     * 设为默认地址
     */
    @Operation(summary = "设为默认地址")
    @PutMapping("/{id}/default")
    public Result<Void> setDefault(@PathVariable Long id) {
        addressService.setDefault(id);
        return Result.success();
    }
}
