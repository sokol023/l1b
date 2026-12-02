package com.ua.boardgames.repository.jpa;

import com.ua.boardgames.domain.BoardGame;
import com.ua.boardgames.repository.BoardGameRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Адаптер: реалізує НАШ інтерфейс {@link BoardGameRepository} через Spring Data JPA.
 *
 * Принцип інверсії залежностей (DIP): сервіс залежить від інтерфейсу, тому заміна
 * in-memory сховища на PostgreSQL зводиться до нового класу-реалізації. Сервіс і
 * контролер не змінились.
 */
@Repository
@Primary
@Profile("!inmemory")
public class JpaBoardGameRepositoryAdapter implements BoardGameRepository {

    private final BoardGameJpaRepository jpa;

    public JpaBoardGameRepositoryAdapter(BoardGameJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<BoardGame> findAll() {
        return jpa.findAll(Sort.by("id"));
    }

    /**
     * Spring Data виконує два запити: SELECT … LIMIT/OFFSET ORDER BY для вмісту сторінки
     * і SELECT count(*) — тому {@code Page} знає загальну кількість записів і сторінок.
     */
    @Override
    public Page<BoardGame> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public List<BoardGame> findByCategory(String category) {
        return jpa.findByCategoryIgnoreCaseOrderByIdAsc(category);
    }

    @Override
    public Optional<BoardGame> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public BoardGame save(BoardGame game) {
        return jpa.save(game);
    }

    @Override
    public boolean deleteById(Long id) {
        if (!jpa.existsById(id)) {
            return false;
        }
        jpa.deleteById(id);
        return true;
    }
}
