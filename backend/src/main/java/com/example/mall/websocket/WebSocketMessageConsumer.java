package com.example.mall.websocket;

import com.alibaba.fastjson2.JSON;
import com.example.mall.config.RabbitMQConfig;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

@Slf4j
// @Component
public class WebSocketMessageConsumer {

    @RabbitListener(queues = RabbitMQConfig.ORDER_CREATE_QUEUE)
    public void handleOrderCreate(String message, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        try {
            log.info("收到订单创建消息: {}", message);
            Map<String, Object> data = JSON.parseObject(message);
            Long userId = Long.valueOf(data.get("userId").toString());
            String content = "您的订单已创建成功！订单号: " + data.get("orderNo");
            WebSocketServer.sendMessage(userId, content);
            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("处理订单创建消息失败", e);
            try {
                channel.basicNack(deliveryTag, false, true);
            } catch (IOException ioException) {
                log.error("消息重入队列失败", ioException);
            }
        }
    }

    @RabbitListener(queues = RabbitMQConfig.ORDER_PAY_QUEUE)
    public void handleOrderPay(String message, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        try {
            log.info("收到订单支付消息: {}", message);
            Map<String, Object> data = JSON.parseObject(message);
            Long userId = Long.valueOf(data.get("userId").toString());
            String content = "您的订单已支付成功！订单号: " + data.get("orderNo");
            WebSocketServer.sendMessage(userId, content);
            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("处理订单支付消息失败", e);
            try {
                channel.basicNack(deliveryTag, false, true);
            } catch (IOException ioException) {
                log.error("消息重入队列失败", ioException);
            }
        }
    }
}
