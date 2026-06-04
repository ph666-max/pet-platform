package com.pet.module.foster.enums;

import lombok.Getter;

@Getter
public enum FosterStatusEnum {

    PENDING_CHECKIN(10, "待入住"),
    FOSTERING(20, "寄养中"),
    CHECKED_OUT(30, "已退房"),
    PENDING_SETTLEMENT(40, "待结算"),
    COMPLETED(50, "已完成"),
    CANCELLED(99, "已取消");

    private final int code;
    private final String desc;

    FosterStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static boolean canTransition(int from, int to) {
        return switch (from) {
            case 10 -> to == 20 || to == 99; // 待入住 → 寄养中 或 取消
            case 20 -> to == 30 || to == 40 || to == 99; // 寄养中 → 已退房 / 待结算 / 取消
            case 30 -> to == 40;             // 已退房 → 待结算
            case 40 -> to == 50;             // 待结算 → 已完成
            default -> false;
        };
    }
}
