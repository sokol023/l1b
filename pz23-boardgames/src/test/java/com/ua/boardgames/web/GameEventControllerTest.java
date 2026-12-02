package com.ua.boardgames.web;

import com.ua.boardgames.exception.GameEventNotFoundException;
import com.ua.boardgames.service.GameEventService;
import com.ua.boardgames.web.dto.CityEventsCountDto;
import com.ua.boardgames.web.dto.GameEventCardDto;
import com.ua.boardgames.web.dto.GameEventDetailDto;
import com.ua.boardgames.web.dto.GameEventRequest;
import com.ua.boardgames.web.dto.PageDto;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Інтеграційний тест веб-шару: піднімається лише MVC (контролер + GlobalExceptionHandler),
 * сервіс підмінено mock-об'єктом. {@code @MockitoBean} — заміна {@code @MockBean},
 * який позначено застарілим у Spring Boot 3.4.
 */
@WebMvcTest(GameEventController.class)
class GameEventControllerTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 12, 11, 0);

    private static final String VALID_BODY = """
            {"title":"Ніч Азулу","gameTitle":"Азул","format":"Ігровий вечір",
             "city":"Житомир","venue":"Клуб «Кубик»","startsAt":"2027-02-05T19:00:00",
             "maxSeats":12,"entryFee":0,"description":"Вечір мозаїки."}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GameEventService eventService;

    private static GameEventDetailDto detail(Long id, String title) {
        return new GameEventDetailDto(id, title, "Азул", "Ігровий вечір", "Житомир",
                "Клуб «Кубик»", START, 12, BigDecimal.ZERO, "Вечір мозаїки.");
    }

    // ---------- GET ----------

    @Test
    void list_returns200WithCards() throws Exception {
        when(eventService.findAll(null)).thenReturn(List.of(
                new GameEventCardDto(1L, "Кубок Колонізаторів", "Житомир", START, new BigDecimal("150.00"))));

        mockMvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Кубок Колонізаторів"))
                .andExpect(jsonPath("$[0].startsAt").value("2026-12-12T11:00:00"));
    }

    @Test
    void list_passesCityFilterToService() throws Exception {
        when(eventService.findAll("Київ")).thenReturn(List.of());

        mockMvc.perform(get("/api/events").param("city", "Київ"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        verify(eventService).findAll("Київ");
    }

    @Test
    void page_bindsCityAndPageable() throws Exception {
        when(eventService.findPage(eq("Київ"), any(Pageable.class)))
                .thenReturn(new PageDto<>(List.of(), 1, 5, 6, 2));

        mockMvc.perform(get("/api/events/page").param("city", "Київ")
                        .param("page", "1").param("size", "5").param("sort", "entryFee,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(6))
                .andExpect(jsonPath("$.totalPages").value(2));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(eventService).findPage(eq("Київ"), captor.capture());
        assertThat(captor.getValue().getPageNumber()).isEqualTo(1);
        assertThat(captor.getValue().getPageSize()).isEqualTo(5);
        assertThat(captor.getValue().getSort()).isEqualTo(Sort.by(Sort.Direction.DESC, "entryFee"));
    }

    @Test
    void page_defaultsToTenSortedByStart() throws Exception {
        when(eventService.findPage(any(), any(Pageable.class)))
                .thenReturn(new PageDto<>(List.of(), 0, 10, 0, 0));

        mockMvc.perform(get("/api/events/page")).andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(eventService).findPage(eq(null), captor.capture());
        assertThat(captor.getValue().getPageSize()).isEqualTo(10);
        assertThat(captor.getValue().getSort()).isEqualTo(Sort.by("startsAt"));
    }

    @Test
    void free_returnsCards() throws Exception {
        when(eventService.findFree()).thenReturn(List.of(
                new GameEventCardDto(2L, "Вечір кооперативних ігор", "Житомир", START, BigDecimal.ZERO)));

        mockMvc.perform(get("/api/events/free"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].entryFee").value(0));
    }

    @Test
    void count_returnsCityAndNumber() throws Exception {
        when(eventService.countInCity("Київ")).thenReturn(new CityEventsCountDto("Київ", 6));

        mockMvc.perform(get("/api/events/count").param("city", "Київ"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Київ"))
                .andExpect(jsonPath("$.events").value(6));
    }

    @Test
    void count_withoutCity_returns400() throws Exception {
        mockMvc.perform(get("/api/events/count"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Не вказано обов'язковий параметр: city"));
    }

    @Test
    void getOne_returns200WithDetails() throws Exception {
        when(eventService.findById(1L)).thenReturn(detail(1L, "Ніч Азулу"));

        mockMvc.perform(get("/api/events/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.gameTitle").value("Азул"))
                .andExpect(jsonPath("$.maxSeats").value(12));
    }

    @Test
    void getOne_returns404WithErrorBody() throws Exception {
        when(eventService.findById(999L)).thenThrow(new GameEventNotFoundException(999L));

        mockMvc.perform(get("/api/events/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Захід з id=999 не знайдено"))
                .andExpect(jsonPath("$.details").isArray());
    }

    // ---------- POST ----------

    @Test
    void create_returns201() throws Exception {
        when(eventService.create(any(GameEventRequest.class))).thenReturn(detail(6L, "Ніч Азулу"));

        mockMvc.perform(post("/api/events").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(6))
                .andExpect(jsonPath("$.title").value("Ніч Азулу"));
    }

    @Test
    void create_invalidBody_returns400WithFieldDetails() throws Exception {
        String invalid = """
                {"title":"","gameTitle":"Азул","city":"Київ","maxSeats":-1,"entryFee":-5}
                """;

        mockMvc.perform(post("/api/events").contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Помилка валідації"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details.length()").value(4))
                .andExpect(jsonPath("$.details[0]").value("entryFee: внесок не може бути від'ємним"));
        verify(eventService, never()).create(any());
    }

    @Test
    void create_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/api/events").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"X\",\"startsAt\":\"завтра\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details").isArray());
    }

    // ---------- PUT ----------

    @Test
    void update_returns200() throws Exception {
        when(eventService.update(eq(2L), any(GameEventRequest.class))).thenReturn(detail(2L, "Ніч Азулу"));

        mockMvc.perform(put("/api/events/2").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2));
    }

    @Test
    void update_missing_returns404() throws Exception {
        when(eventService.update(eq(999L), any(GameEventRequest.class)))
                .thenThrow(new GameEventNotFoundException(999L));

        mockMvc.perform(put("/api/events/999").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // ---------- DELETE ----------

    @Test
    void delete_returns204WithoutBody() throws Exception {
        mockMvc.perform(delete("/api/events/2"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        verify(eventService).delete(2L);
    }

    @Test
    void delete_missing_returns404() throws Exception {
        doThrow(new GameEventNotFoundException(999L)).when(eventService).delete(999L);

        mockMvc.perform(delete("/api/events/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Захід з id=999 не знайдено"));
    }
}
