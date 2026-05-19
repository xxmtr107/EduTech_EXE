package com.edutech.auth.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public TopicExchange authExchange() {
        return new TopicExchange(RabbitMQConstants.AUTH_EXCHANGE, true, false);
    }

    @Bean
    public Queue authEventQueue() {
        return new Queue(RabbitMQConstants.AUTH_EVENT_QUEUE, true);
    }

    @Bean
    public Binding authEventBinding(Queue authEventQueue, TopicExchange authExchange) {
        return BindingBuilder.bind(authEventQueue).to(authExchange).with(RabbitMQConstants.AUTH_EVENT_ROUTING_KEY);
    }
}
