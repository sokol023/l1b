package com.ua.boardgames.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Захід із указаним id не знайдено → HTTP 404. */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class GameEventNotFoundException extends RuntimeException {

    public GameEventNotFoundException(Long id) {
        super("Захід з id=" + id + " не знайдено");
    }
}
