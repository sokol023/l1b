package com.ua.boardgames.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Доменна модель — ігровий захід магазину (ігровий вечір, турнір, демо-показ).
 * Звичайний Java-клас без анотацій Spring.
 */
public class GameEvent {

    private Long id;
    private String title;
    private String gameTitle;          // у яку гру грають
    private String format;             // Турнір / Ігровий вечір / Демо
    private String city;               // поле для фільтра
    private String venue;              // місце проведення (адреса клубу)
    private LocalDateTime startsAt;
    private Integer maxSeats;
    private BigDecimal entryFee;       // внесок за участь (0 — безкоштовно)
    private String description;

    public GameEvent() {
    }

    public GameEvent(Long id, String title, String gameTitle, String format, String city,
                     String venue, LocalDateTime startsAt, Integer maxSeats,
                     BigDecimal entryFee, String description) {
        this.id = id;
        this.title = title;
        this.gameTitle = gameTitle;
        this.format = format;
        this.city = city;
        this.venue = venue;
        this.startsAt = startsAt;
        this.maxSeats = maxSeats;
        this.entryFee = entryFee;
        this.description = description;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getGameTitle() { return gameTitle; }
    public void setGameTitle(String gameTitle) { this.gameTitle = gameTitle; }

    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    public LocalDateTime getStartsAt() { return startsAt; }
    public void setStartsAt(LocalDateTime startsAt) { this.startsAt = startsAt; }

    public Integer getMaxSeats() { return maxSeats; }
    public void setMaxSeats(Integer maxSeats) { this.maxSeats = maxSeats; }

    public BigDecimal getEntryFee() { return entryFee; }
    public void setEntryFee(BigDecimal entryFee) { this.entryFee = entryFee; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
