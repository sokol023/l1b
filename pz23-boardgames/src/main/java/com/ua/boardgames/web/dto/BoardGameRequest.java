package com.ua.boardgames.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * Вхідний DTO для створення та оновлення гри.
 * Поля {@code id} немає: його призначає сервер. Правила перевіряються через {@code @Valid}.
 */
public record BoardGameRequest(
        @NotBlank(message = "назва обов'язкова") String title,
        @NotBlank(message = "видавець обов'язковий") String publisher,
        @NotNull(message = "ціна обов'язкова")
        @Positive(message = "ціна має бути додатною") BigDecimal price,
        @Positive(message = "мінімум гравців має бути додатним") Integer minPlayers,
        @Positive(message = "максимум гравців має бути додатним") Integer maxPlayers,
        @Positive(message = "тривалість партії має бути додатною") Integer playTimeMinutes,
        @PositiveOrZero(message = "вік не може бути від'ємним") Integer minAge,
        @NotBlank(message = "категорія обов'язкова") String category,
        String boxImageUrl,
        String description
) {
}
