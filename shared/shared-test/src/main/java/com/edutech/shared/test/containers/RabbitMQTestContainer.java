package com.edutech.shared.test.containers;

import org.testcontainers.containers.RabbitMQContainer;

public final class RabbitMQTestContainer {

    public static final RabbitMQContainer INSTANCE = new RabbitMQContainer("rabbitmq:3.13-management")
            .withReuse(true);

    static {
        INSTANCE.start();
    }

    private RabbitMQTestContainer() {
    }
}
