package com.ua.boardgames.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BoardGameApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void listReturnsSeededCards() throws Exception {
        mvc.perform(get("/api/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].title").value("Колонізатори"))
                .andExpect(jsonPath("$[0].players").value("3–4"))
                .andExpect(jsonPath("$[0].description").doesNotExist());
    }

    @Test
    void getOneReturnsDetails() throws Exception {
        mvc.perform(get("/api/games/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.category").value("Стратегія"))
                .andExpect(jsonPath("$.playTimeMinutes").value(90));
    }

    @Test
    void unknownIdReturns404() throws Exception {
        mvc.perform(get("/api/games/999"))
                .andExpect(status().isNotFound());
    }
}
