package com.comp5348.group06.onlinestore.Config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitRefundConfig {

    public static final String REFUND_QUEUE = "refund.queue";
    public static final String REFUND_EXCHANGE = "refund.exchange";
    public static final String REFUND_ROUTING_KEY = "refund.status.update";

    @Bean
    public Queue paymentQueue() {
        return new Queue(REFUND_QUEUE);
    }

    @Bean
    public TopicExchange paymentExchange() {
        return new TopicExchange(REFUND_EXCHANGE);
    }

    @Bean
    public Binding paymentBinding(Queue paymentQueue, TopicExchange paymentExchange) {
        return BindingBuilder.bind(paymentQueue).to(paymentExchange).with(REFUND_ROUTING_KEY);
    }
}
