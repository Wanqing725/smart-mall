package com.smartmall.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartmall.admin.dto.RoleDTO;
import com.smartmall.admin.entity.AdminRole;
import com.smartmall.admin.entity.Role;
import com.smartmall.admin.mapper.AdminRoleMapper;
import com.smartmall.admin.mapper.RoleMapper;
import com.smartmall.admin.service.RoleService;
import com.smartmall.admin.vo.RoleVO;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.common.service.impl.BaseServiceImpl;
import com.smartmall.common.utils.BeanCopyUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 角色服务实现
 */
@Service
@RequiredArgsConstructor
public class RoleServiceImpl extends BaseServiceImpl<RoleMapper, Role> implements RoleService {

    private final AdminRoleMapper adminRoleMapper;

    @Override
    public List<RoleVO> listRoles() {
        List<Role> roles = baseMapper.selectList(new LambdaQueryWrapper<Role>()
                .orderByAsc(Role::getId));
        return BeanCopyUtils.copyList(roles, RoleVO.class);
    }

    @Override
    public void add(RoleDTO dto) {
        AssertUtil.isTrue(baseMapper.selectCount(new LambdaQueryWrapper<Role>()
                .eq(Role::getCode, dto.getCode())) == 0, "角色编码已存在");
        Role role = BeanCopyUtils.copy(dto, Role.class);
        role.setId(null);
        baseMapper.insert(role);
    }

    @Override
    public void update(RoleDTO dto) {
        AssertUtil.notNull(dto.getId(), "角色ID不能为空");
        AssertUtil.notNull(baseMapper.selectById(dto.getId()), "角色不存在");
        Role role = BeanCopyUtils.copy(dto, Role.class);
        baseMapper.updateById(role);
    }

    @Override
    public void delete(Long id) {
        AssertUtil.notNull(id, "角色ID不能为空");
        AssertUtil.notNull(baseMapper.selectById(id), "角色不存在");
        AssertUtil.isTrue(adminRoleMapper.selectCount(new LambdaQueryWrapper<AdminRole>()
                .eq(AdminRole::getRoleId, id)) == 0, "角色已分配给管理员，无法删除");
        baseMapper.deleteById(id);
    }
}
