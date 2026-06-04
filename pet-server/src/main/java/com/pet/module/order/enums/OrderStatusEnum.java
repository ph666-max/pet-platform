// FIXED by Claude: 创建订单状态枚举+状态机流转规则，替代所有硬编码整数
package com.pet.module.order.enums;

import lombok.Getter;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Getter
//状态机
public enum OrderStatusEnum {

    PENDING_PAYMENT(10, "待支付"),
    PENDING_SHIP_OR_ARRIVAL(20, "待发货(零售)/待到店(服务)"),
    IN_TRANSIT_OR_SERVICE(30, "运输中(零售)/服务中(服务)"),
    PENDING_REVIEW(40, "待评价"),
    COMPLETED(50, "已完成"),
    CANCELLED(99, "已取消");

    private final int code;
    private final String desc;

    OrderStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    // 根据状态码获取枚举
    public static OrderStatusEnum fromCode(int code) {
        for (OrderStatusEnum s : values()) {
            if (s.code == code) return s;
        }
        throw new IllegalArgumentException("未知订单状态: " + code);
    }

    // ===== 状态流转规则 =====

    /** 零售订单允许的状态流转 */
    private static final Map<Integer, Set<Integer>> RETAIL_TRANSITIONS = Map.of(
        10, Set.of(20, 99),  // 待支付 → 待发货 / 已取消
        20, Set.of(30, 99),  // 待发货 → 运输中 / 已取消
        30, Set.of(40),      // 运输中 → 待评价
        40, Set.of(50)       // 待评价 → 已完成
    );

    /** 服务订单允许的状态流转 */
    private static final Map<Integer, Set<Integer>> SERVICE_TRANSITIONS = Map.of(
        10, Set.of(20, 99),  // 待支付 → 待到店 / 已取消
        20, Set.of(30, 99),  // 待到店 → 服务中 / 已取消
        30, Set.of(40),      // 服务中 → 待评价
        40, Set.of(50)       // 待评价 → 已完成
    );

    /** 寄养订单允许的状态流转（无物流/无评价，支付即完成） */
    private static final Map<Integer, Set<Integer>> FOSTER_TRANSITIONS = Map.of(
        10, Set.of(50, 99),  // 待支付 → 已完成 / 已取消
        50, Set.of()         // 已完成 → 终态
    );

    /**
     * 判断状态流转是否合法
     * @param orderType 订单类型（1零售 2服务 3寄养）
     * @param from 当前状态码
     * @param to 目标状态码
     */
    public static boolean canTransition(int orderType, int from, int to) {
        Map<Integer, Set<Integer>> transitions;
        if (orderType == OrderTypeEnum.RETAIL.getCode()) {
            transitions = RETAIL_TRANSITIONS;
        } else if (orderType == OrderTypeEnum.FOSTER.getCode()) {
            transitions = FOSTER_TRANSITIONS;
        } else {
            transitions = SERVICE_TRANSITIONS;
        }
        return transitions.getOrDefault(from, Set.of()).contains(to);
        //就是带着状态码去这个集合里面找到这个状态码，如果这个集合里面有这个状态码，就返回true，如果没有，就返回false
    }

    /**
     * 判断状态流转是否合法（按订单类型枚举）
     */
    public static boolean canTransition(OrderTypeEnum orderType, int from, int to) {
        return canTransition(orderType.getCode(), from, to);
    }
}
