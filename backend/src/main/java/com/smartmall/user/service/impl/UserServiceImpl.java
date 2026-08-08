package com.smartmall.user.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.common.service.impl.BaseServiceImpl;
import com.smartmall.common.service.MinioService;
import com.smartmall.common.utils.BeanCopyUtils;
import com.smartmall.security.JwtTokenProvider;
import com.smartmall.security.SecurityUtils;
import com.smartmall.security.TokenStore;
import com.smartmall.user.dto.UpdateNicknameDTO;
import com.smartmall.user.dto.UpdatePasswordDTO;
import com.smartmall.user.entity.BrowseHistory;
import com.smartmall.user.entity.Favorite;
import com.smartmall.user.entity.User;
import com.smartmall.user.entity.UserAddress;
import com.smartmall.user.mapper.BrowseHistoryMapper;
import com.smartmall.user.mapper.FavoriteMapper;
import com.smartmall.user.mapper.UserAddressMapper;
import com.smartmall.user.mapper.UserMapper;
import com.smartmall.user.service.UserService;
import com.smartmall.user.vo.UserHomeVO;
import com.smartmall.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户中心服务实现
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends BaseServiceImpl<UserMapper, User> implements UserService {

    /**
     * 头像大小限制：5MB
     */
    private static final long MAX_AVATAR_SIZE = 5 * 1024 * 1024;

    private final PasswordEncoder passwordEncoder;
    private final MinioService minioService;
    private final TokenStore tokenStore;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserAddressMapper userAddressMapper;
    private final FavoriteMapper favoriteMapper;
    private final BrowseHistoryMapper browseHistoryMapper;

    @Override
    public UserVO getProfile() {
        return BeanCopyUtils.copy(getCurrentUserEntity(), UserVO.class);
    }

    @Override
    public void updateNickname(UpdateNicknameDTO dto) {
        User user = getCurrentUserEntity();
        User update = new User();
        update.setId(user.getId());
        update.setNickname(dto.getNickname());
        baseMapper.updateById(update);
    }

    @Override
    public String updateAvatar(MultipartFile file) {
        AssertUtil.notNull(file, "请选择头像文件");
        AssertUtil.isTrue(!file.isEmpty(), "头像文件不能为空");
        validateAvatar(file);

        User user = getCurrentUserEntity();
        String avatarUrl = minioService.upload(file, "avatar/" + user.getId());

        User update = new User();
        update.setId(user.getId());
        update.setAvatar(avatarUrl);
        baseMapper.updateById(update);
        return avatarUrl;
    }

    @Override
    public void updatePassword(UpdatePasswordDTO dto, String accessToken) {
        AssertUtil.isTrue(StrUtil.equals(dto.getNewPassword(), dto.getConfirmPassword()),
                "两次输入的新密码不一致");
        AssertUtil.isTrue(!StrUtil.equals(dto.getOldPassword(), dto.getNewPassword()),
                "新密码不能与原密码相同");

        User user = getCurrentUserEntity();
        AssertUtil.isTrue(passwordEncoder.matches(dto.getOldPassword(), user.getPassword()), "原密码错误");

        User update = new User();
        update.setId(user.getId());
        update.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        baseMapper.updateById(update);

        // 修改密码后使当前 Token 失效，强制重新登录
        if (StrUtil.isNotBlank(accessToken) && jwtTokenProvider.validateToken(accessToken)) {
            tokenStore.blacklist(accessToken, jwtTokenProvider.getRemainingTimeMillis(accessToken));
        }
        tokenStore.removeRefreshToken(user.getId());
    }

    @Override
    public UserHomeVO getHome() {
        Long userId = SecurityUtils.getUserId();
        AssertUtil.notNull(userId, "未登录或登录已过期");
        return UserHomeVO.builder()
                .user(BeanCopyUtils.copy(baseMapper.selectById(userId), UserVO.class))
                .addressCount(userAddressMapper.selectCount(
                        new LambdaQueryWrapper<UserAddress>().eq(UserAddress::getUserId, userId)))
                .favoriteCount(favoriteMapper.selectCount(
                        new LambdaQueryWrapper<Favorite>().eq(Favorite::getUserId, userId)))
                .browseCount(browseHistoryMapper.selectCount(
                        new LambdaQueryWrapper<BrowseHistory>().eq(BrowseHistory::getUserId, userId)))
                .build();
    }

    /**
     * 获取当前登录用户实体
     */
    private User getCurrentUserEntity() {
        Long userId = SecurityUtils.getUserId();
        AssertUtil.notNull(userId, "未登录或登录已过期");
        User user = baseMapper.selectById(userId);
        AssertUtil.notNull(user, "用户不存在");
        return user;
    }

    /**
     * 校验头像文件
     */
    private void validateAvatar(MultipartFile file) {
        AssertUtil.isTrue(file.getSize() <= MAX_AVATAR_SIZE, "头像文件不能超过5MB");
        String contentType = file.getContentType();
        AssertUtil.isTrue(contentType != null && contentType.startsWith("image/"), "仅支持图片文件");
    }
}
