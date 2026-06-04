package com.pet.module.order.service;

import com.pet.module.order.dto.CartItemDTO;
import com.pet.module.order.entity.CartItem;
import com.pet.module.order.vo.CartCheckoutVO;
import com.pet.module.order.vo.CartItemVO;

import java.util.List;

public interface CartService {

    void addItem(Long userId, CartItemDTO dto);

    void updateQuantity(Long userId, Long cartItemId, Integer quantity);

    void removeItem(Long userId, Long cartItemId);

    void toggleCheck(Long userId, Long cartItemId, Integer checked);

    void checkAll(Long userId, Integer checked);

    List<CartItemVO> getList(Long userId);

    CartCheckoutVO checkout(Long userId);

    /** 清空用户全部购物车 */
    void clearAll(Long userId);

    /** 下单后清除已选中的购物车项 */
    void clearCheckedItems(Long userId);

    /** 获取用户选中的购物车项实体列表（供订单创建使用） */
    List<CartItem> getCheckedItems(Long userId);
}
