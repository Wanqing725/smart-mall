package com.smartmall.operation.controller;

import com.smartmall.common.api.Result;
import com.smartmall.operation.service.NoticeService;
import com.smartmall.operation.vo.NoticeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 前台公告接口
 */
@Tag(name = "前台-公告")
@RestController
@RequestMapping("/api/notice")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    @Operation(summary = "已发布公告列表")
    @GetMapping("/list")
    public Result<List<NoticeVO>> list() {
        return Result.success(noticeService.listEnabled());
    }
}
