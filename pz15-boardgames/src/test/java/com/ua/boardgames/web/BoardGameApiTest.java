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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Кожен тест отримує свіжий контекст із тими самими 5 іграми сидера. */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class BoardGameApiTest {

    private static final String BODY = """
            {"title":"Азул","publisher":"Plan B Games","price":1290.00,
             "minPlayers":2,"maxPlayers":4,"playTimeMinutes":45,"minAge":8,
             "category":"Сімейна","boxImageUrl":"/images/azul.jpg",
             "description":"Викладайте мозаїку з керамічних плиток."}
            """;

    @Autowired
    private MockMvc mvc;

    @Test
    void listReturnsAllSeededGames() throws Exception {
        mvc.perform(get("/api/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));
    }

    @Test
    void listFiltersByCategoryIgnoringCase() throws Exception {
        mvc.perform(get("/api/games").param("category", "стратегія"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Колонізатори"))
                .andExpect(jsonPath("$[1].title").value("Тераформування Марса"));
    }

    @Test
    void createReturns201WithNewId() throws Exception {
        mvc.perform(post("/api/games").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(6))
                .andExpect(jsonPath("$.title").value("Азул"));
        mvc.perform(get("/api/games/6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("Сімейна"));
    }

    @Test
    void updateReplacesGame() throws Exception {
        mvc.perform(put("/api/games/1").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Азул"));
    }

    @Test
    void updateUnknownIdReturns404() throws Exception {
        mvc.perform(put("/api/games/999").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReturns204ThenGameIsGone() throws Exception {
        mvc.perform(delete("/api/games/2"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        mvc.perform(get("/api/games/2")).andExpect(status().isNotFound());
    }

    @Test
    void deleteUnknownIdReturns404() throws Exception {
        mvc.perform(delete("/api/games/999"))
                .andExpect(status().isNotFound());
    }
}
