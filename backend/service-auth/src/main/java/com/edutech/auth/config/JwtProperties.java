package com.edutech.auth.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "edutech.auth.jwt")
public class JwtProperties {
    private long accessTokenTtlSeconds = 900;
    private int refreshTokenTtlDays = 7;
}
