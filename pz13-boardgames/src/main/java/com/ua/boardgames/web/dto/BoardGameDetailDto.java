package com.ua.boardgames.web.dto;

import java.math.BigDecimal;

/** Повна інформація про гру — для сторінки гри. */
public record BoardGameDetailDto(Long id, String title, String publisher, BigDecimal price,
                                 Integer minPlayers, Integer maxPlayers, Integer playTimeMinutes,
                                 Integer minAge, String category, String boxImageUrl,
                                 String description) {
}
