package com.ua.boardgames.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Картка заходу для переліку — id + ключові поля. */
public record GameEventCardDto(Long id, String title, String city,
                               LocalDateTime startsAt, BigDecimal entryFee) {
}
