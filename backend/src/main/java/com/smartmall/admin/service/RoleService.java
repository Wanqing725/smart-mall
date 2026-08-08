package com.smartmall.admin.service;

import com.smartmall.admin.dto.RoleDTO;
import com.smartmall.admin.entity.Role;
import com.smartmall.admin.vo.RoleVO;
import com.smartmall.common.service.BaseService;

import java.util.List;

/**
 * 角色服务
 */
public interface RoleService extends BaseService<Role> {

    /**
     * 角色列表
     *
     * @return 角色列表
     */
    List<RoleVO> listRoles();

    /**
     * 新增角色
     *
     * @param dto 角色参数
     */
    void add(RoleDTO dto);

    /**
     * 修改角色
     *
     * @param dto 角色参数
     */
    void update(RoleDTO dto);

    /**
     * 删除角色
     *
     * @param id 角色ID
     */
    void delete(Long id);
}
