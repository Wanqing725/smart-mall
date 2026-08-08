package com.smartmall.user.service;

import com.smartmall.common.service.BaseService;
import com.smartmall.user.dto.UpdateNicknameDTO;
import com.smartmall.user.dto.UpdatePasswordDTO;
import com.smartmall.user.entity.User;
import com.smartmall.user.vo.UserHomeVO;
import com.smartmall.user.vo.UserVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户中心服务
 */
public interface UserService extends BaseService<User> {

    /**
     * 获取当前登录用户资料
     *
     * @return 用户信息
     */
    UserVO getProfile();

    /**
     * 修改昵称
     *
     * @param dto 修改昵称参数
     */
    void updateNickname(UpdateNicknameDTO dto);

    /**
     * 修改头像（上传到 MinIO）
     *
     * @param file 头像文件
     * @return 头像 URL
     */
    String updateAvatar(MultipartFile file);

    /**
     * 修改密码（修改后强制重新登录）
     *
     * @param dto         修改密码参数
     * @param accessToken 当前 Access Token
     */
    void updatePassword(UpdatePasswordDTO dto, String accessToken);

    /**
     * 用户主页（资料 + 各类数量）
     *
     * @return 主页数据
     */
    UserHomeVO getHome();
}
