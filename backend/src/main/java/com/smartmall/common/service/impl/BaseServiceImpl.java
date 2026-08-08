package com.smartmall.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartmall.common.service.BaseService;

import java.io.Serializable;
import java.util.Collection;

/**
 * 基础 Service 实现：继承 MyBatis-Plus ServiceImpl
 *
 * @param <M> Mapper 类型
 * @param <T> 实体类型
 */
public abstract class BaseServiceImpl<M extends BaseMapper<T>, T> extends ServiceImpl<M, T>
        implements BaseService<T> {

    /**
     * 更新实体（按主键更新）
     */
    @Override
    public boolean update(T entity) {
        return updateById(entity);
    }

    /**
     * 根据主键删除
     */
    @Override
    public boolean remove(Serializable id) {
        return removeById(id);
    }

    /**
     * 根据主键批量删除
     */
    @Override
    public boolean removeBatch(Collection<?> ids) {
        return removeBatchByIds(ids);
    }

    /**
     * 判断是否存在符合条件的数据
     */
    @Override
    public boolean exists(Wrapper<T> queryWrapper) {
        return this.count(queryWrapper) > 0;
    }
}
