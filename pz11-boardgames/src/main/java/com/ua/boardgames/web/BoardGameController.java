package com.ua.boardgames.web;

import com.ua.boardgames.service.BoardGameService;
import com.ua.boardgames.web.dto.BoardGameCardDto;
import com.ua.boardgames.web.dto.BoardGameDetailDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/games")
public class BoardGameController {

    private final BoardGameService gameService;

    public BoardGameController(BoardGameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping
    public List<BoardGameCardDto> list() {
        return gameService.findAll();
    }

    @GetMapping("/{id}")
    public BoardGameDetailDto getOne(@PathVariable Long id) {
        return gameService.findById(id);
    }
}
