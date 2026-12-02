package com.ua.boardgames.web;

import com.ua.boardgames.AbstractIntegrationTest;
import com.ua.boardgames.domain.BoardGame;
import com.ua.boardgames.repository.jpa.BoardGameJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.stream.IntStream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Пагінація й сортування на справжньому PostgreSQL. Тест автономний: очищає таблицю
 * і створює рівно 25 своїх ігор (ціни 110, 120 … 350).
 */
@SpringBootTest
@AutoConfigureMockMvc
class BoardGamePaginationIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private BoardGameJpaRepository jpa;

    @Autowired
    private MockMvc mvc;

    @BeforeEach
    void seed25Games() {
        jpa.deleteAll();
        IntStream.rangeClosed(1, 25).forEach(i -> jpa.save(new BoardGame(null, "Гра " + i,
                "Видавець", new BigDecimal(100 + i * 10), 2, 4, 30, 8,
                i % 2 == 0 ? "Сімейна" : "Стратегія", "/images/x.jpg", "Опис")));
    }

    @Test
    void firstPageHasTenItemsAndMetadata() throws Exception {
        mvc.perform(get("/api/games/page").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.content[0].title").value("Гра 1"));
    }

    @Test
    void lastPageHasRemainingItems() throws Exception {
        mvc.perform(get("/api/games/page").param("page", "2").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(5))
                .andExpect(jsonPath("$.content[4].title").value("Гра 25"));
    }

    @Test
    void sortByPriceDescending() throws Exception {
        mvc.perform(get("/api/games/page").param("size", "3").param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].price").value(350.00))
                .andExpect(jsonPath("$.content[1].price").value(340.00))
                .andExpect(jsonPath("$.content[2].price").value(330.00));
    }

    @Test
    void sortByTwoFields() throws Exception {
        // спершу категорія за абеткою (Сімейна < Стратегія), усередині — найдорожчі
        mvc.perform(get("/api/games/page").param("size", "2")
                        .param("sort", "category,asc").param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Гра 24"))
                .andExpect(jsonPath("$.content[1].title").value("Гра 22"));
    }

    @Test
    void unknownSortPropertyReturns400() throws Exception {
        mvc.perform(get("/api/games/page").param("sort", "colour"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Невідоме поле сортування: colour"));
    }
}
