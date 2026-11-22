# Розробка застосунків на Spring Boot — практичні заняття

**Виконав:** курсант Б. Сокол

Спільний репозиторій для всіх практичних робіт дисципліни: кожна робота лежить
в окремій папці й запускається сама по собі.
Еталонний проєкт викладача: <https://github.com/LyukSergey/l1b>.

Власна предметна область: **BoardGames UA**, магазин настільних ігор (сутність `BoardGame`).
Стек: Spring Boot 3.4.x, Java 21, Maven.

| Папка | Заняття | Що зроблено |
|---|---|---|
| [`pz11-boardgames`](pz11-boardgames) | ПЗ 11 (заняття 1.1) | Шари domain / repository / service / web, DTO, сидер, `GET /api/games` і `GET /api/games/{id}` (404 для неіснуючого id) |

Приклади запитів до кожної роботи наведено у файлі `requests.md` у її папці.

## Запуск

Потрібен JDK 21. Із папки потрібної роботи:

```bash
./mvnw spring-boot:run        # Linux / macOS / Git Bash
.\mvnw.cmd spring-boot:run    # Windows PowerShell
```

Застосунок слухає порт 8080. Тести запускаються командою `./mvnw test`.
