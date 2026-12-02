package com.ua.boardgames.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Вхідний DTO для створення та оновлення заходу.
 * Поля {@code id} немає: його призначає сервер.
 */
public record GameEventRequest(
        @NotBlank(message = "назва обов'язкова") String title,
        @NotBlank(message = "гра обов'язкова") String gameTitle,
        String format,
        @NotBlank(message = "місто обов'язкове") String city,
        String venue,
        @NotNull(message = "дата й час початку обов'язкові") LocalDateTime startsAt,
        @Positive(message = "кількість місць має бути додатною") Integer maxSeats,
        @PositiveOrZero(message = "внесок не може бути від'ємним") BigDecimal entryFee,
        String description
) {
}
