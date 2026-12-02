package com.ua.boardgames.service.mapper;

import com.ua.boardgames.domain.GameEvent;
import com.ua.boardgames.web.dto.GameEventCardDto;
import com.ua.boardgames.web.dto.GameEventRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/** Маппер — чиста функція, тому тестується напряму, без Spring і без mock. */
class GameEventMapperTest {

    private final GameEventMapper mapper = new GameEventMapper();
    private final LocalDateTime start = LocalDateTime.of(2027, 1, 9, 12, 0);

    @Test
    void toCard_keepsOnlyKeyFields() {
        GameEvent e = new GameEvent(4L, "Демо", "Тераформування Марса", "Демо", "Київ",
                "Магазин", start, 8, BigDecimal.ZERO, "Опис");

        GameEventCardDto card = mapper.toCard(e);

        assertThat(card).isEqualTo(new GameEventCardDto(4L, "Демо", "Київ", start, BigDecimal.ZERO));
    }

    @Test
    void toDomain_copiesFieldsAndLeavesIdEmpty() {
        GameEventRequest r = new GameEventRequest("Демо", "Тераформування Марса", "Демо", "Київ",
                "Магазин", start, 8, BigDecimal.ZERO, "Опис");

        GameEvent e = mapper.toDomain(r);

        assertThat(e.getId()).isNull();
        assertThat(e.getGameTitle()).isEqualTo("Тераформування Марса");
        assertThat(e.getStartsAt()).isEqualTo(start);
        assertThat(e.getMaxSeats()).isEqualTo(8);
    }
}
