package com.ua.boardgames.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Повна інформація про захід — для сторінки заходу. */
public record GameEventDetailDto(Long id, String title, String gameTitle, String format,
                                 String city, String venue, LocalDateTime startsAt,
                                 Integer maxSeats, BigDecimal entryFee, String description) {
}
