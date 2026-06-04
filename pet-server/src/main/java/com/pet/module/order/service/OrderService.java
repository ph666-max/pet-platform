package com.pet.module.order.service;

import com.pet.common.vo.PageVO;
import com.pet.module.order.dto.AdminOrderQueryDTO;
import com.pet.module.order.dto.OrderCreateDTO;
import com.pet.module.order.vo.OrderVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface OrderService {

    OrderVO createOrder(Long userId, OrderCreateDTO dto);

    OrderVO getById(Long userId, Long orderId);

    OrderVO getByOrderNo(Long userId, String orderNo);

    List<OrderVO> getList(Long userId);

    void cancel(Long userId, Long orderId);

    /** 更新订单状态（内部/管理后台使用） */
    void updateStatus(Long orderId, Integer newStatus);

    /** 统计指定日期范围内的订单数（管理后台） */
    Long countByDateRange(LocalDateTime start, LocalDateTime end);

    /** 汇总指定日期范围内的实付金额（管理后台） */
    BigDecimal sumAmountByDateRange(LocalDateTime start, LocalDateTime end);

    /** 查询指定日期范围内的订单列表（管理后台/报表导出） */
    List<OrderVO> getAllByDateRange(LocalDateTime start, LocalDateTime end, int limit);

    /** 管理后台分页查询订单 */
    PageVO<OrderVO> queryAdminOrders(AdminOrderQueryDTO dto);

    /** 管理后台查询订单详情（无用户校验） */
    OrderVO getAdminDetail(Long orderId);

    /** 发货（管理后台） */
    void shipOrder(Long orderId);
}
