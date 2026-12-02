package com.ua.boardgames.web;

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

/** Наскрізна перевірка CRUD заходів на стартових даних сидера. */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class GameEventApiTest {

    private static final String BODY = """
            {"title":"Ніч Азулу","gameTitle":"Азул","format":"Ігровий вечір",
             "city":"Житомир","venue":"Клуб «Кубик»","startsAt":"2027-02-05T19:00:00",
             "maxSeats":12,"entryFee":0,"description":"Вечір мозаїки."}
            """;

    @Autowired
    private MockMvc mvc;

    @Test
    void listIsSortedByStartDate() throws Exception {
        mvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].title").value("Кубок Колонізаторів"))
                .andExpect(jsonPath("$[0].startsAt").value("2026-12-12T11:00:00"));
    }

    @Test
    void listFiltersByCity() throws Exception {
        mvc.perform(get("/api/events").param("city", "київ"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].city").value("Київ"));
    }

    @Test
    void getOneAndMissing() throws Exception {
        mvc.perform(get("/api/events/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gameTitle").value("Колонізатори"))
                .andExpect(jsonPath("$.maxSeats").value(16));
        mvc.perform(get("/api/events/999")).andExpect(status().isNotFound());
    }

    @Test
    void createUpdateDelete() throws Exception {
        mvc.perform(post("/api/events").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(6));
        mvc.perform(put("/api/events/6").contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("Ніч Азулу", "Ніч Азулу 2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Ніч Азулу 2"));
        mvc.perform(put("/api/events/999").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/events/6")).andExpect(status().isNoContent());
        mvc.perform(delete("/api/events/6")).andExpect(status().isNotFound());
    }

    @Test
    void invalidBodyReturns400() throws Exception {
        mvc.perform(post("/api/events").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"gameTitle\":\"Азул\",\"city\":\"Київ\",\"maxSeats\":-1}"))
                .andExpect(status().isBadRequest());
    }
}
