package com.edutech.user.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public TopicExchange userExchange() {
        return new TopicExchange(RabbitMQConstants.USER_EXCHANGE);
    }

    @Bean
    public Queue userEventsQueue() {
        return QueueBuilder.durable("edutech.user.events").build();
    }

    @Bean
    public Binding userEventsBinding(Queue userEventsQueue, TopicExchange userExchange) {
        return BindingBuilder.bind(userEventsQueue).to(userExchange).with("user.#");
    }
}
