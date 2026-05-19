package com.edutech.attendance.config;

import com.edutech.shared.messaging.RabbitMQExchanges;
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
    public TopicExchange attendanceExchange() {
        return new TopicExchange(RabbitMQExchanges.ATTENDANCE_EXCHANGE);
    }

    @Bean
    public Queue attendanceCheckedInQueue() {
        return QueueBuilder.durable("edutech.attendance.checked-in").build();
    }

    @Bean
    public Binding attendanceCheckedInBinding(Queue attendanceCheckedInQueue, TopicExchange attendanceExchange) {
        return BindingBuilder.bind(attendanceCheckedInQueue)
                .to(attendanceExchange)
                .with(RabbitMQExchanges.ATTENDANCE_CHECKED_IN);
    }
}
