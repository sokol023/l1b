package com.ua.boardgames.service;

import com.ua.boardgames.domain.GameEvent;
import com.ua.boardgames.exception.GameEventNotFoundException;
import com.ua.boardgames.repository.GameEventRepository;
import com.ua.boardgames.service.mapper.GameEventMapper;
import com.ua.boardgames.web.dto.CityEventsCountDto;
import com.ua.boardgames.web.dto.GameEventCardDto;
import com.ua.boardgames.web.dto.GameEventDetailDto;
import com.ua.boardgames.web.dto.GameEventRequest;
import com.ua.boardgames.web.dto.PageDto;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Модульні тести сервісу заходів. Сервіс ізольовано: і репозиторій, і маппер — mock,
 * тож перевіряється лише логіка самого сервісу (фільтр, 404, призначення id).
 */
class GameEventServiceImplTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 12, 11, 0);

    private final GameEventRepository repository = mock(GameEventRepository.class);
    private final GameEventMapper mapper = mock(GameEventMapper.class);
    private final GameEventService service = new GameEventServiceImpl(repository, mapper);

    private static GameEvent event(Long id) {
        return new GameEvent(id, "Кубок Колонізаторів", "Колонізатори", "Турнір", "Житомир",
                "Клуб «Кубик»", START, 16, new BigDecimal("150.00"), "Опис");
    }

    private static GameEventDetailDto detail(Long id, String title) {
        return new GameEventDetailDto(id, title, "Колонізатори", "Турнір", "Житомир",
                "Клуб «Кубик»", START, 16, new BigDecimal("150.00"), "Опис");
    }

    private static GameEventRequest request(String title) {
        return new GameEventRequest(title, "Колонізатори", "Турнір", "Житомир",
                "Клуб «Кубик»", START, 16, new BigDecimal("150.00"), "Опис");
    }

    @Test
    void findAll_withoutCity_returnsAllCards() {
        GameEvent e = event(1L);
        GameEventCardDto card = new GameEventCardDto(1L, e.getTitle(), "Житомир", START, e.getEntryFee());
        when(repository.findAll()).thenReturn(List.of(e));
        when(mapper.toCard(e)).thenReturn(card);

        assertThat(service.findAll(null)).containsExactly(card);
        verify(repository, never()).findByCity(any());
    }

    @Test
    void findAll_withCity_usesFilter() {
        when(repository.findByCity("Київ")).thenReturn(List.of());

        assertThat(service.findAll("  Київ ")).isEmpty();
        verify(repository).findByCity("Київ");
        verify(repository, never()).findAll();
    }

    @Test
    void findPage_blankCity_meansNoFilter() {
        Pageable pageable = PageRequest.of(0, 2);
        GameEvent e = event(1L);
        GameEventCardDto card = new GameEventCardDto(1L, e.getTitle(), "Житомир", START, e.getEntryFee());
        when(repository.findPage(null, pageable)).thenReturn(new PageImpl<>(List.of(e), pageable, 3));
        when(mapper.toCard(e)).thenReturn(card);

        PageDto<GameEventCardDto> page = service.findPage("   ", pageable);

        assertThat(page.content()).containsExactly(card);
        assertThat(page.totalElements()).isEqualTo(3);
        assertThat(page.totalPages()).isEqualTo(2);
    }

    @Test
    void findPage_trimsCity() {
        Pageable pageable = PageRequest.of(0, 5);
        when(repository.findPage("Київ", pageable)).thenReturn(new PageImpl<>(List.of(), pageable, 0));

        assertThat(service.findPage(" Київ ", pageable).content()).isEmpty();
        verify(repository).findPage("Київ", pageable);
    }

    @Test
    void findFree_mapsEventsFromView() {
        GameEvent e = event(2L);
        when(repository.findFree()).thenReturn(List.of(e));
        when(mapper.toCard(e)).thenReturn(new GameEventCardDto(2L, "Безкоштовний", "Житомир", START, BigDecimal.ZERO));

        assertThat(service.findFree()).extracting(GameEventCardDto::id).containsExactly(2L);
    }

    @Test
    void countInCity_returnsFunctionResult() {
        when(repository.countInCity("Київ")).thenReturn(6L);

        assertThat(service.countInCity(" Київ")).isEqualTo(new CityEventsCountDto("Київ", 6));
    }

    @Test
    void findById_returnsDetail() {
        GameEvent e = event(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(e));
        when(mapper.toDetail(e)).thenReturn(detail(1L, e.getTitle()));

        GameEventDetailDto dto = service.findById(1L);

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.title()).isEqualTo("Кубок Колонізаторів");
    }

    @Test
    void findById_throwsWhenNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(GameEventNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void create_savesWithoutIdAndReturnsAssignedId() {
        GameEventRequest req = request("Новий турнір");
        GameEvent mapped = event(null);
        GameEvent saved = event(6L);
        when(mapper.toDomain(req)).thenReturn(mapped);
        when(repository.save(mapped)).thenReturn(saved);
        when(mapper.toDetail(saved)).thenReturn(detail(6L, "Новий турнір"));

        GameEventDetailDto dto = service.create(req);

        assertThat(dto.id()).isEqualTo(6L);
        ArgumentCaptor<GameEvent> captor = ArgumentCaptor.forClass(GameEvent.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getId()).isNull();   // id задає сховище, не клієнт
    }

    @Test
    void update_keepsIdFromPath() {
        GameEventRequest req = request("Оновлений");
        GameEvent mapped = event(null);
        when(repository.findById(3L)).thenReturn(Optional.of(event(3L)));
        when(mapper.toDomain(req)).thenReturn(mapped);
        when(repository.save(mapped)).thenReturn(mapped);
        when(mapper.toDetail(mapped)).thenReturn(detail(3L, "Оновлений"));

        GameEventDetailDto dto = service.update(3L, req);

        assertThat(dto.title()).isEqualTo("Оновлений");
        assertThat(mapped.getId()).isEqualTo(3L);
    }

    @Test
    void update_throwsWhenNotFound_andDoesNotSave() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(999L, request("X")))
                .isInstanceOf(GameEventNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void delete_removesExisting() {
        when(repository.deleteById(2L)).thenReturn(true);

        service.delete(2L);

        verify(repository).deleteById(2L);
    }

    @Test
    void delete_throwsWhenNotFound() {
        when(repository.deleteById(999L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(999L))
                .isInstanceOf(GameEventNotFoundException.class);
    }
}
