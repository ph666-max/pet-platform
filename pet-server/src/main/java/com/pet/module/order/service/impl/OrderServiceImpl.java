package com.pet.module.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pet.common.exception.BizException;
import com.pet.common.exception.ErrorCode;
import com.pet.common.util.SnowflakeIdUtil;
import com.pet.common.vo.PageVO;
import com.pet.module.order.dto.AdminOrderQueryDTO;
import com.pet.module.order.dto.OrderCreateDTO;
import com.pet.module.order.entity.CartItem;
import com.pet.module.order.entity.Order;
import com.pet.module.order.entity.OrderItem;
import com.pet.module.order.enums.OrderStatusEnum;
import com.pet.module.order.enums.OrderTypeEnum;
import com.pet.module.order.event.OrderCancelledEvent;
import com.pet.module.order.mapper.OrderItemMapper;
import com.pet.module.order.mapper.OrderMapper;
import com.pet.module.order.service.CartService;
import com.pet.module.order.service.OrderService;
import com.pet.module.order.vo.OrderItemVO;
import com.pet.module.order.vo.OrderVO;
import com.pet.module.marketing.service.CouponService;
import com.pet.module.product.service.ProductService;
import com.pet.module.product.service.SkuService;
import com.pet.module.product.vo.ProductVO;
import com.pet.module.user.entity.Address;
import com.pet.module.user.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartService cartService;
    private final SkuService skuService;
    private final ProductService productService;
    private final CouponService couponService;
    private final AddressService addressService;
    private final ObjectMapper objectMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public OrderVO createOrder(Long userId, OrderCreateDTO dto) {
        // 1. 构建订单明细（支持两种模式）
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        Map<Long, Integer> skuQuantities = new LinkedHashMap<>();
        boolean isBuyNow = dto.getProductId() != null;

        if (isBuyNow) {
            // 立即购买模式：直接从商品创建订单项
            int qty = (dto.getQuantity() != null && dto.getQuantity() > 0) ? dto.getQuantity() : 1;
            ProductVO product = productService.getDetail(dto.getProductId());
            BigDecimal price = product.getPrice();
            BigDecimal subtotal = price.multiply(BigDecimal.valueOf(qty));
            totalAmount = subtotal;

            if (dto.getSkuId() != null) {
                skuQuantities.put(dto.getSkuId(), qty);
            }

            OrderItem item = new OrderItem();
            item.setProductId(dto.getProductId());
            item.setSkuId(dto.getSkuId());
            item.setProductName(product.getName());
            item.setProductImage(product.getMainImage());
            item.setPrice(price);
            item.setQuantity(qty);
            item.setSubtotal(subtotal);
            orderItems.add(item);
        } else {
            // 购物车结算模式
            List<CartItem> cartItems = cartService.getCheckedItems(userId);
            if (cartItems.isEmpty()) {
                throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "购物车为空");
            }

            for (CartItem cartItem : cartItems) {
                ProductVO product = productService.getDetail(cartItem.getProductId());
                BigDecimal price = product.getPrice();
                BigDecimal subtotal = price.multiply(BigDecimal.valueOf(cartItem.getQuantity()));
                totalAmount = totalAmount.add(subtotal);

                if (cartItem.getSkuId() != null) {
                    skuQuantities.put(cartItem.getSkuId(),
                            skuQuantities.getOrDefault(cartItem.getSkuId(), 0) + cartItem.getQuantity());
                }

                OrderItem item = new OrderItem();
                item.setProductId(cartItem.getProductId());
                item.setSkuId(cartItem.getSkuId());
                item.setProductName(product.getName());
                item.setProductImage(product.getMainImage());
                item.setPrice(price);
                item.setQuantity(cartItem.getQuantity());
                item.setSubtotal(subtotal);
                orderItems.add(item);
            }
        }

        // 2. 地址快照
        List<Address> addresses = addressService.getUserAddresses(userId);
        Address address = addresses.stream()
                .filter(a -> a.getId().equals(dto.getAddressId()))
                .findFirst()
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND.getCode(), "地址不存在"));
        String addressSnapshot;
        try {
            addressSnapshot = objectMapper.writeValueAsString(address);
        } catch (JsonProcessingException e) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "地址数据格式错误");
        }

        // 3. 预占库存
        if (!skuQuantities.isEmpty()) {
            skuService.batchDeduct(skuQuantities);
        }

        // 4. 优惠券
        BigDecimal discountAmount = BigDecimal.ZERO;
        Long couponId = null;
        if (dto.getUserCouponId() != null) {
            discountAmount = couponService.validate(userId, dto.getUserCouponId(), totalAmount);
            couponId = couponService.getCouponIdByUserCouponId(dto.getUserCouponId());
        }

        // 5. 创建订单
        Order order = new Order();
        order.setId(SnowflakeIdUtil.nextId());
        order.setOrderNo(SnowflakeIdUtil.nextIdStr());
        order.setUserId(userId);
        order.setType(OrderTypeEnum.RETAIL.getCode());
        order.setStatus(OrderStatusEnum.PENDING_PAYMENT.getCode());
        order.setTotalAmount(totalAmount);
        order.setFreightAmount(BigDecimal.ZERO);
        order.setDiscountAmount(discountAmount);
        order.setPayAmount(totalAmount.subtract(discountAmount));
        order.setCouponId(couponId);
        order.setAddressSnapshot(addressSnapshot);
        order.setDeliveryDate(dto.getDeliveryDate());
        order.setDeliveryTimeSlot(dto.getDeliveryTimeSlot());
        order.setRemark(dto.getRemark());
        orderMapper.insert(order);

        // 6. 创建订单明细
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        // 7. 购物车模式才清空已购项
        if (!isBuyNow) {
            cartService.clearCheckedItems(userId);
        }

        // 8. 标记优惠券已使用
        if (dto.getUserCouponId() != null) {
            couponService.markUsed(dto.getUserCouponId(), order.getId());
        }

        return getById(userId, order.getId());
    }

    @Override
    public OrderVO getById(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        return toVO(order);
    }

    @Override
    public OrderVO getByOrderNo(Long userId, String orderNo) {
        Order order = orderMapper.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo)
        );
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        return toVO(order);
    }

    @Override
    public List<OrderVO> getList(Long userId) {
        List<Order> orders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getUserId, userId)
                        .orderByDesc(Order::getCreateTime)
        );
        return orders.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void cancel(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        // FIXED by Claude: 使用状态机校验替代硬编码
        if (!OrderStatusEnum.canTransition(order.getType(), order.getStatus(),
                OrderStatusEnum.CANCELLED.getCode())) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "当前订单状态不可取消");
        }

        // 回滚库存
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId)
        );
        for (OrderItem item : items) {
            if (item.getSkuId() != null) {
                skuService.rollbackStock(item.getSkuId(), item.getQuantity());
            }
        }

        order.setStatus(OrderStatusEnum.CANCELLED.getCode());
        orderMapper.updateById(order);

        if (order.getCouponId() != null) {
            couponService.rollbackUsed(orderId);
        }

        eventPublisher.publishEvent(new OrderCancelledEvent(
                order.getId(), order.getOrderNo(), order.getUserId(), order.getType()));
    }

    @Override
    public void updateStatus(Long orderId, Integer newStatus) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        order.setStatus(newStatus);
        orderMapper.updateById(order);
    }

    @Override
    public Long countByDateRange(LocalDateTime start, LocalDateTime end) {
        return orderMapper.selectCount(
                new LambdaQueryWrapper<Order>()
                        .ge(Order::getCreateTime, start)
                        .le(Order::getCreateTime, end));
    }

    @Override
    public BigDecimal sumAmountByDateRange(LocalDateTime start, LocalDateTime end) {
        BigDecimal result = orderMapper.sumPayAmountByDateRange(start, end);
        return result != null ? result : BigDecimal.ZERO;
    }

    @Override
    public List<OrderVO> getAllByDateRange(LocalDateTime start, LocalDateTime end, int limit) {
        List<Order> orders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .ge(Order::getCreateTime, start)
                        .le(Order::getCreateTime, end)
                        .orderByDesc(Order::getCreateTime)
                        .last("LIMIT " + Math.min(limit, 10000)));
        return orders.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public PageVO<OrderVO> queryAdminOrders(AdminOrderQueryDTO dto) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>();

        if (dto.getOrderNo() != null && !dto.getOrderNo().isBlank()) {
            wrapper.like(Order::getOrderNo, dto.getOrderNo().trim());
        }
        if (dto.getStatus() != null) {
            wrapper.eq(Order::getStatus, dto.getStatus());
        }
        if (dto.getType() != null) {
            wrapper.eq(Order::getType, dto.getType());
        }
        if (dto.getStartDate() != null && !dto.getStartDate().isBlank()) {
            wrapper.ge(Order::getCreateTime, dto.getStartDate().trim() + " 00:00:00");
        }
        if (dto.getEndDate() != null && !dto.getEndDate().isBlank()) {
            wrapper.le(Order::getCreateTime, dto.getEndDate().trim() + " 23:59:59");
        }

        wrapper.orderByDesc(Order::getCreateTime);

        // 分页查询
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Order> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(dto.getPage(), dto.getSize());
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Order> result =
                orderMapper.selectPage(page, wrapper);

        List<OrderVO> records = result.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());

        return new PageVO<>(records, result.getTotal(), dto.getPage(), dto.getSize());
    }

    @Override
    public OrderVO getAdminDetail(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        return toVO(order);
    }

    @Override
    @Transactional
    public void shipOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        if (order.getType() != OrderTypeEnum.RETAIL.getCode()) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "仅零售订单支持发货");
        }
        if (!OrderStatusEnum.canTransition(order.getType(), order.getStatus(),
                OrderStatusEnum.IN_TRANSIT_OR_SERVICE.getCode())) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "当前订单状态不可发货");
        }
        order.setStatus(OrderStatusEnum.IN_TRANSIT_OR_SERVICE.getCode());
        order.setShipTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    private OrderVO toVO(Order order) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setType(order.getType());
        vo.setStatus(order.getStatus());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setPayAmount(order.getPayAmount());
        vo.setFreightAmount(order.getFreightAmount());
        vo.setDiscountAmount(order.getDiscountAmount());
        // FIXED by Claude: 补 addressSnapshot 映射
        vo.setAddressSnapshot(order.getAddressSnapshot());
        vo.setDeliveryDate(order.getDeliveryDate());
        vo.setDeliveryTimeSlot(order.getDeliveryTimeSlot());
        vo.setRemark(order.getRemark());
        vo.setPayTime(order.getPayTime());
        vo.setCreateTime(order.getCreateTime());

        // 查询订单明细
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
        );
        vo.setItems(items.stream().map(this::toItemVO).collect(Collectors.toList()));

        return vo;
    }

    private OrderItemVO toItemVO(OrderItem item) {
        OrderItemVO vo = new OrderItemVO();
        vo.setProductId(item.getProductId());
        vo.setSkuId(item.getSkuId());
        vo.setProductName(item.getProductName());
        vo.setProductImage(item.getProductImage());
        vo.setSkuSpecs(item.getSkuSpecs());
        vo.setPrice(item.getPrice());
        vo.setQuantity(item.getQuantity());
        vo.setSubtotal(item.getSubtotal());
        return vo;
    }
}
