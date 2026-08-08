package com.smartmall.user.controller;

import com.smartmall.common.api.PageResult;
import com.smartmall.common.api.Result;
import com.smartmall.common.model.PageQuery;
import com.smartmall.user.dto.BrowseRecordDTO;
import com.smartmall.user.service.BrowseHistoryService;
import com.smartmall.user.vo.BrowseHistoryVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 浏览记录接口
 */
@Tag(name = "浏览记录")
@RestController
@RequestMapping("/api/user/browse")
@RequiredArgsConstructor
public class BrowseHistoryController {

    private final BrowseHistoryService browseHistoryService;

    /**
     * 记录浏览
     */
    @Operation(summary = "记录浏览")
    @PostMapping("/record")
    public Result<Void> record(@RequestBody @Valid BrowseRecordDTO dto) {
        browseHistoryService.record(dto);
        return Result.success();
    }

    /**
     * 分页查询浏览记录
     */
    @Operation(summary = "分页查询浏览记录")
    @GetMapping("/page")
    public Result<PageResult<BrowseHistoryVO>> page(@Valid PageQuery query) {
        return Result.success(browseHistoryService.page(query));
    }
}
