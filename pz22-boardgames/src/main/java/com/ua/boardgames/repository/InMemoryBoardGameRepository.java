package com.ua.boardgames.repository;

import com.ua.boardgames.domain.BoardGame;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Реалізація сховища в пам'яті (Модуль 1).
 * З ПЗ 21 основне сховище — PostgreSQL ({@code JpaBoardGameRepositoryAdapter}),
 * а ця реалізація вмикається лише профілем {@code inmemory}:
 * {@code ./mvnw spring-boot:run -Dspring-boot.run.profiles=inmemory}.
 */
@Repository
@Profile("inmemory")
public class InMemoryBoardGameRepository implements BoardGameRepository {

    private final Map<Long, BoardGame> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<BoardGame> findAll() {
        return storage.values().stream()
                .sorted(Comparator.comparing(BoardGame::getId))
                .toList();
    }

    @Override
    public List<BoardGame> findByCategory(String category) {
        return storage.values().stream()
                .filter(g -> category.equalsIgnoreCase(g.getCategory()))
                .sorted(Comparator.comparing(BoardGame::getId))
                .toList();
    }

    /** Сторінка в пам'яті: сортуємо за полями з {@link Sort}, потім вирізаємо offset/size. */
    @Override
    public Page<BoardGame> findAll(Pageable pageable) {
        List<BoardGame> sorted = storage.values().stream()
                .sorted(comparatorFor(pageable.getSort()))
                .toList();
        int from = (int) Math.min(pageable.getOffset(), sorted.size());
        int to = Math.min(from + pageable.getPageSize(), sorted.size());
        return new PageImpl<>(sorted.subList(from, to), pageable, sorted.size());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Comparator<BoardGame> comparatorFor(Sort sort) {
        Comparator<BoardGame> result = null;
        for (Sort.Order order : sort) {
            Comparator<BoardGame> next = Comparator.comparing(
                    g -> (Comparable) new BeanWrapperImpl(g).getPropertyValue(order.getProperty()),
                    Comparator.nullsLast(Comparator.naturalOrder()));
            if (order.isDescending()) {
                next = next.reversed();
            }
            result = (result == null) ? next : result.thenComparing(next);
        }
        Comparator<BoardGame> byId = Comparator.comparing(BoardGame::getId);
        return (result == null) ? byId : result.thenComparing(byId);
    }

    @Override
    public Optional<BoardGame> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public BoardGame save(BoardGame game) {
        if (game.getId() == null) {
            game.setId(sequence.incrementAndGet());
        }
        storage.put(game.getId(), game);
        return game;
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
