package com.ua.boardgames.repository;

import com.ua.boardgames.domain.BoardGame;

import java.util.List;
import java.util.Optional;

/** Контракт сховища настільних ігор. */
public interface BoardGameRepository {

    List<BoardGame> findAll();

    Optional<BoardGame> findById(Long id);

    BoardGame save(BoardGame game);
}
