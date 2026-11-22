package com.ua.boardgames.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Гру з указаним id не знайдено → HTTP 404. */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class BoardGameNotFoundException extends RuntimeException {

    public BoardGameNotFoundException(Long id) {
        super("Гру з id=" + id + " не знайдено");
    }
}
