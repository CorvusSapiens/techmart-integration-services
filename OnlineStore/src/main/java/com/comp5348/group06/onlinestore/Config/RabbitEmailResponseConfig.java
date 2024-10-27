package com.comp5348.group06.onlinestore.Config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitEmailResponseConfig {
    public static final String EMAIL_QUEUE = "emailResponse.queue";
    public static final String EMAIL_EXCHANGE = "emailResponse.exchange";
    public static final String EMAIL_ROUTING_KEY = "emailResponse.status.update";

    @Bean
    public Queue orderQueue() {
        return new Queue(EMAIL_QUEUE);
    }

    @Bean
    public TopicExchange orderExchange() {
        return new TopicExchange(EMAIL_EXCHANGE);
    }

    @Bean
    public Binding deliveryBinding(Queue emailQueue, TopicExchange deliveryExchange) {
        return BindingBuilder.bind(emailQueue).to(deliveryExchange).with(EMAIL_ROUTING_KEY);
    }
}
