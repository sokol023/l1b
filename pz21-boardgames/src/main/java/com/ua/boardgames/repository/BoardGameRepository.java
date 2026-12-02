package com.ua.boardgames.repository;

import com.ua.boardgames.domain.BoardGame;

import java.util.List;
import java.util.Optional;

/** Контракт сховища настільних ігор. */
public interface BoardGameRepository {

    List<BoardGame> findAll();

    List<BoardGame> findByCategory(String category);

    Optional<BoardGame> findById(Long id);

    BoardGame save(BoardGame game);

    /** @return {@code true}, якщо гру знайдено й видалено. */
    boolean deleteById(Long id);
}
