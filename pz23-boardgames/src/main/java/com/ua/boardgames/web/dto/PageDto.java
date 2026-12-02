package com.ua.boardgames.web.dto;

import java.util.List;

/**
 * Вузький контракт сторінки для клієнта: лише вміст і метадані.
 * Spring-тип {@code Page} назовні не віддаємо — у нього багато службових полів,
 * а зміна його структури зламала б наш API.
 *
 * @param page номер сторінки (з 0)
 */
public record PageDto<T>(List<T> content, int page, int size,
                         long totalElements, int totalPages) {
}
