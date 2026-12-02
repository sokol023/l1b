package com.ua.boardgames.service;

import com.ua.boardgames.web.dto.CityEventsCountDto;
import com.ua.boardgames.web.dto.GameEventCardDto;
import com.ua.boardgames.web.dto.GameEventDetailDto;
import com.ua.boardgames.web.dto.GameEventRequest;
import com.ua.boardgames.web.dto.PageDto;
import org.springframework.data.domain.Pageable;

import java.util.List;

/** Бізнес-операції з ігровими заходами. */
public interface GameEventService {

    /** @param city місто для фільтра; {@code null} або порожнє — усі заходи. */
    List<GameEventCardDto> findAll(String city);

    /** ПЗ 23: сторінка карток; {@code city} необов'язковий. */
    PageDto<GameEventCardDto> findPage(String city, Pageable pageable);

    /** ПЗ 23: безкоштовні заходи (SQL-view). */
    List<GameEventCardDto> findFree();

    /** ПЗ 23: кількість заходів у місті (збережена функція). */
    CityEventsCountDto countInCity(String city);

    GameEventDetailDto findById(Long id);

    GameEventDetailDto create(GameEventRequest request);

    GameEventDetailDto update(Long id, GameEventRequest request);

    void delete(Long id);
}
