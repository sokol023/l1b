package com.ua.boardgames.web.dto;

import java.util.List;

/**
 * Єдиний формат тіла помилки для всього API.
 *
 * @param status  HTTP-код (404, 400 …)
 * @param error   стандартна назва статусу ("Not Found", "Bad Request")
 * @param message зрозуміле пояснення
 * @param details перелік конкретних проблем (напр. полів, що не пройшли валідацію)
 */
public record ErrorResponse(int status, String error, String message, List<String> details) {
}
