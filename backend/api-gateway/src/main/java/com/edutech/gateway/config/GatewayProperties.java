package com.edutech.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "edutech.gateway")
public class GatewayProperties {

    private List<String> publicPaths = new ArrayList<>();
    private List<String> campusIpRanges = new ArrayList<>();
    private int defaultRateLimitPerMinute = 200;
    private int aiRateLimitPerMinute = 20;

    public List<String> getPublicPaths() {
        return publicPaths;
    }

    public void setPublicPaths(List<String> publicPaths) {
        this.publicPaths = publicPaths;
    }

    public List<String> getCampusIpRanges() {
        return campusIpRanges;
    }

    public void setCampusIpRanges(List<String> campusIpRanges) {
        this.campusIpRanges = campusIpRanges;
    }

    public int getDefaultRateLimitPerMinute() {
        return defaultRateLimitPerMinute;
    }

    public void setDefaultRateLimitPerMinute(int defaultRateLimitPerMinute) {
        this.defaultRateLimitPerMinute = defaultRateLimitPerMinute;
    }

    public int getAiRateLimitPerMinute() {
        return aiRateLimitPerMinute;
    }

    public void setAiRateLimitPerMinute(int aiRateLimitPerMinute) {
        this.aiRateLimitPerMinute = aiRateLimitPerMinute;
    }

    public boolean isPublicPath(String path) {
        if (path == null) {
            return false;
        }
        return publicPaths.stream().anyMatch(pattern -> matches(pattern, path));
    }

    private static boolean matches(String pattern, String path) {
        if (pattern.endsWith("/**")) {
            String prefix = pattern.substring(0, pattern.length() - 3);
            return path.equals(prefix) || path.startsWith(prefix + "/");
        }
        return path.equals(pattern);
    }
}
