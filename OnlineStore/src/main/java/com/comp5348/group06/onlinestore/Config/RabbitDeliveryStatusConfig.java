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
public class RabbitDeliveryStatusConfig {
    public static final String DELIVERY_STATUS_QUEUE = "deliveryStatus.queue";
    public static final String DELIVERY_STATUS_EXCHANGE = "deliveryStatus.exchange";
    public static final String DELIVERY_STATUS_ROUTING_KEY = "deliveryStatus.status.update";

    @Bean
    public Queue deliveryStatusQueue() {
        return new Queue(DELIVERY_STATUS_QUEUE);
    }

    @Bean
    public TopicExchange deliveryStatusExchange() {
        return new TopicExchange(DELIVERY_STATUS_EXCHANGE);
    }

    @Bean
    public Binding deliveryStatusBinding(Queue deliveryStatusQueue, TopicExchange deliveryStatusExchange) { // 改为 deliveryStatusBinding
        return BindingBuilder.bind(deliveryStatusQueue).to(deliveryStatusExchange).with(DELIVERY_STATUS_ROUTING_KEY);
    }

}
