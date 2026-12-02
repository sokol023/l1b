# Приклади запитів — ПЗ 22 (Liquibase, пагінація, сортування)

```bash
docker compose down -v && docker compose up -d     # чиста база
./mvnw spring-boot:run
```

Після міграцій у таблиці 23 гри (changeSet'и `002` + `003`).

## Пагінований перелік — дві різні сторінки

```bash
curl "http://localhost:8080/api/games/page?page=0&size=5"
```
```json
{"content":[{"id":1,"title":"Колонізатори",...}, ... {"id":5,...}],
 "page":0,"size":5,"totalElements":23,"totalPages":5}
```

```bash
curl "http://localhost:8080/api/games/page?page=1&size=5"
```
```json
{"content":[{"id":6,"title":"Азул",...}, ... {"id":10,...}],
 "page":1,"size":5,"totalElements":23,"totalPages":5}
```

## Сортування

```bash
curl "http://localhost:8080/api/games/page?size=3&sort=price,desc"
# Брасс: Бірмінгем (2690), Залізний трон (2450), Острів духів (2390)

curl "http://localhost:8080/api/games/page?size=5&sort=category,asc&sort=price,desc"
# спершу за категорією, усередині категорії — від найдорожчої
```

Без параметрів (`/api/games/page`): `page=0`, `size=10`, `sort=id`.

## Невідоме поле сортування → 400

```bash
curl -i "http://localhost:8080/api/games/page?sort=colour"
```
```json
{"status":400,"error":"Bad Request","message":"Невідоме поле сортування: colour","details":[]}
```

## Новий запис отримує id 24 (лічильник зсунуто міграцією)

```bash
curl -i -X POST http://localhost:8080/api/games \
  -H "Content-Type: application/json" --data-binary "@game.json"
# → 201, "id": 24
```

## Решта запитів

`GET/POST/PUT/DELETE /api/games`, фільтр `?category=` і заходи `/api/events` — як на ПЗ 21.

> У PowerShell пишіть `curl.exe`, URL із `&` беріть у лапки, тіло надсилайте з файлу.
