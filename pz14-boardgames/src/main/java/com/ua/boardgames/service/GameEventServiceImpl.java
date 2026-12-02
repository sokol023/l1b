package com.ua.boardgames.service;

import com.ua.boardgames.domain.GameEvent;
import com.ua.boardgames.exception.GameEventNotFoundException;
import com.ua.boardgames.repository.GameEventRepository;
import com.ua.boardgames.service.mapper.GameEventMapper;
import com.ua.boardgames.web.dto.GameEventCardDto;
import com.ua.boardgames.web.dto.GameEventDetailDto;
import com.ua.boardgames.web.dto.GameEventRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GameEventServiceImpl implements GameEventService {

    private final GameEventRepository repository;
    private final GameEventMapper mapper;

    public GameEventServiceImpl(GameEventRepository repository, GameEventMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<GameEventCardDto> findAll(String city) {
        List<GameEvent> events = (city == null || city.isBlank())
                ? repository.findAll()
                : repository.findByCity(city.trim());
        return events.stream().map(mapper::toCard).toList();
    }

    @Override
    public GameEventDetailDto findById(Long id) {
        return mapper.toDetail(getOrThrow(id));
    }

    @Override
    public GameEventDetailDto create(GameEventRequest request) {
        GameEvent event = mapper.toDomain(request);
        event.setId(null);
        return mapper.toDetail(repository.save(event));
    }

    @Override
    public GameEventDetailDto update(Long id, GameEventRequest request) {
        getOrThrow(id);
        GameEvent event = mapper.toDomain(request);
        event.setId(id);
        return mapper.toDetail(repository.save(event));
    }

    @Override
    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new GameEventNotFoundException(id);
        }
    }

    private GameEvent getOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new GameEventNotFoundException(id));
    }
}
