package com.ua.boardgames.repository;

import com.ua.boardgames.domain.GameEvent;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** Сховище заходів у пам'яті. Перелік упорядковано за датою початку. */
@Repository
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
