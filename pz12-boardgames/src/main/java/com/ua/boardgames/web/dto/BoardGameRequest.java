package com.ua.boardgames.web.dto;

import java.math.BigDecimal;

/**
 * Вхідний DTO для створення та оновлення гри.
 * Поля {@code id} немає: його призначає сервер.
 */
public record BoardGameRequest(
        String title,
        String publisher,
        BigDecimal price,
        Integer minPlayers,
        Integer maxPlayers,
        Integer playTimeMinutes,
        Integer minAge,
        String category,
        String boxImageUrl,
        String description
) {
}
