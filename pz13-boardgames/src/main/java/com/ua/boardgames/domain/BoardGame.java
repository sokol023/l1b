package com.ua.boardgames.domain;

import java.math.BigDecimal;

/**
 * Доменна модель — настільна гра. Звичайний Java-клас без анотацій Spring.
 */
public class BoardGame {

    private Long id;
    private String title;
    private String publisher;
    private BigDecimal price;
    private Integer minPlayers;
    private Integer maxPlayers;
    private Integer playTimeMinutes;
    private Integer minAge;
    private String category;
    private String boxImageUrl;     // зображення коробки (для картки)
    private String description;     // опис (для сторінки гри)

    public BoardGame() {
    }

    public BoardGame(Long id, String title, String publisher, BigDecimal price,
                     Integer minPlayers, Integer maxPlayers, Integer playTimeMinutes,
                     Integer minAge, String category, String boxImageUrl, String description) {
        this.id = id;
        this.title = title;
        this.publisher = publisher;
        this.price = price;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.playTimeMinutes = playTimeMinutes;
        this.minAge = minAge;
        this.category = category;
        this.boxImageUrl = boxImageUrl;
        this.description = description;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getMinPlayers() { return minPlayers; }
    public void setMinPlayers(Integer minPlayers) { this.minPlayers = minPlayers; }

    public Integer getMaxPlayers() { return maxPlayers; }
    public void setMaxPlayers(Integer maxPlayers) { this.maxPlayers = maxPlayers; }

    public Integer getPlayTimeMinutes() { return playTimeMinutes; }
    public void setPlayTimeMinutes(Integer playTimeMinutes) { this.playTimeMinutes = playTimeMinutes; }

    public Integer getMinAge() { return minAge; }
    public void setMinAge(Integer minAge) { this.minAge = minAge; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getBoxImageUrl() { return boxImageUrl; }
    public void setBoxImageUrl(String boxImageUrl) { this.boxImageUrl = boxImageUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
