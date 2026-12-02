package com.ua.boardgames.repository.jpa;

import com.ua.boardgames.domain.GameEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** Spring Data репозиторій заходів. */
public interface GameEventJpaRepository extends JpaRepository<GameEvent, Long> {

    /** Похідний метод: ORDER BY starts_at, id. */
    List<GameEvent> findAllByOrderByStartsAtAscIdAsc();

    /** Похідний метод: WHERE lower(city) = lower(?) ORDER BY starts_at, id. */
    List<GameEvent> findByCityIgnoreCaseOrderByStartsAtAscIdAsc(String city);

    /**
     * Фільтр + пагінація (похідний метод): сортування й LIMIT/OFFSET бере з {@link Pageable},
     * а для {@code Page} Spring Data сам будує count-запит з тією ж умовою.
     */
    Page<GameEvent> findByCityIgnoreCase(String city, Pageable pageable);

    /** SQL-view {@code free_game_events}: читаємо як таблицю нативним запитом. */
    @Query(value = "SELECT * FROM free_game_events ORDER BY starts_at, id", nativeQuery = true)
    List<GameEvent> findFreeFromView();

    /** Збережена функція {@code count_events_in_city}: викликаємо нативним SELECT. */
    @Query(value = "SELECT count_events_in_city(:city)", nativeQuery = true)
    long countInCityFunction(@Param("city") String city);
}
