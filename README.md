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
| [`pz12-boardgames`](pz12-boardgames) | ПЗ 12 (заняття 1.2) | Повний CRUD: `POST` (201), `PUT` (200/404), `DELETE` (204/404), фільтр `?category=`, вхідний DTO `BoardGameRequest` без `id` |

Приклади запитів до кожної роботи наведено у файлі `requests.md` у її папці.

## Запуск

Потрібен JDK 21. Із папки потрібної роботи:

```bash
./mvnw spring-boot:run        # Linux / macOS / Git Bash
.\mvnw.cmd spring-boot:run    # Windows PowerShell
```

Застосунок слухає порт 8080. Тести запускаються командою `./mvnw test`.
