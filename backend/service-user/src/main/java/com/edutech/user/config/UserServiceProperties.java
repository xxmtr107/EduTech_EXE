package com.edutech.user.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "edutech.user")
public record UserServiceProperties(
        String authServiceUrl
) {
}
