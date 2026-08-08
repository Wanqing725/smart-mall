package com.smartmall.operation.controller;

import com.smartmall.common.api.PageResult;
import com.smartmall.common.api.Result;
import com.smartmall.common.model.PageQuery;
import com.smartmall.operation.dto.NoticeDTO;
import com.smartmall.operation.service.NoticeService;
import com.smartmall.operation.vo.NoticeVO;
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
 * 后台公告管理接口
 */
@Tag(name = "后台-公告管理")
@RestController
@RequestMapping("/api/admin/notice")
@RequiredArgsConstructor
public class AdminNoticeController {

    private final NoticeService noticeService;

    @Operation(summary = "分页查询公告")
    @GetMapping("/page")
    public Result<PageResult<NoticeVO>> page(@Valid PageQuery query) {
        return Result.success(noticeService.page(query));
    }

    @Operation(summary = "新增公告")
    @PostMapping
    public Result<Void> add(@RequestBody @Valid NoticeDTO dto) {
        noticeService.add(dto);
        return Result.success();
    }

    @Operation(summary = "修改公告")
    @PutMapping
    public Result<Void> update(@RequestBody @Valid NoticeDTO dto) {
        noticeService.update(dto);
        return Result.success();
    }

    @Operation(summary = "删除公告")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.delete(id);
        return Result.success();
    }
}
