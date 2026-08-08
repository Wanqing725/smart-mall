package com.smartmall.user.controller;

import cn.hutool.core.util.StrUtil;
import com.smartmall.common.api.Result;
import com.smartmall.common.constant.SecurityConstant;
import com.smartmall.user.dto.UpdateNicknameDTO;
import com.smartmall.user.dto.UpdatePasswordDTO;
import com.smartmall.user.service.UserService;
import com.smartmall.user.vo.UserHomeVO;
import com.smartmall.user.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户中心接口
 */
@Tag(name = "用户中心")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 用户主页
     */
    @Operation(summary = "用户主页")
    @GetMapping("/home")
    public Result<UserHomeVO> home() {
        return Result.success(userService.getHome());
    }

    /**
     * 获取用户资料
     */
    @Operation(summary = "获取用户资料")
    @GetMapping("/profile")
    public Result<UserVO> profile() {
        return Result.success(userService.getProfile());
    }

    /**
     * 修改昵称
     */
    @Operation(summary = "修改昵称")
    @PutMapping("/nickname")
    public Result<Void> updateNickname(@RequestBody @Valid UpdateNicknameDTO dto) {
        userService.updateNickname(dto);
        return Result.success();
    }

    /**
     * 修改头像（上传到 MinIO）
     */
    @Operation(summary = "修改头像")
    @PostMapping("/avatar")
    public Result<String> updateAvatar(@RequestParam("file") MultipartFile file) {
        return Result.success(userService.updateAvatar(file));
    }

    /**
     * 修改密码（修改后需重新登录）
     */
    @Operation(summary = "修改密码")
    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody @Valid UpdatePasswordDTO dto,
                                       HttpServletRequest request) {
        userService.updatePassword(dto, resolveToken(request));
        return Result.success("修改成功，请重新登录", null);
    }

    /**
     * 从请求头解析 Access Token
     */
    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader(SecurityConstant.TOKEN_HEADER);
        if (StrUtil.isNotBlank(bearerToken) && bearerToken.startsWith(SecurityConstant.TOKEN_PREFIX)) {
            return bearerToken.substring(SecurityConstant.TOKEN_PREFIX.length());
        }
        return null;
    }
}
