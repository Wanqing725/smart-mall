package com.smartmall.admin.service;

import com.smartmall.admin.dto.AdminUserCreateDTO;
import com.smartmall.admin.dto.AdminUserQuery;
import com.smartmall.admin.vo.AdminUserVO;
import com.smartmall.common.api.PageResult;

/**
 * 管理员账号管理服务
 */
public interface AdminUserAdminService {

    PageResult<AdminUserVO> page(AdminUserQuery query);

    void create(AdminUserCreateDTO dto);

    void updateStatus(Long id, Integer status);
}
