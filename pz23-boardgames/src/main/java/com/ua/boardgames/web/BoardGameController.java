package com.ua.boardgames.web;

import com.ua.boardgames.service.BoardGameService;
import com.ua.boardgames.web.dto.BoardGameCardDto;
import com.ua.boardgames.web.dto.BoardGameDetailDto;
import com.ua.boardgames.web.dto.BoardGameRequest;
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
@RequestMapping("/api/games")
public class BoardGameController {

    private final BoardGameService gameService;

    public BoardGameController(BoardGameService gameService) {
        this.gameService = gameService;
    }

    /** Перелік ігор; необов'язковий фільтр {@code ?category=Стратегія}. */
    @GetMapping
    public List<BoardGameCardDto> list(@RequestParam(required = false) String category) {
        return gameService.findAll(category);
    }

    /**
     * ПЗ 22: пагінований перелік. Spring збирає {@link Pageable} з параметрів запиту:
     * {@code ?page=1&size=5&sort=price,desc} (page з 0). Без параметрів — 10 ігор за id.
     * Старий {@code GET /api/games} без пагінації лишається для сумісності.
     */
    @GetMapping("/page")
    public PageDto<BoardGameCardDto> page(@PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return gameService.findPage(pageable);
    }

    @GetMapping("/{id}")
    public BoardGameDetailDto getOne(@PathVariable Long id) {
        return gameService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)                       // 201
    public BoardGameDetailDto create(@Valid @RequestBody BoardGameRequest request) {
        return gameService.create(request);
    }

    @PutMapping("/{id}")
    public BoardGameDetailDto update(@PathVariable Long id,
                                     @Valid @RequestBody BoardGameRequest request) {
        return gameService.update(id, request);               // 200 або 404
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        gameService.delete(id);
        return ResponseEntity.noContent().build();            // 204
    }
}
