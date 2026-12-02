package com.ua.boardgames.service;

import com.ua.boardgames.domain.BoardGame;
import com.ua.boardgames.exception.BoardGameNotFoundException;
import com.ua.boardgames.repository.BoardGameRepository;
import com.ua.boardgames.service.mapper.BoardGameMapper;
import com.ua.boardgames.web.dto.BoardGameCardDto;
import com.ua.boardgames.web.dto.BoardGameDetailDto;
import com.ua.boardgames.web.dto.BoardGameRequest;
import com.ua.boardgames.web.dto.PageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BoardGameServiceImpl implements BoardGameService {

    private final BoardGameRepository repository;
    private final BoardGameMapper mapper;

    public BoardGameServiceImpl(BoardGameRepository repository, BoardGameMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<BoardGameCardDto> findAll(String category) {
        List<BoardGame> games = (category == null || category.isBlank())
                ? repository.findAll()
                : repository.findByCategory(category);
        return games.stream().map(mapper::toCard).toList();
    }

    @Override
    public PageDto<BoardGameCardDto> findPage(Pageable pageable) {
        Page<BoardGameCardDto> page = repository.findAll(pageable).map(mapper::toCard);
        return new PageDto<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }

    @Override
    public BoardGameDetailDto findById(Long id) {
        BoardGame game = repository.findById(id)
                .orElseThrow(() -> new BoardGameNotFoundException(id));
        return mapper.toDetail(game);
    }

    @Override
    public BoardGameDetailDto create(BoardGameRequest request) {
        BoardGame game = mapper.toDomain(request);
        game.setId(null);
        return mapper.toDetail(repository.save(game));
    }

    @Override
    public BoardGameDetailDto update(Long id, BoardGameRequest request) {
        repository.findById(id).orElseThrow(() -> new BoardGameNotFoundException(id));
        BoardGame game = mapper.toDomain(request);
        game.setId(id);
        return mapper.toDetail(repository.save(game));
    }

    @Override
    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new BoardGameNotFoundException(id);
        }
    }
}
