# Приклади запитів — ПЗ 23 (`GameEvent` у PostgreSQL)

```bash
docker compose down -v && docker compose up -d
./mvnw spring-boot:run
```

Після міграцій у таблиці `game_events` 25 заходів (грудень 2026 — березень 2027).
Нижче наведено реальні відповіді застосунку (скорочено).

## 1. Пагінований перелік — дві різні сторінки

```bash
curl "http://localhost:8080/api/events/page?page=0&size=5"
```
```json
{"content":[
  {"id":1,"title":"Кубок Колонізаторів","city":"Житомир","startsAt":"2026-12-12T11:00:00","entryFee":150.00},
  {"id":2,"title":"Вечір кооперативних ігор","city":"Житомир","startsAt":"2026-12-18T18:30:00","entryFee":0.00},
  {"id":3,"title":"Коднеймс-баттл","city":"Київ","startsAt":"2026-12-20T15:00:00","entryFee":100.00},
  {"id":4,"title":"Демо «Тераформування Марса»","city":"Київ","startsAt":"2027-01-09T12:00:00","entryFee":0.00},
  {"id":5,"title":"Сімейна субота","city":"Львів","startsAt":"2027-01-16T11:00:00","entryFee":50.00}],
 "page":0,"size":5,"totalElements":25,"totalPages":5}
```

```bash
curl "http://localhost:8080/api/events/page?page=1&size=5"
```
```json
{"content":[
  {"id":6,"title":"Ніч Азулу","city":"Житомир","startsAt":"2027-01-22T19:00:00","entryFee":0.00},
  {"id":7,"title":"Відкритий турнір «Сім чудес»","city":"Одеса","startsAt":"2027-01-23T12:00:00","entryFee":120.00},
  {"id":8,"title":"Квиток на потяг: марафон","city":"Харків","startsAt":"2027-01-24T16:00:00","entryFee":70.00},
  {"id":9,"title":"Демо «Розквіт»","city":"Львів","startsAt":"2027-01-30T13:00:00","entryFee":0.00},
  {"id":10,"title":"Ліга Діксіту","city":"Київ","startsAt":"2027-02-06T17:00:00","entryFee":80.00}],
 "page":1,"size":5,"totalElements":25,"totalPages":5}
```

## 2. Фільтр за містом + пагінація

```bash
curl -G "http://localhost:8080/api/events/page" --data-urlencode "city=Київ" -d size=3
```
```json
{"content":[{"id":3,"title":"Коднеймс-баттл",...},{"id":4,...},{"id":10,"title":"Ліга Діксіту",...}],
 "page":0,"size":3,"totalElements":6,"totalPages":2}
```

## 3. Сортування

```bash
curl "http://localhost:8080/api/events/page?size=3&sort=entryFee,desc"
# id 18 (200.00), id 23 (200.00), id 14 (150.00); totalPages 9

curl "http://localhost:8080/api/events/page?sort=city,asc&sort=startsAt,desc"
```

## 4. SQL-view `free_game_events` — безкоштовні заходи

```bash
curl http://localhost:8080/api/events/free
```
Очікувано: 10 заходів з `"entryFee":0.00` (id 2, 4, 6, 9, 13, 15, 17, 19, 22, 24), за датою.

## 5. Збережена функція `count_events_in_city`

```bash
curl -G http://localhost:8080/api/events/count --data-urlencode "city=Житомир"
```
```json
{"city":"Житомир","events":6}
```

Без параметра:

```bash
curl -i http://localhost:8080/api/events/count
```
```json
{"status":400,"error":"Bad Request","message":"Не вказано обов'язковий параметр: city","details":[]}
```

Те саме прямо в БД:

```bash
docker exec -it boardgames-postgres psql -U boardgames -d boardgames \
  -c "SELECT count_events_in_city('Житомир');" -c "SELECT id, title FROM free_game_events;"
```

## 6. CRUD (як на ПЗ 13, тепер у PostgreSQL)

```bash
curl -i -X POST http://localhost:8080/api/events \
  -H "Content-Type: application/json" --data-binary "@event.json"    # 201, "id": 26
curl http://localhost:8080/api/events/26                              # 200
curl -i -X PUT http://localhost:8080/api/events/26 \
  -H "Content-Type: application/json" --data-binary "@event.json"    # 200
curl -i -X DELETE http://localhost:8080/api/events/26                 # 204
curl -i http://localhost:8080/api/events/26                           # 404 (ErrorResponse)
```

> **Windows.** У PowerShell пишіть `curl.exe`, URL з `&` беріть у лапки. Кирилицю в
> параметрах кодуйте (`?city=%D0%9A%D0%B8%D1%97%D0%B2` — Київ), а тіло надсилайте з файлу.
