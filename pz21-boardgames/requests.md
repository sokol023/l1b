# Приклади запитів — ПЗ 21 (ігри в PostgreSQL)

```bash
docker compose up -d
./mvnw spring-boot:run
```

Ендпоінти ті самі, що й раніше; змінилось лише сховище ігор.

## Ігри (`/api/games`) — зберігаються в PostgreSQL

```bash
curl http://localhost:8080/api/games                                  # 200, перелік
curl -G http://localhost:8080/api/games --data-urlencode "category=Стратегія"
curl http://localhost:8080/api/games/1                                # 200 / 404
curl -i -X POST http://localhost:8080/api/games \
  -H "Content-Type: application/json" --data-binary "@game.json"     # 201, id = 6
curl -i -X PUT http://localhost:8080/api/games/6 \
  -H "Content-Type: application/json" --data-binary "@game.json"     # 200 / 404
curl -i -X DELETE http://localhost:8080/api/games/6                   # 204 / 404
```

## Перевірка, що дані пережили перезапуск

```bash
curl -i -X POST http://localhost:8080/api/games \
  -H "Content-Type: application/json" --data-binary "@game.json"     # → "id": 6
# зупинити застосунок (Ctrl+C) і запустити знову: ./mvnw spring-boot:run
curl http://localhost:8080/api/games/6                                # → 200, «Азул»
```

Те саме видно прямо в БД:

```bash
docker exec -it boardgames-postgres psql -U boardgames -d boardgames \
  -c "SELECT id, title, price, category FROM board_games ORDER BY id;"
```

## Заходи (`/api/events`) — поки в пам'яті

Запити такі самі, як на ПЗ 13–15 (`requests.md` у `pz15-boardgames`), тіло — `event.json`.

> **Windows і кирилиця.** Тіло JSON надсилайте з файлу (`--data-binary "@game.json"`),
> категорію у фільтрі пишіть URL-кодованою (`?category=%D0%A1%D1%82%D1%80%D0%B0%D1%82%D0%B5%D0%B3%D1%96%D1%8F`).
> У PowerShell — `curl.exe`, а не `curl`.
