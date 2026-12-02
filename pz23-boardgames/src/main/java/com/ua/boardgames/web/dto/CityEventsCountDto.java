package com.ua.boardgames.web.dto;

/** Результат збереженої функції count_events_in_city: скільки заходів у місті. */
public record CityEventsCountDto(String city, long events) {
}
