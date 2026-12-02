package com.ua.boardgames.service;

import com.ua.boardgames.web.dto.BoardGameCardDto;
import com.ua.boardgames.web.dto.BoardGameDetailDto;
import com.ua.boardgames.web.dto.BoardGameRequest;
import com.ua.boardgames.web.dto.PageDto;
import org.springframework.data.domain.Pageable;

import java.util.List;

/** Бізнес-операції з настільними іграми. */
public interface BoardGameService {

    /** @param category категорія для фільтра; {@code null} або порожня — усі ігри. */
    List<BoardGameCardDto> findAll(String category);

    /** ПЗ 22: сторінка карток із метаданими (кількість записів і сторінок). */
    PageDto<BoardGameCardDto> findPage(Pageable pageable);

    BoardGameDetailDto findById(Long id);

    BoardGameDetailDto create(BoardGameRequest request);

    BoardGameDetailDto update(Long id, BoardGameRequest request);

    void delete(Long id);
}
