package com.pet.module.payment.enums;

import lombok.Getter;

@Getter
public enum PayTypeEnum {

    MOCK(1, "模拟支付"),
    WX_PAY(2, "微信支付"),
    ALI_PAY(3, "支付宝支付");

    private final int code;
    private final String desc;

    PayTypeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
