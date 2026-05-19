package com.edutech.auth.config;

import com.edutech.auth.domain.policy.AccountLockPolicy;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(AuthLockProperties.class)
public class LockConfig {

    @Bean
    public AccountLockPolicy accountLockPolicy(AuthLockProperties properties) {
        return new AccountLockPolicy(properties.getMaxAttempts(), properties.getWindowSeconds());
    }
}
