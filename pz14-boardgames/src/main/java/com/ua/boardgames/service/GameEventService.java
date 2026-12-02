package com.ua.boardgames.service;

import com.ua.boardgames.web.dto.GameEventCardDto;
import com.ua.boardgames.web.dto.GameEventDetailDto;
import com.ua.boardgames.web.dto.GameEventRequest;

import java.util.List;

/** Бізнес-операції з ігровими заходами. */
public interface GameEventService {

    /** @param city місто для фільтра; {@code null} або порожнє — усі заходи. */
    List<GameEventCardDto> findAll(String city);

    GameEventDetailDto findById(Long id);

    GameEventDetailDto create(GameEventRequest request);

    GameEventDetailDto update(Long id, GameEventRequest request);

    void delete(Long id);
}
