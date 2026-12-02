package com.ua.boardgames.service;

import com.ua.boardgames.domain.BoardGame;
import com.ua.boardgames.exception.BoardGameNotFoundException;
import com.ua.boardgames.repository.BoardGameRepository;
import com.ua.boardgames.service.mapper.BoardGameMapper;
import com.ua.boardgames.web.dto.BoardGameCardDto;
import com.ua.boardgames.web.dto.BoardGameDetailDto;
import com.ua.boardgames.web.dto.BoardGameRequest;
import com.ua.boardgames.web.dto.PageDto;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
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
 * Модульні тести сервісу ігор. Репозиторій — mock (без сховища й без Spring),
 * маппер справжній: він простий і без залежностей.
 */
class BoardGameServiceImplTest {

    private final BoardGameRepository repository = mock(BoardGameRepository.class);
    private final BoardGameMapper mapper = new BoardGameMapper();
    private final BoardGameService service = new BoardGameServiceImpl(repository, mapper);

    private static BoardGame catan(Long id) {
        return new BoardGame(id, "Колонізатори", "Kosmos", new BigDecimal("1650.00"),
                3, 4, 90, 10, "Стратегія", "/images/catan.jpg", "Опис");
    }

    private static BoardGameRequest request(String title) {
        return new BoardGameRequest(title, "Kosmos", new BigDecimal("1650.00"),
                3, 4, 90, 10, "Стратегія", "/images/catan.jpg", "Опис");
    }

    @Test
    void findAll_withoutCategory_returnsCards() {
        when(repository.findAll()).thenReturn(List.of(catan(1L)));

        List<BoardGameCardDto> cards = service.findAll(null);

        assertThat(cards).hasSize(1);
        assertThat(cards.get(0).players()).isEqualTo("3–4");
        verify(repository, never()).findByCategory(any());
    }

    @Test
    void findAll_withCategory_usesFilter() {
        when(repository.findByCategory("Стратегія")).thenReturn(List.of(catan(1L)));

        assertThat(service.findAll("Стратегія")).extracting(BoardGameCardDto::title)
                .containsExactly("Колонізатори");
        verify(repository, never()).findAll();
    }

    @Test
    void findPage_mapsPageToDtoWithMetadata() {
        Pageable pageable = PageRequest.of(1, 2);
        when(repository.findAll(pageable)).thenReturn(
                new PageImpl<>(List.of(catan(3L), catan(4L)), pageable, 5));

        PageDto<BoardGameCardDto> page = service.findPage(pageable);

        assertThat(page.content()).extracting(BoardGameCardDto::id).containsExactly(3L, 4L);
        assertThat(page.page()).isEqualTo(1);
        assertThat(page.size()).isEqualTo(2);
        assertThat(page.totalElements()).isEqualTo(5);
        assertThat(page.totalPages()).isEqualTo(3);
    }

    @Test
    void findById_returnsGame() {
        when(repository.findById(1L)).thenReturn(Optional.of(catan(1L)));

        BoardGameDetailDto dto = service.findById(1L);

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.playTimeMinutes()).isEqualTo(90);
    }

    @Test
    void findById_throwsWhenNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(BoardGameNotFoundException.class)
                .hasMessage("Гру з id=999 не знайдено");
    }

    @Test
    void create_returnsGameWithAssignedId() {
        when(repository.save(any(BoardGame.class))).thenAnswer(inv -> {
            BoardGame g = inv.getArgument(0);
            assertThat(g.getId()).isNull();   // id задає сховище
            g.setId(6L);
            return g;
        });

        BoardGameDetailDto dto = service.create(request("Азул"));

        assertThat(dto.id()).isEqualTo(6L);
        assertThat(dto.title()).isEqualTo("Азул");
    }

    @Test
    void update_throwsWhenNotFound_andDoesNotSave() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(999L, request("X")))
                .isInstanceOf(BoardGameNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void delete_throwsWhenNotFound() {
        when(repository.deleteById(999L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(999L))
                .isInstanceOf(BoardGameNotFoundException.class);
    }
}
