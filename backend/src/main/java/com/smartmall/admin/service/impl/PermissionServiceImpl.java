package com.smartmall.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartmall.admin.dto.PermissionDTO;
import com.smartmall.admin.entity.Permission;
import com.smartmall.admin.entity.RolePermission;
import com.smartmall.admin.mapper.PermissionMapper;
import com.smartmall.admin.mapper.RolePermissionMapper;
import com.smartmall.admin.service.PermissionService;
import com.smartmall.admin.vo.PermissionVO;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.common.service.impl.BaseServiceImpl;
import com.smartmall.common.utils.BeanCopyUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 权限服务实现
 */
@Service
@RequiredArgsConstructor
public class PermissionServiceImpl extends BaseServiceImpl<PermissionMapper, Permission>
        implements PermissionService {

    private final RolePermissionMapper rolePermissionMapper;

    @Override
    public List<PermissionVO> tree() {
        List<Permission> permissions = baseMapper.selectList(new LambdaQueryWrapper<Permission>()
                .orderByAsc(Permission::getSortOrder)
                .orderByAsc(Permission::getId));
        Map<Long, List<PermissionVO>> childrenMap = permissions.stream()
                .map(permission -> BeanCopyUtils.copy(permission, PermissionVO.class))
                .collect(Collectors.groupingBy(PermissionVO::getParentId));
        return buildTree(0L, childrenMap);
    }

    @Override
    public void add(PermissionDTO dto) {
        AssertUtil.isTrue(baseMapper.selectCount(new LambdaQueryWrapper<Permission>()
                .eq(Permission::getCode, dto.getCode())) == 0, "权限标识已存在");
        Permission permission = BeanCopyUtils.copy(dto, Permission.class);
        permission.setId(null);
        baseMapper.insert(permission);
    }

    @Override
    public void update(PermissionDTO dto) {
        AssertUtil.notNull(dto.getId(), "权限ID不能为空");
        AssertUtil.notNull(baseMapper.selectById(dto.getId()), "权限不存在");
        Permission permission = BeanCopyUtils.copy(dto, Permission.class);
        baseMapper.updateById(permission);
    }

    @Override
    public void delete(Long id) {
        AssertUtil.notNull(id, "权限ID不能为空");
        AssertUtil.notNull(baseMapper.selectById(id), "权限不存在");
        AssertUtil.isTrue(baseMapper.selectCount(new LambdaQueryWrapper<Permission>()
                .eq(Permission::getParentId, id)) == 0, "存在子权限，无法删除");
        AssertUtil.isTrue(rolePermissionMapper.selectCount(new LambdaQueryWrapper<RolePermission>()
                .eq(RolePermission::getPermissionId, id)) == 0, "权限已分配给角色，无法删除");
        baseMapper.deleteById(id);
    }

    private List<PermissionVO> buildTree(Long parentId, Map<Long, List<PermissionVO>> childrenMap) {
        return childrenMap.getOrDefault(parentId, List.of()).stream()
                .peek(node -> node.setChildren(buildTree(node.getId(), childrenMap)))
                .toList();
    }
}
