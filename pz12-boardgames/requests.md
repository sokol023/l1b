# Приклади запитів — ПЗ 12 (повний CRUD)

Запуск (потрібен JDK 21) з папки `pz12-boardgames`:
`./mvnw spring-boot:run` (у Windows: `.\mvnw.cmd spring-boot:run`). Порт 8080.

Усі шість операцій: перелік, фільтр за категорією, одна гра, створення, оновлення, видалення.
Категорії в стартових даних: `Стратегія`, `Сімейна`, `Вечірня`, `Кооперативна`.

---

## 1. Перелік ігор

```bash
curl http://localhost:8080/api/games
```
Очікувано: `200` і масив карток.

## 2. Перелік із фільтром за категорією

```bash
curl -G http://localhost:8080/api/games --data-urlencode "category=Стратегія"
```
Поверне лише ігри цієї категорії («Колонізатори», «Тераформування Марса»).
Регістр не має значення.

## 3. Одна гра з деталями

```bash
curl http://localhost:8080/api/games/1
```
Очікувано: `200`. Неіснуючий id (`/api/games/999`) дає `404`.

## 4. Створити гру (POST → 201 Created)

```bash
curl -i -X POST http://localhost:8080/api/games \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Азул",
    "publisher": "Plan B Games",
    "price": 1290.00,
    "minPlayers": 2,
    "maxPlayers": 4,
    "playTimeMinutes": 45,
    "minAge": 8,
    "category": "Сімейна",
    "boxImageUrl": "/images/azul.jpg",
    "description": "Викладайте мозаїку з керамічних плиток."
  }'
```
Очікувано: `HTTP/1.1 201` і JSON створеної гри з призначеним `id`.

## 5. Оновити гру (PUT → 200 OK)

```bash
curl -i -X PUT http://localhost:8080/api/games/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Колонізатори. Мореплавці",
    "publisher": "Kosmos",
    "price": 1890.00,
    "minPlayers": 3,
    "maxPlayers": 4,
    "playTimeMinutes": 120,
    "minAge": 10,
    "category": "Стратегія",
    "boxImageUrl": "/images/catan.jpg",
    "description": "Доповнення: кораблі, нові острови та морські маршрути."
  }'
```
Очікувано: `HTTP/1.1 200` і JSON оновленої гри.

## 6. Оновити неіснуючу гру → 404

```bash
curl -i -X PUT http://localhost:8080/api/games/999 \
  -H "Content-Type: application/json" \
  -d '{ "title": "X", "price": 1, "category": "Y" }'
```
Очікувано: `HTTP/1.1 404`.

## 7. Видалити гру (DELETE → 204 No Content)

```bash
curl -i -X DELETE http://localhost:8080/api/games/2
```
Очікувано: `HTTP/1.1 204` (без тіла).

## 8. Видалити неіснуючу гру → 404

```bash
curl -i -X DELETE http://localhost:8080/api/games/999
```
Очікувано: `HTTP/1.1 404`.

> **Windows і кирилиця.** Консоль Windows може передати кирилицю в аргументах curl не в
> UTF-8: тоді фільтр повертає `[]`, а POST/PUT дають `400`. У такому разі:
> - у фільтрі пишіть категорію URL-кодованою:
>   `curl.exe "http://localhost:8080/api/games?category=%D0%A1%D1%82%D1%80%D0%B0%D1%82%D0%B5%D0%B3%D1%96%D1%8F"` (Стратегія);
> - тіло JSON надсилайте з UTF-8 файлу (у цій папці є готовий `game.json`):
>   `curl.exe -i -X POST http://localhost:8080/api/games -H "Content-Type: application/json" --data-binary "@game.json"`.
>
> У PowerShell пишіть `curl.exe`, а не `curl` (це псевдонім `Invoke-WebRequest`).
