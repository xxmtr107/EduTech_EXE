package com.edutech.auth.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "edutech.auth.lock")
public class AuthLockProperties {

    private int maxAttempts = 5;
    private long windowSeconds = 900;
}
