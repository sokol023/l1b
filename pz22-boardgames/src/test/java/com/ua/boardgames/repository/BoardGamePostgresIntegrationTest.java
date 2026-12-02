package com.ua.boardgames.repository;

import com.ua.boardgames.AbstractIntegrationTest;
import com.ua.boardgames.domain.BoardGame;
import com.ua.boardgames.repository.jpa.BoardGameJpaRepository;
import com.ua.boardgames.repository.jpa.JpaBoardGameRepositoryAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Інтеграційний тест проти справжнього PostgreSQL (Testcontainers).
 * Тести автономні: перед кожним таблиця очищається, і кожен тест створює свої дані.
 */
@SpringBootTest
@AutoConfigureMockMvc
class BoardGamePostgresIntegrationTest extends AbstractIntegrationTest {

    private static final String BODY = """
            {"title":"Азул","publisher":"Plan B Games","price":1290.00,
             "minPlayers":2,"maxPlayers":4,"playTimeMinutes":45,"minAge":8,
             "category":"Сімейна","boxImageUrl":"/images/azul.jpg","description":"Мозаїка"}
            """;

    @Autowired
    private BoardGameRepository repository;

    @Autowired
    private BoardGameJpaRepository jpa;

    @Autowired
    private MockMvc mvc;

    @BeforeEach
    void cleanDatabase() {
        jpa.deleteAll();
    }

    private BoardGame game(String title, String category, String price) {
        return new BoardGame(null, title, "Видавець", new BigDecimal(price),
                2, 4, 60, 10, category, "/images/x.jpg", "Опис");
    }

    @Test
    void serviceUsesJpaAdapter() {
        assertThat(repository).isInstanceOf(JpaBoardGameRepositoryAdapter.class);
    }

    @Test
    void saveAssignsIdAndStoresRowInPostgres() {
        BoardGame saved = repository.save(game("Каркасон", "Сімейна", "990.00"));

        assertThat(saved.getId()).isNotNull();
        BoardGame fromDb = jpa.findById(saved.getId()).orElseThrow();
        assertThat(fromDb.getTitle()).isEqualTo("Каркасон");
        assertThat(fromDb.getPrice()).isEqualByComparingTo("990.00");
    }

    @Test
    void findByCategoryIgnoresCaseAndKeepsOrder() {
        repository.save(game("Колонізатори", "Стратегія", "1650.00"));
        repository.save(game("Коднеймс", "Вечірня", "650.00"));
        repository.save(game("Тераформування Марса", "Стратегія", "2250.00"));

        assertThat(repository.findByCategory("стратегія"))
                .extracting(BoardGame::getTitle)
                .containsExactly("Колонізатори", "Тераформування Марса");
    }

    @Test
    void deleteByIdReportsWhetherRowExisted() {
        Long id = repository.save(game("Пандемія", "Кооперативна", "1390.00")).getId();

        assertThat(repository.deleteById(id)).isTrue();
        assertThat(repository.deleteById(id)).isFalse();
        assertThat(jpa.count()).isZero();
    }

    @Test
    void fullCrudThroughApiIsStoredInDatabase() throws Exception {
        String location = mvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Азул"))
                .andReturn().getResponse().getContentAsString();
        Long id = jpa.findAll().get(0).getId();
        assertThat(location).contains("\"id\":" + id);

        mvc.perform(put("/api/games/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("Азул", "Азул: Літній павільйон")))
                .andExpect(status().isOk());
        assertThat(jpa.findById(id).orElseThrow().getTitle()).isEqualTo("Азул: Літній павільйон");

        mvc.perform(get("/api/games").param("category", "сімейна"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mvc.perform(delete("/api/games/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/games/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
        assertThat(jpa.count()).isZero();
    }
}
