package com.ua.boardgames.repository.jpa;

import com.ua.boardgames.domain.BoardGame;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data репозиторій: реалізацію (SQL) Spring генерує сам.
 * Похідний метод: Spring будує запит з назви — WHERE lower(category) = lower(?) ORDER BY id.
 */
public interface BoardGameJpaRepository extends JpaRepository<BoardGame, Long> {

    List<BoardGame> findByCategoryIgnoreCaseOrderByIdAsc(String category);
}
