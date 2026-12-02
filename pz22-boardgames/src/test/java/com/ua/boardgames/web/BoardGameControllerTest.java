package com.ua.boardgames.web;

import com.ua.boardgames.exception.BoardGameNotFoundException;
import com.ua.boardgames.service.BoardGameService;
import com.ua.boardgames.web.dto.BoardGameCardDto;
import com.ua.boardgames.web.dto.BoardGameDetailDto;
import com.ua.boardgames.web.dto.BoardGameRequest;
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
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Інтеграційний тест веб-шару ігор: контролер + GlobalExceptionHandler, сервіс — mock.
 * {@code @MockitoBean} — заміна {@code @MockBean}, застарілого в Spring Boot 3.4.
 */
@WebMvcTest(BoardGameController.class)
class BoardGameControllerTest {

    private static final String VALID_BODY = """
            {"title":"Азул","publisher":"Plan B Games","price":1290.00,
             "minPlayers":2,"maxPlayers":4,"playTimeMinutes":45,"minAge":8,
             "category":"Сімейна","boxImageUrl":"/images/azul.jpg","description":"Мозаїка"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BoardGameService gameService;

    @Test
    void list_returnsGames() throws Exception {
        when(gameService.findAll(null)).thenReturn(List.of(
                new BoardGameCardDto(1L, "Колонізатори", "Kosmos", new BigDecimal("1650.00"),
                        "3–4", "/images/catan.jpg")));

        mockMvc.perform(get("/api/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Колонізатори"))
                .andExpect(jsonPath("$[0].players").value("3–4"));
    }

    @Test
    void page_bindsPageSizeAndSortFromQuery() throws Exception {
        when(gameService.findPage(any(Pageable.class))).thenReturn(
                new PageDto<>(List.of(), 1, 5, 23, 5));

        mockMvc.perform(get("/api/games/page")
                        .param("page", "1").param("size", "5").param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.totalElements").value(23))
                .andExpect(jsonPath("$.totalPages").value(5));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(gameService).findPage(captor.capture());
        assertThat(captor.getValue().getPageNumber()).isEqualTo(1);
        assertThat(captor.getValue().getPageSize()).isEqualTo(5);
        assertThat(captor.getValue().getSort()).isEqualTo(Sort.by(Sort.Direction.DESC, "price"));
    }

    @Test
    void page_withoutParams_usesDefaults() throws Exception {
        when(gameService.findPage(any(Pageable.class))).thenReturn(
                new PageDto<>(List.of(), 0, 10, 0, 0));

        mockMvc.perform(get("/api/games/page")).andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(gameService).findPage(captor.capture());
        assertThat(captor.getValue().getPageNumber()).isZero();
        assertThat(captor.getValue().getPageSize()).isEqualTo(10);
        assertThat(captor.getValue().getSort()).isEqualTo(Sort.by("id"));
    }

    @Test
    void getOne_returns404WithErrorBody() throws Exception {
        when(gameService.findById(999L)).thenThrow(new BoardGameNotFoundException(999L));

        mockMvc.perform(get("/api/games/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Гру з id=999 не знайдено"));
    }

    @Test
    void create_returns201() throws Exception {
        when(gameService.create(any(BoardGameRequest.class))).thenReturn(
                new BoardGameDetailDto(6L, "Азул", "Plan B Games", new BigDecimal("1290.00"),
                        2, 4, 45, 8, "Сімейна", "/images/azul.jpg", "Мозаїка"));

        mockMvc.perform(post("/api/games").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(6));
    }

    @Test
    void create_invalidBody_returns400WithDetails() throws Exception {
        String invalid = """
                {"title":"","publisher":"Kosmos","price":-10,"category":"Стратегія"}
                """;

        mockMvc.perform(post("/api/games").contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Помилка валідації"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details.length()").value(2))
                .andExpect(jsonPath("$.details[0]").value("price: ціна має бути додатною"))
                .andExpect(jsonPath("$.details[1]").value("title: назва обов'язкова"));
        verify(gameService, never()).create(any());
    }

    @Test
    void delete_missing_returns404() throws Exception {
        doThrow(new BoardGameNotFoundException(999L)).when(gameService).delete(999L);

        mockMvc.perform(delete("/api/games/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
