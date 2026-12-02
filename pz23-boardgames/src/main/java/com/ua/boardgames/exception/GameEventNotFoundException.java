package com.ua.boardgames.exception;

/**
 * Захід із указаним id не знайдено.
 * Статус 404 і тіло відповіді формує {@code GlobalExceptionHandler}, тому
 * {@code @ResponseStatus} тут більше немає.
 */
public class GameEventNotFoundException extends RuntimeException {

    public GameEventNotFoundException(Long id) {
        super("Захід з id=" + id + " не знайдено");
    }
}
