package com.comp5348.group06.Email.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    public static final String EMAIL_QUEUE_REQUEST = "email.queue";
    public static final String EMAIL_QUEUE_RESPONSE = "emailResponse.queue";
    public static final String EMAIL_EXCHANGE_REQUEST = "email.exchange";
    public static final String EMAIL_EXCHANGE_RESPONSE = "emailResponse.exchange";
    public static final String EMAIL_ROUTING_KEY_REQUST = "email.status.update";
    public static final String EMAIL_ROUTING_KEY_RESPONSE = "emailResponse.status.update";

    @Bean
    public Queue emailRequestQueue() {
        return new Queue(EMAIL_QUEUE_REQUEST, true);  // 持久化队列
    }

    @Bean
    public Queue emailResponseQueue() {
        return new Queue(EMAIL_QUEUE_RESPONSE, true);  // 持久化队列
    }

    @Bean
    public TopicExchange emailRequestExchange() {
        return new TopicExchange(EMAIL_EXCHANGE_REQUEST);
    }

    @Bean
    public TopicExchange emailResponseExchange() {
        return new TopicExchange(EMAIL_EXCHANGE_RESPONSE);
    }

    @Bean
    public Binding requestBinding(Queue emailRequestQueue, TopicExchange emailRequestExchange) {
        return BindingBuilder.bind(emailRequestQueue).to(emailRequestExchange).with(EMAIL_ROUTING_KEY_REQUST);
    }

    @Bean
    public Binding responseBinding(Queue emailResponseQueue, TopicExchange emailResponseExchange) {
        return BindingBuilder.bind(emailResponseQueue).to(emailResponseExchange).with(EMAIL_ROUTING_KEY_RESPONSE);
    }

}