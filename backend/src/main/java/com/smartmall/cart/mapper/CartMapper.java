package com.smartmall.cart.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartmall.cart.entity.Cart;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;

/**
 * 购物车 Mapper
 */
@Mapper
public interface CartMapper extends BaseMapper<Cart> {

    /**
     * 物理删除购物车条目（购物车为临时数据，逻辑删除会占用唯一索引导致重复加购冲突）
     *
     * @param ids 购物车ID集合
     * @return 删除行数
     */
    @Delete("<script>DELETE FROM cart WHERE id IN "
            + "<foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach></script>")
    int physicalDeleteByIds(@Param("ids") Collection<Long> ids);
}
