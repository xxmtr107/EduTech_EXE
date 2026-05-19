package com.edutech.exam.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "edutech.exam.encryption")
public record ExamEncryptionProperties(String key) {
}
