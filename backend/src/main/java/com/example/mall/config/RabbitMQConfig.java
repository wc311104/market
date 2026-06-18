package com.example.mall.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Slf4j
// @Configuration
// @ConditionalOnProperty(name = "spring.rabbitmq.host", matchIfMissing = false)
public class RabbitMQConfig {

    public static final String ORDER_EXCHANGE = "order.exchange";
    public static final String ORDER_CREATE_QUEUE = "order.create.queue";
    public static final String ORDER_CANCEL_QUEUE = "order.cancel.queue";
    public static final String ORDER_PAY_QUEUE = "order.pay.queue";
    public static final String ORDER_DELAY_QUEUE = "order.delay.queue";
    public static final String ORDER_DEAD_LETTER_QUEUE = "order.dead.letter.queue";
    public static final String ORDER_CREATE_ROUTING_KEY = "order.create";
    public static final String ORDER_CANCEL_ROUTING_KEY = "order.cancel";
    public static final String ORDER_PAY_ROUTING_KEY = "order.pay";
    public static final String ORDER_DELAY_ROUTING_KEY = "order.delay";
    public static final String ORDER_DEAD_LETTER_ROUTING_KEY = "order.dead.letter";

    public static final String GOODS_EXCHANGE = "goods.exchange";
    public static final String GOODS_STOCK_QUEUE = "goods.stock.queue";
    public static final String GOODS_STOCK_ROUTING_KEY = "goods.stock";

    public static final Integer ORDER_TIMEOUT = 30 * 60 * 1000;

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter messageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter);
        rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
            if (ack) {
                log.debug("消息发送到Exchange成功: {}", correlationData);
            } else {
                log.error("消息发送到Exchange失败: {}, 原因: {}", correlationData, cause);
            }
        });
        rabbitTemplate.setReturnsCallback(returned -> {
            log.error("消息路由到Queue失败: exchange={}, routingKey={}, replyCode={}, replyText={}",
                    returned.getExchange(), returned.getRoutingKey(),
                    returned.getReplyCode(), returned.getReplyText());
        });
        return rabbitTemplate;
    }

    @Bean
    public DirectExchange orderExchange() {
        return new DirectExchange(ORDER_EXCHANGE, true, false);
    }

    @Bean
    public Queue orderCreateQueue() {
        return new Queue(ORDER_CREATE_QUEUE, true);
    }

    @Bean
    public Queue orderCancelQueue() {
        return new Queue(ORDER_CANCEL_QUEUE, true);
    }

    @Bean
    public Queue orderPayQueue() {
        return new Queue(ORDER_PAY_QUEUE, true);
    }

    @Bean
    public Binding orderCreateBinding(Queue orderCreateQueue, DirectExchange orderExchange) {
        return BindingBuilder.bind(orderCreateQueue).to(orderExchange).with(ORDER_CREATE_ROUTING_KEY);
    }

    @Bean
    public Binding orderCancelBinding(Queue orderCancelQueue, DirectExchange orderExchange) {
        return BindingBuilder.bind(orderCancelQueue).to(orderExchange).with(ORDER_CANCEL_ROUTING_KEY);
    }

    @Bean
    public Binding orderPayBinding(Queue orderPayQueue, DirectExchange orderExchange) {
        return BindingBuilder.bind(orderPayQueue).to(orderExchange).with(ORDER_PAY_ROUTING_KEY);
    }

    @Bean
    public DirectExchange goodsExchange() {
        return new DirectExchange(GOODS_EXCHANGE, true, false);
    }

    @Bean
    public Queue goodsStockQueue() {
        return new Queue(GOODS_STOCK_QUEUE, true);
    }

    @Bean
    public Binding goodsStockBinding(Queue goodsStockQueue, DirectExchange goodsExchange) {
        return BindingBuilder.bind(goodsStockQueue).to(goodsExchange).with(GOODS_STOCK_ROUTING_KEY);
    }

    @Bean
    public Queue orderDelayQueue() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-dead-letter-exchange", ORDER_EXCHANGE);
        args.put("x-dead-letter-routing-key", ORDER_DEAD_LETTER_ROUTING_KEY);
        args.put("x-message-ttl", ORDER_TIMEOUT);
        return new Queue(ORDER_DELAY_QUEUE, true, false, false, args);
    }

    @Bean
    public Queue orderDeadLetterQueue() {
        return new Queue(ORDER_DEAD_LETTER_QUEUE, true);
    }

    @Bean
    public Binding orderDelayBinding(Queue orderDelayQueue, DirectExchange orderExchange) {
        return BindingBuilder.bind(orderDelayQueue).to(orderExchange).with(ORDER_DELAY_ROUTING_KEY);
    }

    @Bean
    public Binding orderDeadLetterBinding(Queue orderDeadLetterQueue, DirectExchange orderExchange) {
        return BindingBuilder.bind(orderDeadLetterQueue).to(orderExchange).with(ORDER_DEAD_LETTER_ROUTING_KEY);
    }
}
