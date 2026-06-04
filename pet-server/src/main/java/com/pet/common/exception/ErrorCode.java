package com.pet.common.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {

    // 通用
    SUCCESS(200, "success"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或Token已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    // 用户模块 1xxx
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_PASSWORD_ERROR(1002, "密码错误"),
    USER_ALREADY_EXISTS(1003, "用户已存在"),
    USER_DISABLED(1004, "账号已被禁用"),

    // 商品模块 2xxx
    PRODUCT_NOT_FOUND(2001, "商品不存在"),
    PRODUCT_OFF_SHELF(2002, "商品已下架"),
    SKU_NOT_FOUND(2003, "SKU不存在"),
    STOCK_NOT_ENOUGH(2004, "库存不足"),

    // 订单模块 3xxx
    ORDER_NOT_FOUND(3001, "订单不存在"),
    ORDER_STATUS_ERROR(3002, "订单状态异常"),
    ORDER_ALREADY_PAID(3003, "订单已支付"),
    ORDER_EXPIRED(3004, "订单已过期"),

    // 预约模块 4xxx
    BOOKING_SLOT_FULL(4001, "该时段已约满"),
    BOOKING_CONFLICT(4002, "该时段已被抢占，请刷新后重试"),

    // 寄养模块 5xxx
    FOSTER_NOT_FOUND(5001, "寄养记录不存在"),
    FOSTER_ALREADY_CHECKED_OUT(5002, "已退房"),

    // 支付模块 6xxx
    PAY_ORDER_NOT_FOUND(6001, "支付单不存在"),
    PAY_CALLBACK_INVALID(6002, "支付回调验签失败"),
    REFUND_FAILED(6003, "退款失败");

    private final int code;
    private final String msg;

    ErrorCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
