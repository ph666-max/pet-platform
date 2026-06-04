package com.pet.module.payment.enums;

import lombok.Getter;

@Getter
public enum PayStatusEnum {

    PENDING(10, "待支付"),
    SUCCESS(20, "已支付"),
    FAILED(30, "支付失败"),
    CANCELLED(99, "已取消");

    private final int code;
    private final String desc;

    PayStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
