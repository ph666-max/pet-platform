package com.pet.module.booking.enums;

import java.util.Map;
import java.util.Set;

/**
 * 预约状态枚举：值 0-4，与 service_bookings.status 定义一致
 */
public enum BookingStatusEnum {
    PENDING_CONFIRM(0, "待确认"),
    CONFIRMED(1, "已确认"),
    IN_SERVICE(2, "服务中"),
    COMPLETED(3, "已完成"),
    CANCELLED(4, "已取消");

    private final int code;
    private final String desc;

    BookingStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() { return code; }
    public String getDesc() { return desc; }

    private static final Map<Integer, Set<Integer>> TRANSITIONS = Map.of(
            0, Set.of(1, 4),  // 待确认 → 已确认 / 取消
            1, Set.of(2, 4),  // 已确认 → 服务中 / 取消
            2, Set.of(3),     // 服务中 → 已完成
            3, Set.of(),      // 已完成（终态）
            4, Set.of()       // 已取消（终态）
    );

    public static boolean canTransition(int from, int to) {
        Set<Integer> allowed = TRANSITIONS.get(from);
        return allowed != null && allowed.contains(to);
    }
}
