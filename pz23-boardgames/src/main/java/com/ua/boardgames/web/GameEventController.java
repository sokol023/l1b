package com.ua.boardgames.web;

import com.ua.boardgames.service.GameEventService;
import com.ua.boardgames.web.dto.CityEventsCountDto;
import com.ua.boardgames.web.dto.GameEventCardDto;
import com.ua.boardgames.web.dto.GameEventDetailDto;
import com.ua.boardgames.web.dto.GameEventRequest;
import com.ua.boardgames.web.dto.PageDto;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class GameEventController {

    private final GameEventService eventService;

    public GameEventController(GameEventService eventService) {
        this.eventService = eventService;
    }

    /** Перелік заходів за датою; необов'язковий фільтр {@code ?city=Житомир}. */
    @GetMapping
    public List<GameEventCardDto> list(@RequestParam(required = false) String city) {
        return eventService.findAll(city);
    }

    /**
     * ПЗ 23: пагінований перелік з необов'язковим фільтром за містом:
     * {@code ?city=Київ&page=0&size=5&sort=entryFee,desc}. Без sort — за датою початку.
     */
    @GetMapping("/page")
    public PageDto<GameEventCardDto> page(@RequestParam(required = false) String city,
                                          @PageableDefault(size = 10, sort = "startsAt") Pageable pageable) {
        return eventService.findPage(city, pageable);
    }

    /** ПЗ 23: безкоштовні заходи — читаються з SQL-view free_game_events. */
    @GetMapping("/free")
    public List<GameEventCardDto> free() {
        return eventService.findFree();
    }

    /** ПЗ 23: кількість заходів у місті — результат збереженої функції count_events_in_city. */
    @GetMapping("/count")
    public CityEventsCountDto count(@RequestParam String city) {
        return eventService.countInCity(city);
    }

    @GetMapping("/{id}")
    public GameEventDetailDto getOne(@PathVariable Long id) {
        return eventService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)                       // 201
    public GameEventDetailDto create(@Valid @RequestBody GameEventRequest request) {
        return eventService.create(request);
    }

    @PutMapping("/{id}")
    public GameEventDetailDto update(@PathVariable Long id,
                                     @Valid @RequestBody GameEventRequest request) {
        return eventService.update(id, request);              // 200 або 404
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        eventService.delete(id);
        return ResponseEntity.noContent().build();            // 204
    }
}
