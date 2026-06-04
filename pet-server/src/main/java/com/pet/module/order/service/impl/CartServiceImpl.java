package com.pet.module.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pet.common.exception.BizException;
import com.pet.common.exception.ErrorCode;
import com.pet.module.order.dto.CartItemDTO;
import com.pet.module.order.entity.CartItem;
import com.pet.module.order.mapper.CartItemMapper;
import com.pet.module.order.service.CartService;
import com.pet.module.order.vo.CartCheckoutVO;
import com.pet.module.order.vo.CartItemVO;
import com.pet.module.product.service.ProductService;
import com.pet.module.product.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartItemMapper cartItemMapper;
    private final ProductService productService;

    @Override
    @Transactional
    public void addItem(Long userId, CartItemDTO dto) {
        // 同商品同SKU合并数量
        CartItem exist = cartItemMapper.selectOne(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getUserId, userId)
                        .eq(CartItem::getProductId, dto.getProductId())
                        .eq(dto.getSkuId() != null, CartItem::getSkuId, dto.getSkuId())
        );
        if (exist != null) {
            exist.setQuantity(exist.getQuantity() + dto.getQuantity());
            cartItemMapper.updateById(exist);
        } else {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setProductId(dto.getProductId());
            item.setSkuId(dto.getSkuId());
            item.setQuantity(dto.getQuantity());
            item.setChecked(1);
            cartItemMapper.insert(item);
        }
    }

    @Override
    @Transactional
    public void updateQuantity(Long userId, Long cartItemId, Integer quantity) {
        if (quantity < 1) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "数量不能小于1");
        }
        CartItem item = cartItemMapper.selectById(cartItemId);
        if (item == null || !item.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        item.setQuantity(quantity);
        cartItemMapper.updateById(item);
    }

    @Override
    @Transactional
    public void removeItem(Long userId, Long cartItemId) {
        CartItem item = cartItemMapper.selectById(cartItemId);
        if (item == null || !item.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        cartItemMapper.deleteById(cartItemId);
    }

    // FIXED by Claude: 新增 toggleCheck / checkAll，购物车选中状态可持久化
    @Override
    @Transactional
    public void toggleCheck(Long userId, Long cartItemId, Integer checked) {
        CartItem item = cartItemMapper.selectById(cartItemId);
        if (item == null || !item.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        item.setChecked(checked != null ? checked : 0);
        cartItemMapper.updateById(item);
    }

    @Override
    @Transactional
    public void checkAll(Long userId, Integer checked) {
        cartItemMapper.checkAllByUserId(userId, checked != null ? checked : 0);
    }

    @Override
    public List<CartItemVO> getList(Long userId) {
        List<CartItem> items = cartItemMapper.selectList(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getUserId, userId)
                        .orderByDesc(CartItem::getCreateTime)
        );
        return items.stream().map(this::toVO).filter(Objects::nonNull).collect(Collectors.toList());
    }

    @Override
    public CartCheckoutVO checkout(Long userId) {
        List<CartItem> items = cartItemMapper.selectList(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getUserId, userId)
                        .eq(CartItem::getChecked, 1)
        );
        List<CartItemVO> voList = items.stream().map(this::toVO).filter(Objects::nonNull).collect(Collectors.toList());

        BigDecimal totalAmount = voList.stream()
                .map(CartItemVO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 运费暂为0，后续对接运费模板
        BigDecimal freightAmount = BigDecimal.ZERO;
        BigDecimal payAmount = totalAmount.add(freightAmount);

        CartCheckoutVO checkoutVO = new CartCheckoutVO();
        checkoutVO.setItems(voList);
        checkoutVO.setTotalAmount(totalAmount);
        checkoutVO.setFreightAmount(freightAmount);
        checkoutVO.setPayAmount(payAmount);
        return checkoutVO;
    }

    @Override
    @Transactional
    public void clearAll(Long userId) {
        cartItemMapper.delete(
                new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId)
        );
    }

    @Override
    @Transactional
    public void clearCheckedItems(Long userId) {
        List<CartItem> checkedItems = getCheckedItems(userId);
        for (CartItem item : checkedItems) {
            cartItemMapper.deleteById(item.getId());
        }
    }

    @Override
    public List<CartItem> getCheckedItems(Long userId) {
        return cartItemMapper.selectList(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getUserId, userId)
                        .eq(CartItem::getChecked, 1)
        );
    }

    private CartItemVO toVO(CartItem item) {
        // 商品可能已删除/下架，此时 getDetail 返回 null
        ProductVO product = productService.getDetail(item.getProductId());
        if (product == null) {
            return null;
        }

        CartItemVO vo = new CartItemVO();
        vo.setId(item.getId());
        vo.setProductId(item.getProductId());
        vo.setSkuId(item.getSkuId());
        vo.setQuantity(item.getQuantity());
        vo.setChecked(item.getChecked());
        vo.setProductName(product.getName());
        vo.setProductImage(product.getMainImage());
        vo.setPrice(product.getPrice());
        vo.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));

        return vo;
    }
}
