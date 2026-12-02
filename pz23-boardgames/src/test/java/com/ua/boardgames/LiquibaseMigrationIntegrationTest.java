package com.ua.boardgames;

import com.ua.boardgames.domain.BoardGame;
import com.ua.boardgames.domain.GameEvent;
import com.ua.boardgames.repository.BoardGameRepository;
import com.ua.boardgames.repository.GameEventRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Перевірка міграцій на справжньому PostgreSQL. Старт контексту вже означає, що Liquibase
 * застосував зміни, а Hibernate ({@code ddl-auto: validate}) погодився зі схемою обох таблиць.
 */
@SpringBootTest
class LiquibaseMigrationIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private BoardGameRepository games;

    @Autowired
    private GameEventRepository events;

    @Test
    void allChangeSetsAppliedOnceInOrder() {
        List<String> ids = jdbc.queryForList(
                "SELECT id FROM databasechangelog ORDER BY orderexecuted", String.class);

        assertThat(ids).containsExactly(
                "001-create-board-games", "002-seed-board-games", "003-seed-more-board-games",
                "004-create-game-events", "005-seed-game-events",
                "006-view-free-game-events", "006-function-count-events-in-city");
    }

    @Test
    void viewAndFunctionExistInDatabase() {
        Integer views = jdbc.queryForObject(
                "SELECT count(*) FROM information_schema.views WHERE table_name = 'free_game_events'",
                Integer.class);
        Integer functions = jdbc.queryForObject(
                "SELECT count(*) FROM pg_proc WHERE proname = 'count_events_in_city'", Integer.class);

        assertThat(views).isEqualTo(1);
        assertThat(functions).isEqualTo(1);
    }

    @Test
    void identityCountersWereMovedPastSeededIds() {
        BoardGame game = games.save(new BoardGame(null, "Нова гра", "Видавець",
                new BigDecimal("500.00"), 2, 4, 30, 8, "Сімейна", "/images/x.jpg", "Опис"));
        GameEvent event = events.save(new GameEvent(null, "Новий захід", "Азул", "Демо", "Київ",
                "Клуб", LocalDateTime.of(2027, 4, 1, 18, 0), 8, BigDecimal.ZERO, "Опис"));

        assertThat(game.getId()).isGreaterThanOrEqualTo(24L);    // seed ігор: id 1..23
        assertThat(event.getId()).isGreaterThanOrEqualTo(26L);   // seed заходів: id 1..25
    }
}
