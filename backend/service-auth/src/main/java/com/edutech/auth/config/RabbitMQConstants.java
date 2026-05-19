package com.edutech.auth.config;

public final class RabbitMQConstants {

    public static final String AUTH_EXCHANGE = "edutech.auth";
    public static final String AUTH_EVENT_QUEUE = "edutech.auth.events";
    public static final String AUTH_EVENT_ROUTING_KEY = "auth.event";

    private RabbitMQConstants() {
    }
}
