package com.sky.mq;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class OrderConsumer {

    @RabbitListener(queues = "order.queue")
    public void handleNewOrder(Long orderId) {
        log.info("【MQ】收到新订单通知，订单ID: {}", orderId);
    }
}