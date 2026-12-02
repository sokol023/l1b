package com.ua.boardgames.repository;

import com.ua.boardgames.domain.BoardGame;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/** Контракт сховища настільних ігор. */
public interface BoardGameRepository {

    List<BoardGame> findAll();

    /** ПЗ 22: одна сторінка ігор; номер, розмір і сортування задає {@link Pageable}. */
    Page<BoardGame> findAll(Pageable pageable);

    List<BoardGame> findByCategory(String category);

    Optional<BoardGame> findById(Long id);

    BoardGame save(BoardGame game);

    /** @return {@code true}, якщо гру знайдено й видалено. */
    boolean deleteById(Long id);
}
