package com.ua.boardgames.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Доменна модель — настільна гра. З ПЗ 21 — JPA-сутність, що зберігається в таблиці
 * {@code board_games}. Поля, гетери й сетери не змінились, тому сервіс і контролер
 * працюють із нею так само, як у Модулі 1.
 * Імена колонок Spring генерує в snake_case: {@code minPlayers} → {@code min_players}.
 */
@Entity
@Table(name = "board_games")
public class BoardGame {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String publisher;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    private Integer minPlayers;
    private Integer maxPlayers;
    private Integer playTimeMinutes;
    private Integer minAge;
    private String category;
    private String boxImageUrl;     // зображення коробки (для картки)

    @Column(length = 1000)
    private String description;     // опис (для сторінки гри)

    /** Порожній конструктор потрібен JPA (Hibernate створює об'єкти через нього). */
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
