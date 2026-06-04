// FIXED by Claude: 创建订单类型枚举，替代硬编码整数
package com.pet.module.order.enums;

import lombok.Getter;

@Getter
public enum OrderTypeEnum {

    RETAIL(1, "零售订单"),
    SERVICE(2, "服务订单"),
    FOSTER(3, "寄养订单");

    private final int code;
    private final String desc;

    OrderTypeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static OrderTypeEnum fromCode(int code) {
        for (OrderTypeEnum t : values()) {
            if (t.code == code) return t;
        }
        throw new IllegalArgumentException("未知订单类型: " + code);
    }
}
