package com.sky.enumeration;

public enum OrderStatusEnum {
    PENDING_PAYMENT(1, "待付款"),
    TO_BE_CONFIRMED(2, "待接单"),
    CONFIRMED(3, "已接单"),
    DELIVERY_IN_PROGRESS(4, "派送中"),
    COMPLETED(5, "已完成"),
    CANCELLED(6, "已取消");

    private final Integer code;
    private final String desc;
    OrderStatusEnum(Integer code,String desc){
        this.code = code;
        this.desc = desc;
    }
    public Integer getCode() { return code; }
    public String getDesc() { return desc; }
}
