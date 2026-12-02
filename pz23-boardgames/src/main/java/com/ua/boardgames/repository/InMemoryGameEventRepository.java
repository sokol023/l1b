package com.ua.boardgames.repository;

import com.ua.boardgames.domain.GameEvent;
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
 * Сховище заходів у пам'яті (ПЗ 13–22). З ПЗ 23 основне сховище — PostgreSQL
 * ({@code JpaGameEventRepositoryAdapter}); ця реалізація — лише для профілю {@code inmemory}.
 */
@Repository
@Profile("inmemory")
public class InMemoryGameEventRepository implements GameEventRepository {

    private static final Comparator<GameEvent> BY_START =
            Comparator.comparing(GameEvent::getStartsAt).thenComparing(GameEvent::getId);

    private final Map<Long, GameEvent> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<GameEvent> findAll() {
        return storage.values().stream().sorted(BY_START).toList();
    }

    @Override
    public List<GameEvent> findByCity(String city) {
        return storage.values().stream()
                .filter(e -> city.equalsIgnoreCase(e.getCity()))
                .sorted(BY_START)
                .toList();
    }

    @Override
    public Page<GameEvent> findPage(String city, Pageable pageable) {
        List<GameEvent> filtered = (city == null ? findAll() : findByCity(city)).stream()
                .sorted(comparatorFor(pageable.getSort()))
                .toList();
        int from = (int) Math.min(pageable.getOffset(), filtered.size());
        int to = Math.min(from + pageable.getPageSize(), filtered.size());
        return new PageImpl<>(filtered.subList(from, to), pageable, filtered.size());
    }

    @Override
    public List<GameEvent> findFree() {
        return findAll().stream()
                .filter(e -> e.getEntryFee() != null && e.getEntryFee().signum() == 0)
                .toList();
    }

    @Override
    public long countInCity(String city) {
        return findByCity(city).size();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Comparator<GameEvent> comparatorFor(Sort sort) {
        Comparator<GameEvent> result = null;
        for (Sort.Order order : sort) {
            Comparator<GameEvent> next = Comparator.comparing(
                    e -> (Comparable) new BeanWrapperImpl(e).getPropertyValue(order.getProperty()),
                    Comparator.nullsLast(Comparator.naturalOrder()));
            if (order.isDescending()) {
                next = next.reversed();
            }
            result = (result == null) ? next : result.thenComparing(next);
        }
        return (result == null) ? BY_START : result.thenComparing(BY_START);
    }

    @Override
    public Optional<GameEvent> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public GameEvent save(GameEvent event) {
        if (event.getId() == null) {
            event.setId(sequence.incrementAndGet());
        }
        storage.put(event.getId(), event);
        return event;
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
