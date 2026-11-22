# Приклади запитів — ПЗ 11 (ендпоінти читання)

Запуск (потрібен JDK 21) з папки `pz11-boardgames`:
`./mvnw spring-boot:run` (у Windows: `.\mvnw.cmd spring-boot:run`). Порт 8080.

## 1. Перелік ігор (картки)

```bash
curl http://localhost:8080/api/games
```
Очікувано: `200` і масив із 5 карток (`id`, `title`, `publisher`, `price`, `players`, `boxImageUrl`).

## 2. Одна гра з деталями

```bash
curl http://localhost:8080/api/games/1
```
Очікувано: `200` і повний опис гри (кількість гравців, час партії, вік, категорія, опис).

## 3. Неіснуюча гра → 404

```bash
curl -i http://localhost:8080/api/games/999
```
Очікувано: `HTTP/1.1 404`.
