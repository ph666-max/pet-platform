package com.pet.module.payment.enums;

import lombok.Getter;

@Getter
public enum RefundStatusEnum {

    PENDING(10, "待审核"),
    APPROVED(20, "已通过"),
    REJECTED(30, "已拒绝"),
    SUCCESS(40, "退款成功");

    private final int code;
    private final String desc;

    RefundStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
