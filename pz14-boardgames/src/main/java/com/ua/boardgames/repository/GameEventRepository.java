package com.ua.boardgames.repository;

import com.ua.boardgames.domain.GameEvent;

import java.util.List;
import java.util.Optional;

/** Контракт сховища ігрових заходів. */
public interface GameEventRepository {

    List<GameEvent> findAll();

    List<GameEvent> findByCity(String city);

    Optional<GameEvent> findById(Long id);

    GameEvent save(GameEvent event);

    /** @return {@code true}, якщо захід знайдено й видалено. */
    boolean deleteById(Long id);
}
