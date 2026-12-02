package com.ua.boardgames;

import com.ua.boardgames.domain.BoardGame;
import com.ua.boardgames.repository.BoardGameRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Перевірка міграцій на справжньому PostgreSQL. Сам факт старту контексту означає,
 * що Liquibase застосував зміни, а Hibernate з {@code ddl-auto: validate} погодився зі схемою.
 */
@SpringBootTest
class LiquibaseMigrationIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private BoardGameRepository repository;

    @Test
    void allChangeSetsAppliedOnceInOrder() {
        List<String> ids = jdbc.queryForList(
                "SELECT id FROM databasechangelog ORDER BY orderexecuted", String.class);

        assertThat(ids).containsExactly(
                "001-create-board-games", "002-seed-board-games", "003-seed-more-board-games");
    }

    @Test
    void changeLogLockIsReleased() {
        Boolean locked = jdbc.queryForObject(
                "SELECT locked FROM databasechangeloglock WHERE id = 1", Boolean.class);

        assertThat(locked).isFalse();
    }

    @Test
    void identityCounterWasMovedPastSeededIds() {
        // у seed id 1..23 задано явно, а changeSet 003 зсунув лічильник на 24
        BoardGame saved = repository.save(new BoardGame(null, "Нова гра", "Видавець",
                new BigDecimal("500.00"), 2, 4, 30, 8, "Сімейна", "/images/x.jpg", "Опис"));

        assertThat(saved.getId()).isGreaterThanOrEqualTo(24L);
    }
}
