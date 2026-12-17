package com.study.first.enumTest;

public class OrderStatusTest {
    public static void main(String[] args) {
        for (OrderStatus status : OrderStatus.values()) {
            System.out.println(status.getCode() + "：" + status.getDesc());
        }

        int codeFromFront = 3;
        OrderStatus status = OrderStatus.of(codeFromFront);
        System.out.println("前端传来 " + codeFromFront + "，对应状态：" + status.getDesc());
    }
}
