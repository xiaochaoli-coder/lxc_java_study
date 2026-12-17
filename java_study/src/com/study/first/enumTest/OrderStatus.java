package com.study.first.enumTest;

public enum OrderStatus {
    PAYMENT_PENDING(1, "待支付"),
    PROCESSING(2, "处理中"),
    SHIPPED(3, "已发货"),
    OUT_FOR_DELIVERY(4, "配送中"),
    DELIVERED(5, "已送达"),
    CANCELLED(6, "已取消");

    private final int code;
    private final String desc;

    OrderStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static OrderStatus of(int code) {
        for (OrderStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知订单状态: " + code);
    }
}
