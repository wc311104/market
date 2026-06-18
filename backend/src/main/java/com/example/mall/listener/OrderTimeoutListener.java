package com.example.mall.listener;

import com.example.mall.config.RabbitMQConfig;
import com.example.mall.entity.Orders;
import com.example.mall.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
// @Component
public class OrderTimeoutListener {

    @Autowired
    private OrderService orderService;

    @RabbitListener(queues = RabbitMQConfig.ORDER_DEAD_LETTER_QUEUE)
    public void handleOrderTimeout(Long orderId) {
        log.info("收到订单超时取消消息，订单ID: {}", orderId);
        try {
            Orders order = orderService.getById(orderId);
            if (order != null && order.getOrderStatus() == 0) {
                orderService.timeoutCancel(orderId);
                log.info("订单超时自动取消成功，订单ID: {}", orderId);
            }
        } catch (Exception e) {
            log.error("订单超时自动取消失败，订单ID: {}, 错误: {}", orderId, e.getMessage());
        }
    }
}
