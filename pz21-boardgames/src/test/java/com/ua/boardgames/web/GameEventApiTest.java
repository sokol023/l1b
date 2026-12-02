package com.ua.boardgames.web;

import com.ua.boardgames.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Наскрізний тест: увесь застосунок (контролер → сервіс → in-memory сховище → сидер),
 * без mock. З ПЗ 21 контекст підключається до PostgreSQL (ігри), тому тест успадковує
 * AbstractIntegrationTest (Testcontainers). Заходи поки що в пам'яті.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class GameEventApiTest extends AbstractIntegrationTest {

    private static final String BODY = """
            {"title":"Ніч Азулу","gameTitle":"Азул","format":"Ігровий вечір",
             "city":"Житомир","venue":"Клуб «Кубик»","startsAt":"2027-02-05T19:00:00",
             "maxSeats":12,"entryFee":0,"description":"Вечір мозаїки."}
            """;

    @Autowired
    private MockMvc mvc;

    @Test
    void listIsSortedByStartDateAndFiltersByCity() throws Exception {
        mvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].title").value("Кубок Колонізаторів"));
        mvc.perform(get("/api/events").param("city", "київ"))
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void fullCrudCycle() throws Exception {
        mvc.perform(post("/api/events").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(6));
        mvc.perform(put("/api/events/6").contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("Ніч Азулу", "Ніч Азулу 2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Ніч Азулу 2"));
        mvc.perform(delete("/api/events/6")).andExpect(status().isNoContent());
        mvc.perform(get("/api/events/6"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void boardGameNotFoundUsesSameErrorFormat() throws Exception {
        mvc.perform(get("/api/games/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Гру з id=999 не знайдено"));
    }
}
