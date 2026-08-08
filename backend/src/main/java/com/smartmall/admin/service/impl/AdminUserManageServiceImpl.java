package com.smartmall.admin.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartmall.admin.dto.AdminRoleAssignDTO;
import com.smartmall.admin.dto.UserQuery;
import com.smartmall.admin.entity.AdminRole;
import com.smartmall.admin.entity.Role;
import com.smartmall.admin.mapper.AdminRoleMapper;
import com.smartmall.admin.mapper.RoleMapper;
import com.smartmall.admin.service.AdminUserManageService;
import com.smartmall.admin.vo.RoleVO;
import com.smartmall.common.api.PageResult;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.common.utils.BeanCopyUtils;
import com.smartmall.user.entity.User;
import com.smartmall.user.mapper.UserMapper;
import com.smartmall.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户管理服务实现
 */
@Service
@RequiredArgsConstructor
public class AdminUserManageServiceImpl implements AdminUserManageService {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final AdminRoleMapper adminRoleMapper;

    @Override
    public PageResult<UserVO> page(UserQuery query) {
        Page<User> result = userMapper.selectPage(query.toPage(),
                new LambdaQueryWrapper<User>()
                        .and(StrUtil.isNotBlank(query.getKeyword()), wrapper -> wrapper
                                .like(User::getUsername, query.getKeyword())
                                .or().like(User::getNickname, query.getKeyword())
                                .or().like(User::getPhone, query.getKeyword()))
                        .eq(query.getStatus() != null, User::getStatus, query.getStatus())
                        .orderByDesc(User::getCreateTime));
        List<UserVO> records = BeanCopyUtils.copyList(result.getRecords(), UserVO.class);
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        AssertUtil.notNull(id, "用户ID不能为空");
        AssertUtil.notNull(userMapper.selectById(id), "用户不存在");
        User update = new User();
        update.setId(id);
        update.setStatus(status);
        userMapper.updateById(update);
    }

    @Override
    public List<RoleVO> listRoles() {
        List<Role> roles = roleMapper.selectList(new LambdaQueryWrapper<Role>()
                .eq(Role::getStatus, 1)
                .orderByAsc(Role::getId));
        return BeanCopyUtils.copyList(roles, RoleVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(AdminRoleAssignDTO dto) {
        AssertUtil.notNull(dto.getAdminUserId(), "管理员ID不能为空");
        adminRoleMapper.delete(new LambdaQueryWrapper<AdminRole>()
                .eq(AdminRole::getAdminUserId, dto.getAdminUserId()));
        if (dto.getRoleIds() != null) {
            for (Long roleId : dto.getRoleIds()) {
                AdminRole adminRole = new AdminRole();
                adminRole.setAdminUserId(dto.getAdminUserId());
                adminRole.setRoleId(roleId);
                adminRoleMapper.insert(adminRole);
            }
        }
    }
}
