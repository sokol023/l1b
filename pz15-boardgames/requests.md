# Приклади запитів — ПЗ 15 (обробка помилок для `GameEvent`)

Запуск (потрібен JDK 21) з папки `pz15-boardgames`:
`./mvnw spring-boot:run` (у Windows: `.\mvnw.cmd spring-boot:run`). Порт 8080.

Ендпоінти ті самі, що на ПЗ 13 (`/api/events`, `/api/games`). Нове: усі помилки
повертаються в **єдиному форматі** `ErrorResponse`:

```json
{ "status": 404, "error": "Not Found", "message": "...", "details": [] }
```

Нижче наведено реальні відповіді запущеного застосунку.

---

## Успішні операції

```bash
curl http://localhost:8080/api/events                                   # 200, 5 карток
curl -G http://localhost:8080/api/events --data-urlencode "city=Київ"    # 200, 2 заходи
curl http://localhost:8080/api/events/1                                 # 200, деталі
curl -i -X POST http://localhost:8080/api/events \
  -H "Content-Type: application/json" --data-binary "@event.json"      # 201, id = 6
curl -i -X PUT http://localhost:8080/api/events/6 \
  -H "Content-Type: application/json" --data-binary "@event.json"      # 200
curl -i -X DELETE http://localhost:8080/api/events/5                    # 204, без тіла
```

## 404 — захід не знайдено

```bash
curl -i http://localhost:8080/api/events/999
```
```json
{"status":404,"error":"Not Found","message":"Захід з id=999 не знайдено","details":[]}
```
Той самий формат повертають `PUT /api/events/999`, повторний `DELETE /api/events/5`
і `GET /api/games/999` (`"Гру з id=999 не знайдено"`).

## 400 — тіло не пройшло валідацію

```bash
curl -i -X POST http://localhost:8080/api/events \
  -H "Content-Type: application/json" \
  -d '{ "title": "", "gameTitle": "Азул", "city": "Київ", "maxSeats": -1 }'
```
```json
{"status":400,"error":"Bad Request","message":"Помилка валідації",
 "details":["maxSeats: кількість місць має бути додатною",
            "startsAt: дата й час початку обов'язкові",
            "title: назва обов'язкова"]}
```

## 400 — тіло неможливо прочитати (зламаний JSON або дата не в ISO-форматі)

```bash
curl -i -X POST http://localhost:8080/api/events \
  -H "Content-Type: application/json" \
  -d '{ "title": "X", "startsAt": "tomorrow" }'
```
```json
{"status":400,"error":"Bad Request","message":"Некоректне тіло запиту (перевірте JSON і формати полів)","details":[]}
```

> **Windows і кирилиця.** Якщо консоль передає кирилицю не в UTF-8, тіло надсилайте з
> файлу (`--data-binary "@event.json"`), а місто у фільтрі пишіть URL-кодованим:
> `?city=%D0%9A%D0%B8%D1%97%D0%B2` (Київ). У PowerShell пишіть `curl.exe`, а не `curl`.
