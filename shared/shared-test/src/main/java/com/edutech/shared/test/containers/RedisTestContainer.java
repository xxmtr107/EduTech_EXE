package com.edutech.shared.test.containers;

import com.redis.testcontainers.RedisContainer;
import org.testcontainers.utility.DockerImageName;

public final class RedisTestContainer {

    private static final DockerImageName REDIS_IMAGE = DockerImageName.parse("redis:7-alpine");

    public static final RedisContainer INSTANCE = new RedisContainer(REDIS_IMAGE).withReuse(true);

    static {
        INSTANCE.start();
    }

    private RedisTestContainer() {
    }
}
