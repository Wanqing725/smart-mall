package com.smartmall.admin.service;

import com.smartmall.admin.dto.PermissionDTO;
import com.smartmall.admin.entity.Permission;
import com.smartmall.admin.vo.PermissionVO;
import com.smartmall.common.service.BaseService;

import java.util.List;

/**
 * 权限服务
 */
public interface PermissionService extends BaseService<Permission> {

    /**
     * 权限树
     *
     * @return 权限树
     */
    List<PermissionVO> tree();

    /**
     * 新增权限
     *
     * @param dto 权限参数
     */
    void add(PermissionDTO dto);

    /**
     * 修改权限
     *
     * @param dto 权限参数
     */
    void update(PermissionDTO dto);

    /**
     * 删除权限
     *
     * @param id 权限ID
     */
    void delete(Long id);
}
