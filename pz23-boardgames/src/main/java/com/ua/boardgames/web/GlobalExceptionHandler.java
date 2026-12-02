package com.ua.boardgames.web;

import com.ua.boardgames.exception.BoardGameNotFoundException;
import com.ua.boardgames.exception.GameEventNotFoundException;
import com.ua.boardgames.web.dto.ErrorResponse;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Comparator;
import java.util.List;

/**
 * Глобальна обробка помилок: усі контролери віддають помилки в одному форматі
 * ({@link ErrorResponse}), а не стандартну сторінку Spring.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({GameEventNotFoundException.class, BoardGameNotFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(RuntimeException ex) {
        return new ErrorResponse(404, "Not Found", ex.getMessage(), List.of());
    }

    /** Тіло з {@code @Valid} не пройшло перевірку — перелічуємо поля та причини. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidation(MethodArgumentNotValidException ex) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .sorted(Comparator.naturalOrder())
                .toList();
        return new ErrorResponse(400, "Bad Request", "Помилка валідації", details);
    }

    /** ПЗ 22: сортування за полем, якого немає в сутності ({@code ?sort=colour}). */
    @ExceptionHandler(PropertyReferenceException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleUnknownSortProperty(PropertyReferenceException ex) {
        return new ErrorResponse(400, "Bad Request",
                "Невідоме поле сортування: " + ex.getPropertyName(), List.of());
    }

    /** ПЗ 23: не передано обов'язковий параметр запиту (напр. {@code ?city=} для /count). */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleMissingParam(MissingServletRequestParameterException ex) {
        return new ErrorResponse(400, "Bad Request",
                "Не вказано обов'язковий параметр: " + ex.getParameterName(), List.of());
    }

    /** Тіло не вдалося прочитати: зламаний JSON або неправильний формат дати/числа. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleUnreadable(HttpMessageNotReadableException ex) {
        return new ErrorResponse(400, "Bad Request",
                "Некоректне тіло запиту (перевірте JSON і формати полів)", List.of());
    }
}
