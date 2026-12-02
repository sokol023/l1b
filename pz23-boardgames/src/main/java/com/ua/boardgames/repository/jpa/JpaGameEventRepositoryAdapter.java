package com.ua.boardgames.repository.jpa;

import com.ua.boardgames.domain.GameEvent;
import com.ua.boardgames.repository.GameEventRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ПЗ 23: заходи в PostgreSQL. Адаптер реалізує той самий інтерфейс
 * {@link GameEventRepository}, що й in-memory сховище з ПЗ 13, тому сервіс і контролер
 * CRUD не змінились (DIP).
 */
@Repository
@Primary
@Profile("!inmemory")
public class JpaGameEventRepositoryAdapter implements GameEventRepository {

    private final GameEventJpaRepository jpa;

    public JpaGameEventRepositoryAdapter(GameEventJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<GameEvent> findAll() {
        return jpa.findAllByOrderByStartsAtAscIdAsc();
    }

    @Override
    public List<GameEvent> findByCity(String city) {
        return jpa.findByCityIgnoreCaseOrderByStartsAtAscIdAsc(city);
    }

    @Override
    public Page<GameEvent> findPage(String city, Pageable pageable) {
        return (city == null) ? jpa.findAll(pageable) : jpa.findByCityIgnoreCase(city, pageable);
    }

    @Override
    public List<GameEvent> findFree() {
        return jpa.findFreeFromView();
    }

    @Override
    public long countInCity(String city) {
        return jpa.countInCityFunction(city);
    }

    @Override
    public Optional<GameEvent> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public GameEvent save(GameEvent event) {
        return jpa.save(event);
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
