package com.smartmall.user.service;

import com.smartmall.common.api.PageResult;
import com.smartmall.common.model.PageQuery;
import com.smartmall.common.service.BaseService;
import com.smartmall.user.dto.AddressDTO;
import com.smartmall.user.entity.UserAddress;
import com.smartmall.user.vo.AddressVO;

import java.util.List;

/**
 * 收货地址服务
 */
public interface AddressService extends BaseService<UserAddress> {

    /**
     * 新增地址
     *
     * @param dto 地址参数
     */
    void add(AddressDTO dto);

    /**
     * 修改地址
     *
     * @param dto 地址参数
     */
    void update(AddressDTO dto);

    /**
     * 删除地址
     *
     * @param id 地址ID
     */
    void delete(Long id);

    /**
     * 分页查询地址
     *
     * @param query 分页参数
     * @return 分页结果
     */
    PageResult<AddressVO> page(PageQuery query);

    /**
     * 查询当前用户地址列表
     *
     * @return 地址列表
     */
    List<AddressVO> listAddresses();

    /**
     * 设为默认地址
     *
     * @param id 地址ID
     */
    void setDefault(Long id);
}
