# Приклади запитів — ПЗ 13 (CRUD власної сутності `GameEvent`)

Запуск (потрібен JDK 21) з папки `pz13-boardgames`:
`./mvnw spring-boot:run` (у Windows: `.\mvnw.cmd spring-boot:run`). Порт 8080.

Нова сутність — **ігровий захід** магазину (турнір, ігровий вечір, демо-показ):
`title`, `gameTitle`, `format`, `city`, `venue`, `startsAt`, `maxSeats`, `entryFee`, `description`.
Ендпоінти — `/api/events`. Ігри з ПЗ 11–12 (`/api/games`) працюють як і раніше.

---

## 1. Перелік заходів (за датою початку)

```bash
curl http://localhost:8080/api/events
```
Очікувано: `200` і масив із 5 карток (`id`, `title`, `city`, `startsAt`, `entryFee`).

## 2. Фільтр за містом (самостійна, п. 2)

```bash
curl -G http://localhost:8080/api/events --data-urlencode "city=Київ"
```
Очікувано: два заходи в Києві. Регістр не має значення.

## 3. Один захід з деталями

```bash
curl http://localhost:8080/api/events/1
```
Очікувано: `200` і повний опис («Кубок Колонізаторів», 16 місць, внесок 150.00).

## 4. Неіснуючий захід → 404

```bash
curl -i http://localhost:8080/api/events/999
```
Очікувано: `HTTP/1.1 404`.

## 5. Створити захід (POST → 201 Created)

```bash
curl -i -X POST http://localhost:8080/api/events \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Ніч Азулу",
    "gameTitle": "Азул",
    "format": "Ігровий вечір",
    "city": "Житомир",
    "venue": "Клуб «Кубик», вул. Київська, 12",
    "startsAt": "2027-02-05T19:00:00",
    "maxSeats": 12,
    "entryFee": 0,
    "description": "Вечір мозаїки: кілька столів Азулу."
  }'
```
Очікувано: `HTTP/1.1 201` і JSON створеного заходу з `id: 6`.

## 6. Оновити захід (PUT → 200 OK / 404)

```bash
curl -i -X PUT http://localhost:8080/api/events/2 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Вечір кооперативних ігор (перенесено)",
    "gameTitle": "Пандемія",
    "format": "Ігровий вечір",
    "city": "Житомир",
    "venue": "Магазин BoardGames UA, вул. Михайлівська, 5",
    "startsAt": "2026-12-19T18:30:00",
    "maxSeats": 16,
    "entryFee": 0,
    "description": "Перенесли на суботу й додали ще один стіл."
  }'
```
Очікувано: `HTTP/1.1 200`. Для `/api/events/999` — `404`.

## 7. Видалити захід (DELETE → 204 No Content / 404)

```bash
curl -i -X DELETE http://localhost:8080/api/events/5
```
Очікувано: `HTTP/1.1 204` без тіла; повторний запит — `404`.

## 8. Запит, що порушує валідацію → 400 (самостійна, п. 3)

```bash
curl -i -X POST http://localhost:8080/api/events \
  -H "Content-Type: application/json" \
  -d '{ "title": "", "gameTitle": "Азул", "city": "Київ", "maxSeats": -1 }'
```
Очікувано: `HTTP/1.1 400` — порожня назва, від'ємна кількість місць і немає `startsAt`.
(Структуроване тіло помилки з переліком полів з'явиться на ПЗ 15.)

> **Windows і кирилиця.** Якщо консоль передає кирилицю не в UTF-8, фільтр поверне `[]`,
> а POST/PUT — `400`. Тоді місто пишіть URL-кодованим
> (`?city=%D0%9A%D0%B8%D1%97%D0%B2` — Київ), а тіло надсилайте з файлу:
> `curl.exe -i -X POST http://localhost:8080/api/events -H "Content-Type: application/json" --data-binary "@event.json"`.
