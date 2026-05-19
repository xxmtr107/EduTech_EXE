package com.edutech.shared.test.containers;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

public final class PostgresTestContainer {

    private static final DockerImageName IMAGE = DockerImageName.parse("pgvector/pgvector:pg16")
            .asCompatibleSubstituteFor("postgres");

    public static final PostgreSQLContainer<?> INSTANCE = new PostgreSQLContainer<>(IMAGE)
            .withDatabaseName("edutech_test")
            .withUsername("edutech")
            .withPassword("edutech")
            .withInitScript("testcontainers/init-extensions.sql")
            .withReuse(true);

    static {
        INSTANCE.start();
    }

    private PostgresTestContainer() {
    }
}
