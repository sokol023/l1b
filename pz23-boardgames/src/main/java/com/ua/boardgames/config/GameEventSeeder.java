package com.ua.boardgames.config;

import com.ua.boardgames.domain.GameEvent;
import com.ua.boardgames.repository.GameEventRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Стартові ігрові заходи для профілю {@code inmemory}.
 * У PostgreSQL заходи (25 шт.) створює Liquibase: 005-seed-game-events.yaml.
 */
@Component
@Profile("inmemory")
public class GameEventSeeder implements ApplicationRunner {

    private final GameEventRepository repository;

    public GameEventSeeder(GameEventRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        repository.save(new GameEvent(null, "Кубок Колонізаторів", "Колонізатори", "Турнір",
                "Житомир", "Клуб «Кубик», вул. Київська, 12",
                LocalDateTime.of(2026, 12, 12, 11, 0), 16, new BigDecimal("150.00"),
                "Відбірковий турнір: 4 тури за швейцарською системою, фінал за столом на чотирьох."));
        repository.save(new GameEvent(null, "Вечір кооперативних ігор", "Пандемія", "Ігровий вечір",
                "Житомир", "Магазин BoardGames UA, вул. Михайлівська, 5",
                LocalDateTime.of(2026, 12, 18, 18, 30), 12, BigDecimal.ZERO,
                "Граємо командою проти гри. Правила пояснюємо на місці, новачкам раді."));
        repository.save(new GameEvent(null, "Коднеймс-баттл", "Коднеймс", "Турнір",
                "Київ", "Антикафе «Хід», вул. Велика Васильківська, 40",
                LocalDateTime.of(2026, 12, 20, 15, 0), 24, new BigDecimal("100.00"),
                "Командний турнір у парах: капітан і агент. Приз — колекційне видання гри."));
        repository.save(new GameEvent(null, "Демо «Тераформування Марса»", "Тераформування Марса", "Демо",
                "Київ", "Магазин BoardGames UA, просп. Перемоги, 22",
                LocalDateTime.of(2027, 1, 9, 12, 0), 8, BigDecimal.ZERO,
                "Показова партія з поясненням правил для тих, хто ще не грав."));
        repository.save(new GameEvent(null, "Сімейна субота", "Каркасон", "Ігровий вечір",
                "Львів", "Клуб «Тайл», вул. Городоцька, 7",
                LocalDateTime.of(2027, 1, 16, 11, 0), 20, new BigDecimal("50.00"),
                "Партії для батьків із дітьми від 7 років: Каркасон і короткі сімейні ігри."));
    }
}
