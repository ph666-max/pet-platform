package com.pet.module.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pet.module.order.entity.CartItem;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface CartItemMapper extends BaseMapper<CartItem> {

    @Update("UPDATE cart_items SET checked = #{checked} WHERE user_id = #{userId} AND is_deleted = 0")
    void checkAllByUserId(@Param("userId") Long userId, @Param("checked") Integer checked);
}
