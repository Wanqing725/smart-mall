package com.smartmall.admin.service;

import com.smartmall.admin.dto.AdminRoleAssignDTO;
import com.smartmall.admin.dto.UserQuery;
import com.smartmall.admin.vo.RoleVO;
import com.smartmall.common.api.PageResult;
import com.smartmall.user.vo.UserVO;

import java.util.List;

/**
 * 用户管理服务（C 端用户）
 */
public interface AdminUserManageService {

    /**
     * 分页查询用户
     *
     * @param query 查询参数
     * @return 分页结果
     */
    PageResult<UserVO> page(UserQuery query);

    /**
     * 启用/禁用用户
     *
     * @param id     用户ID
     * @param status 状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 管理员角色列表
     *
     * @return 角色列表
     */
    List<RoleVO> listRoles();

    /**
     * 分配管理员角色
     *
     * @param dto 分配参数
     */
    void assignRoles(AdminRoleAssignDTO dto);
}
