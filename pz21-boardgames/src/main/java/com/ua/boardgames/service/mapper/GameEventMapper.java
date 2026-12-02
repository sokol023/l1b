package com.ua.boardgames.service.mapper;

import com.ua.boardgames.domain.GameEvent;
import com.ua.boardgames.web.dto.GameEventCardDto;
import com.ua.boardgames.web.dto.GameEventDetailDto;
import com.ua.boardgames.web.dto.GameEventRequest;
import org.springframework.stereotype.Component;

/** Перетворення між доменною моделлю заходу та DTO. */
@Component
public class GameEventMapper {

    public GameEventCardDto toCard(GameEvent e) {
        return new GameEventCardDto(e.getId(), e.getTitle(), e.getCity(),
                e.getStartsAt(), e.getEntryFee());
    }

    public GameEventDetailDto toDetail(GameEvent e) {
        return new GameEventDetailDto(e.getId(), e.getTitle(), e.getGameTitle(), e.getFormat(),
                e.getCity(), e.getVenue(), e.getStartsAt(), e.getMaxSeats(),
                e.getEntryFee(), e.getDescription());
    }

    /** Вхідний DTO → домен. {@code id} тут не встановлюється. */
    public GameEvent toDomain(GameEventRequest r) {
        GameEvent e = new GameEvent();
        e.setTitle(r.title());
        e.setGameTitle(r.gameTitle());
        e.setFormat(r.format());
        e.setCity(r.city());
        e.setVenue(r.venue());
        e.setStartsAt(r.startsAt());
        e.setMaxSeats(r.maxSeats());
        e.setEntryFee(r.entryFee());
        e.setDescription(r.description());
        return e;
    }
}
