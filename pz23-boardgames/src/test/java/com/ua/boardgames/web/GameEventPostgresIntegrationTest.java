package com.ua.boardgames.web;

import com.ua.boardgames.AbstractIntegrationTest;
import com.ua.boardgames.domain.GameEvent;
import com.ua.boardgames.repository.GameEventRepository;
import com.ua.boardgames.repository.jpa.GameEventJpaRepository;
import com.ua.boardgames.repository.jpa.JpaGameEventRepositoryAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Заходи на справжньому PostgreSQL (Testcontainers). Тести автономні: перед кожним
 * таблицю очищено, і кожен тест сам створює потрібні йому записи.
 */
@SpringBootTest
@AutoConfigureMockMvc
class GameEventPostgresIntegrationTest extends AbstractIntegrationTest {

    private static final LocalDateTime BASE = LocalDateTime.of(2027, 1, 1, 18, 0);

    private static final String BODY = """
            {"title":"Ніч Азулу","gameTitle":"Азул","format":"Ігровий вечір",
             "city":"Житомир","venue":"Клуб «Кубик»","startsAt":"2027-02-05T19:00:00",
             "maxSeats":12,"entryFee":0,"description":"Вечір мозаїки."}
            """;

    @Autowired
    private GameEventRepository repository;

    @Autowired
    private GameEventJpaRepository jpa;

    @Autowired
    private MockMvc mvc;

    @BeforeEach
    void cleanDatabase() {
        jpa.deleteAll();
    }

    private GameEvent event(int day, String city, String fee) {
        return new GameEvent(null, "Захід " + day, "Колонізатори", "Турнір", city, "Клуб",
                BASE.plusDays(day), 10, new BigDecimal(fee), "Опис");
    }

    /** 25 заходів; кожен третій — у Києві (8 шт.), кожен п'ятий — безкоштовний (5 шт.). */
    private void create25() {
        IntStream.rangeClosed(1, 25).forEach(i -> jpa.save(event(i,
                i % 3 == 0 ? "Київ" : "Житомир",
                i % 5 == 0 ? "0" : String.valueOf(10 * i))));
    }

    @Test
    void serviceUsesJpaAdapter() {
        assertThat(repository).isInstanceOf(JpaGameEventRepositoryAdapter.class);
    }

    @Test
    void pageOfTenFrom25() throws Exception {
        create25();

        mvc.perform(get("/api/events/page").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.content[0].title").value("Захід 1"));   // за датою

        mvc.perform(get("/api/events/page").param("size", "10").param("page", "1"))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Захід 11"));
    }

    @Test
    void cityFilterWorksTogetherWithPagination() throws Exception {
        create25();

        mvc.perform(get("/api/events/page").param("city", "київ").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(8))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content.length()").value(5))
                .andExpect(jsonPath("$.content[0].city").value("Київ"));
    }

    @Test
    void sortByEntryFeeDescending() throws Exception {
        create25();

        mvc.perform(get("/api/events/page").param("size", "2").param("sort", "entryFee,desc"))
                .andExpect(jsonPath("$.content[0].entryFee").value(240.00))
                .andExpect(jsonPath("$.content[1].entryFee").value(230.00));
    }

    @Test
    void viewReturnsOnlyFreeEventsAndSeesUpdates() throws Exception {
        create25();

        mvc.perform(get("/api/events/free"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].title").value("Захід 5"));

        // VIEW — збережений запит, а не копія даних: зміна таблиці одразу видна у view
        GameEvent paid = jpa.findAll().stream().filter(e -> e.getTitle().equals("Захід 1")).findFirst().orElseThrow();
        paid.setEntryFee(BigDecimal.ZERO);
        jpa.save(paid);

        mvc.perform(get("/api/events/free"))
                .andExpect(jsonPath("$.length()").value(6))
                .andExpect(jsonPath("$[0].title").value("Захід 1"));
    }

    @Test
    void functionCountsEventsInCityIgnoringCase() throws Exception {
        create25();

        mvc.perform(get("/api/events/count").param("city", "КИЇВ"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("КИЇВ"))
                .andExpect(jsonPath("$.events").value(8));
        assertThat(repository.countInCity("Одеса")).isZero();
    }

    @Test
    void countWithoutCityReturns400() throws Exception {
        mvc.perform(get("/api/events/count"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Не вказано обов'язковий параметр: city"));
    }

    @Test
    void crudThroughApiIsStoredInDatabase() throws Exception {
        mvc.perform(post("/api/events").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated());
        Long id = jpa.findAll().get(0).getId();

        mvc.perform(put("/api/events/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("Ніч Азулу", "Ніч Азулу 2")))
                .andExpect(status().isOk());
        assertThat(jpa.findById(id).orElseThrow().getTitle()).isEqualTo("Ніч Азулу 2");

        mvc.perform(delete("/api/events/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/events/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
        assertThat(jpa.count()).isZero();
    }
}
