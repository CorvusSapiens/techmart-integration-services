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
    public static final String EMAIL_RESPONSE_QUEUE = "emailResponse.queue";
    public static final String EMAIL_RESPONSE_EXCHANGE = "emailResponse.exchange";
    public static final String EMAIL_RESPONSE_ROUTING_KEY = "emailResponse.status.update";

    @Bean
    public Queue emailResponseQueue() {
        return new Queue(EMAIL_RESPONSE_QUEUE);
    }

    @Bean
    public TopicExchange emailResponseExchange() {
        return new TopicExchange(EMAIL_RESPONSE_EXCHANGE);
    }

    @Bean
    public Binding emailResponseBinding(Queue emailQueue, TopicExchange emailExchange) {
        return BindingBuilder.bind(emailQueue).to(emailExchange).with(EMAIL_RESPONSE_ROUTING_KEY);
    }
}
