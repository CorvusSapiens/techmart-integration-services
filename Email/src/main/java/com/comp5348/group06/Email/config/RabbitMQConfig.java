package com.comp5348.group06.Email.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    public static final String EXCHANGE_NAME = "store.message.exchange";
    public static final String STORE_QUEUE = "store.message.queue";
    public static final String STORE_ROUTING_KEY = "message.status.store";

    @Bean
    public DirectExchange exchange() {
        return new DirectExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue storeQueue() {
        return new Queue(STORE_QUEUE);
    }

    @Bean
    public Binding storeBinding(Queue storeQueue, DirectExchange exchange) {
        return BindingBuilder.bind(storeQueue).to(exchange).with(STORE_ROUTING_KEY);
    }

}