package ru.mariiic.impl.broker.utils;

public class RabbitNamingsUtils {
    public static final String ORDER_EXCHANGE = "order.exchange";
    public static final String ORDER_QUEUE = "order.created";
    public static final String ORDER_ROUTING_KEY = "order.created.success";
}
