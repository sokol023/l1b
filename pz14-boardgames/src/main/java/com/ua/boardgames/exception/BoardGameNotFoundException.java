package com.ua.boardgames.exception;

/**
 * Гру з указаним id не знайдено.
 * Статус 404 і тіло відповіді формує {@code GlobalExceptionHandler}.
 */
public class BoardGameNotFoundException extends RuntimeException {

    public BoardGameNotFoundException(Long id) {
        super("Гру з id=" + id + " не знайдено");
    }
}
