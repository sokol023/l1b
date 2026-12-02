package com.ua.boardgames.repository;

import com.ua.boardgames.domain.GameEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/** Контракт сховища ігрових заходів. */
public interface GameEventRepository {

    List<GameEvent> findAll();

    List<GameEvent> findByCity(String city);

    /** ПЗ 23: сторінка заходів; {@code city == null} — без фільтра. */
    Page<GameEvent> findPage(String city, Pageable pageable);

    /** ПЗ 23: безкоштовні заходи (у PostgreSQL — SQL-view free_game_events). */
    List<GameEvent> findFree();

    /** ПЗ 23: кількість заходів у місті (у PostgreSQL — функція count_events_in_city). */
    long countInCity(String city);

    Optional<GameEvent> findById(Long id);

    GameEvent save(GameEvent event);

    /** @return {@code true}, якщо захід знайдено й видалено. */
    boolean deleteById(Long id);
}
