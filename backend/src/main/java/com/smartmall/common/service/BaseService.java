package com.smartmall.common.service;

import com.baomidou.mybatisplus.extension.service.IService;

import java.io.Serializable;
import java.util.Collection;

/**
 * 基础 Service 接口：继承 MyBatis-Plus IService
 * 至少提供：save / update / remove / removeBatch / getById / list / page / count / exists
 * 其中 save、getById、list、page、count、exists 由 IService 提供，update、remove、removeBatch 为本接口扩展
 *
 * @param <T> 实体类型
 */
public interface BaseService<T> extends IService<T> {

    /**
     * 更新实体（按主键更新）
     *
     * @param entity 实体
     * @return 是否成功
     */
    boolean update(T entity);

    /**
     * 根据主键删除
     *
     * @param id 主键
     * @return 是否成功
     */
    boolean remove(Serializable id);

    /**
     * 根据主键批量删除
     *
     * @param ids 主键集合
     * @return 是否成功
     */
    boolean removeBatch(Collection<?> ids);

}
