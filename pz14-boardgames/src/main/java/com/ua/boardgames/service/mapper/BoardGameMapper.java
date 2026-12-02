package com.ua.boardgames.service.mapper;

import com.ua.boardgames.domain.BoardGame;
import com.ua.boardgames.web.dto.BoardGameCardDto;
import com.ua.boardgames.web.dto.BoardGameDetailDto;
import com.ua.boardgames.web.dto.BoardGameRequest;
import org.springframework.stereotype.Component;

/** Перетворення між доменною моделлю та DTO. */
@Component
public class BoardGameMapper {

    public BoardGameCardDto toCard(BoardGame g) {
        return new BoardGameCardDto(g.getId(), g.getTitle(), g.getPublisher(),
                g.getPrice(), players(g), g.getBoxImageUrl());
    }

    public BoardGameDetailDto toDetail(BoardGame g) {
        return new BoardGameDetailDto(g.getId(), g.getTitle(), g.getPublisher(), g.getPrice(),
                g.getMinPlayers(), g.getMaxPlayers(), g.getPlayTimeMinutes(), g.getMinAge(),
                g.getCategory(), g.getBoxImageUrl(), g.getDescription());
    }

    /** Вхідний DTO → домен. {@code id} тут не встановлюється. */
    public BoardGame toDomain(BoardGameRequest r) {
        BoardGame g = new BoardGame();
        g.setTitle(r.title());
        g.setPublisher(r.publisher());
        g.setPrice(r.price());
        g.setMinPlayers(r.minPlayers());
        g.setMaxPlayers(r.maxPlayers());
        g.setPlayTimeMinutes(r.playTimeMinutes());
        g.setMinAge(r.minAge());
        g.setCategory(r.category());
        g.setBoxImageUrl(r.boxImageUrl());
        g.setDescription(r.description());
        return g;
    }

    /** Кількість гравців у вигляді «2–4» (або «2», якщо межі однакові). */
    private String players(BoardGame g) {
        if (g.getMinPlayers() == null || g.getMaxPlayers() == null) {
            return null;
        }
        return g.getMinPlayers().equals(g.getMaxPlayers())
                ? String.valueOf(g.getMinPlayers())
                : g.getMinPlayers() + "–" + g.getMaxPlayers();
    }
}
