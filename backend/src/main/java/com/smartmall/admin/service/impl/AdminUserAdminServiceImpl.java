package com.smartmall.admin.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartmall.admin.dto.AdminUserCreateDTO;
import com.smartmall.admin.dto.AdminUserQuery;
import com.smartmall.admin.entity.AdminUser;
import com.smartmall.admin.mapper.AdminUserMapper;
import com.smartmall.admin.service.AdminUserAdminService;
import com.smartmall.admin.vo.AdminUserVO;
import com.smartmall.common.api.PageResult;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.common.utils.BeanCopyUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理员账号管理服务实现
 */
@Service
@RequiredArgsConstructor
public class AdminUserAdminServiceImpl implements AdminUserAdminService {

    private final AdminUserMapper adminUserMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public PageResult<AdminUserVO> page(AdminUserQuery query) {
        Page<AdminUser> result = adminUserMapper.selectPage(query.toPage(),
                new LambdaQueryWrapper<AdminUser>()
                        .like(StrUtil.isNotBlank(query.getKeyword()), AdminUser::getUsername, query.getKeyword())
                        .eq(query.getStatus() != null, AdminUser::getStatus, query.getStatus())
                        .orderByDesc(AdminUser::getCreateTime));
        List<AdminUserVO> records = BeanCopyUtils.copyList(result.getRecords(), AdminUserVO.class);
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public void create(AdminUserCreateDTO dto) {
        AssertUtil.isTrue(adminUserMapper.selectCount(new LambdaQueryWrapper<AdminUser>()
                .eq(AdminUser::getUsername, dto.getUsername())) == 0, "管理员用户名已存在");
        AdminUser adminUser = new AdminUser();
        adminUser.setUsername(dto.getUsername());
        adminUser.setPassword(passwordEncoder.encode(dto.getPassword()));
        adminUser.setRealName(dto.getRealName());
        adminUser.setPhone(dto.getPhone());
        adminUser.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        adminUserMapper.insert(adminUser);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        AssertUtil.notNull(id, "管理员ID不能为空");
        AssertUtil.notNull(adminUserMapper.selectById(id), "管理员不存在");
        AdminUser update = new AdminUser();
        update.setId(id);
        update.setStatus(status);
        adminUserMapper.updateById(update);
    }
}
