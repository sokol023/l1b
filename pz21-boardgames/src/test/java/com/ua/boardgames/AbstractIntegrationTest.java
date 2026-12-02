package com.ua.boardgames;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Базовий клас для інтеграційних тестів (@SpringBootTest) зі справжнім PostgreSQL.
 *
 * Один спільний (singleton) контейнер на весь тестовий прогін: база стартує один раз,
 * а кешовані Spring-контексти різних тест-класів дивляться в ту саму БД і не
 * конфліктують портами. @DynamicPropertySource передає url/user/pass контейнера в datasource.
 *
 * {@code disabledWithoutDocker = true}: на машині без Docker ці тести позначаються як
 * пропущені (skipped), а не падають. Модульні тести й @WebMvcTest працюють без Docker.
 */
@Testcontainers(disabledWithoutDocker = true)
public abstract class AbstractIntegrationTest {

    protected static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        if (DockerClientFactory.instance().isDockerAvailable()) {
            POSTGRES.start();   // один раз на весь прогін; JVM зупинить контейнер наприкінці
        }
    }

    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }
}
