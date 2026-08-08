package com.smartmall.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartmall.common.api.PageResult;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.common.model.PageQuery;
import com.smartmall.common.service.impl.BaseServiceImpl;
import com.smartmall.common.utils.BeanCopyUtils;
import com.smartmall.security.SecurityUtils;
import com.smartmall.user.dto.AddressDTO;
import com.smartmall.user.entity.UserAddress;
import com.smartmall.user.mapper.UserAddressMapper;
import com.smartmall.user.service.AddressService;
import com.smartmall.user.vo.AddressVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 收货地址服务实现
 */
@Service
@RequiredArgsConstructor
public class AddressServiceImpl extends BaseServiceImpl<UserAddressMapper, UserAddress> implements AddressService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(AddressDTO dto) {
        Long userId = currentUserId();
        UserAddress address = BeanCopyUtils.copy(dto, UserAddress.class);
        address.setId(null);
        address.setUserId(userId);
        address.setIsDefault(dto.getIsDefault() == null ? 0 : dto.getIsDefault());
        if (address.getIsDefault() == 1) {
            clearDefault(userId);
        }
        baseMapper.insert(address);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(AddressDTO dto) {
        UserAddress address = getOwnedAddress(dto.getId());
        UserAddress update = BeanCopyUtils.copy(dto, UserAddress.class);
        update.setId(address.getId());
        update.setUserId(address.getUserId());
        if (update.getIsDefault() != null && update.getIsDefault() == 1) {
            clearDefault(address.getUserId());
        }
        baseMapper.updateById(update);
    }

    @Override
    public void delete(Long id) {
        UserAddress address = getOwnedAddress(id);
        baseMapper.deleteById(address.getId());
    }

    @Override
    public PageResult<AddressVO> page(PageQuery query) {
        Long userId = currentUserId();
        Page<UserAddress> result = baseMapper.selectPage(query.toPage(),
                new LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userId)
                        .orderByDesc(UserAddress::getIsDefault)
                        .orderByDesc(UserAddress::getCreateTime));
        List<AddressVO> records = BeanCopyUtils.copyList(result.getRecords(), AddressVO.class);
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public List<AddressVO> listAddresses() {
        Long userId = currentUserId();
        List<UserAddress> addresses = baseMapper.selectList(new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .orderByDesc(UserAddress::getIsDefault)
                .orderByDesc(UserAddress::getCreateTime));
        return BeanCopyUtils.copyList(addresses, AddressVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long id) {
        UserAddress address = getOwnedAddress(id);
        clearDefault(address.getUserId());
        UserAddress update = new UserAddress();
        update.setId(address.getId());
        update.setIsDefault(1);
        baseMapper.updateById(update);
    }

    /**
     * 获取归属当前用户的地址
     */
    private UserAddress getOwnedAddress(Long id) {
        AssertUtil.notNull(id, "地址ID不能为空");
        UserAddress address = baseMapper.selectById(id);
        AssertUtil.notNull(address, "地址不存在");
        Long userId = currentUserId();
        AssertUtil.isTrue(userId.equals(address.getUserId()), "无权操作该地址");
        return address;
    }

    /**
     * 取消用户所有默认地址
     */
    private void clearDefault(Long userId) {
        baseMapper.update(null, new LambdaUpdateWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .set(UserAddress::getIsDefault, 0));
    }

    private Long currentUserId() {
        Long userId = SecurityUtils.getUserId();
        AssertUtil.notNull(userId, "未登录或登录已过期");
        return userId;
    }
}
