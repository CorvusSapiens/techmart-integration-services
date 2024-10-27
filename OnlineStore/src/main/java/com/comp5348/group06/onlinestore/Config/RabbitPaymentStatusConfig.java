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
public class RabbitPaymentStatusConfig {
    public static final String PAYMENT_STATUS_QUEUE = "paymentStatus.queue";
    public static final String PAYMENT_STATUS_EXCHANGE = "paymentStatus.exchange";
    public static final String PAYMENT_STATUS_ROUTING_KEY = "paymentStatus.status.update";

    @Bean
    public Queue paymentStatusQueue() {
        return new Queue(PAYMENT_STATUS_QUEUE);
    }

    @Bean
    public TopicExchange paymentStatusExchange() {
        return new TopicExchange(PAYMENT_STATUS_EXCHANGE);
    }

    @Bean
    public Binding paymentStatusBinding(Queue paymentQueue, TopicExchange paymentExchange) {
        return BindingBuilder.bind(paymentQueue).to(paymentExchange).with(PAYMENT_STATUS_ROUTING_KEY);
    }
}
