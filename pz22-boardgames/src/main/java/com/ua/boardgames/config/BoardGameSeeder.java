package com.ua.boardgames.config;

import com.ua.boardgames.domain.BoardGame;
import com.ua.boardgames.repository.BoardGameRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Початкове наповнення сховища під час запуску застосунку.
 * З ПЗ 22 стартові ігри в PostgreSQL створює Liquibase (002/003-seed-board-games.yaml),
 * тому сидер у коді працює лише для профілю {@code inmemory} (без бази даних).
 */
@Component
@Profile("inmemory")
public class BoardGameSeeder implements ApplicationRunner {

    private final BoardGameRepository repository;

    public BoardGameSeeder(BoardGameRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!repository.findAll().isEmpty()) {
            return;
        }
        repository.save(new BoardGame(null, "Колонізатори", "Kosmos",
                new BigDecimal("1650.00"), 3, 4, 90, 10, "Стратегія",
                "/images/catan.jpg",
                "Класична економічна стратегія: будуйте поселення, торгуйте ресурсами "
                        + "та прокладайте дороги острова."));
        repository.save(new BoardGame(null, "Каркасон", "Hans im Glück",
                new BigDecimal("990.00"), 2, 5, 40, 7, "Сімейна",
                "/images/carcassonne.jpg",
                "Викладайте тайли, збирайте середньовічний ландшафт і розставляйте "
                        + "своїх підданих на міста, дороги та монастирі."));
        repository.save(new BoardGame(null, "Коднеймс", "Czech Games Edition",
                new BigDecimal("650.00"), 2, 8, 15, 14, "Вечірня",
                "/images/codenames.jpg",
                "Командна гра в асоціації: капітан одним словом підказує, які "
                        + "агенти належать вашій команді."));
        repository.save(new BoardGame(null, "Пандемія", "Z-Man Games",
                new BigDecimal("1390.00"), 2, 4, 45, 8, "Кооперативна",
                "/images/pandemic.jpg",
                "Кооперативна гра: команда фахівців разом стримує спалахи чотирьох "
                        + "хвороб і шукає ліки."));
        repository.save(new BoardGame(null, "Тераформування Марса", "FryxGames",
                new BigDecimal("2250.00"), 1, 5, 120, 12, "Стратегія",
                "/images/terraforming-mars.jpg",
                "Корпорації змагаються, роблячи Марс придатним для життя: підвищують "
                        + "температуру, рівень кисню та створюють океани."));
    }
}
