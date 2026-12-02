# Розробка застосунків на Spring Boot — практичні заняття

**Виконав:** курсант Б. Сокол

Спільний репозиторій для всіх практичних робіт дисципліни: кожна робота лежить
в окремій папці й запускається сама по собі.
Еталонний проєкт викладача: <https://github.com/LyukSergey/l1b>.

Власна предметна область: **BoardGames UA**, магазин настільних ігор (сутність `BoardGame`),
а з ПЗ 13 — ще й ігрові заходи магазину (сутність `GameEvent`: турніри, ігрові вечори).
Стек: Spring Boot 3.4.x, Java 21, Maven.

| Папка | Заняття | Що зроблено |
|---|---|---|
| [`pz11-boardgames`](pz11-boardgames) | ПЗ 11 (заняття 1.1) | Шари domain / repository / service / web, DTO, сидер, `GET /api/games` і `GET /api/games/{id}` (404 для неіснуючого id) |
| [`pz12-boardgames`](pz12-boardgames) | ПЗ 12 (заняття 1.2) | Повний CRUD: `POST` (201), `PUT` (200/404), `DELETE` (204/404), фільтр `?category=`, вхідний DTO `BoardGameRequest` без `id` |
| [`pz13-boardgames`](pz13-boardgames) | ПЗ 13 (практичне 1.3) | Власна сутність `GameEvent`: 5 ендпоінтів CRUD `/api/events`, шари з інтерфейсами, 3 DTO, сидер, фільтр `?city=`, валідація `@Valid` (400) |
| [`pz14-boardgames`](pz14-boardgames) | ПЗ 14 (заняття 1.4) | Тести для `BoardGame`: Mockito (сервіс), `@WebMvcTest` + `MockMvc` (контролер); валідація `BoardGameRequest`; `@RestControllerAdvice` + `ErrorResponse` для 404/400 |
| [`pz15-boardgames`](pz15-boardgames) | ПЗ 15 (практичне 1.5) | Тести для `GameEvent`: Mockito (сервіс), `@WebMvcTest` + `MockMvc` (контролер); `@RestControllerAdvice` з єдиним `ErrorResponse` для 404/400; звіт про покриття — у [README роботи](pz15-boardgames/README.md) |
| [`pz21-boardgames`](pz21-boardgames) | ПЗ 21 (заняття 2.1) | `BoardGame` у PostgreSQL: `docker-compose.yml`, `@Entity`, JPA-адаптер за тим самим інтерфейсом (сервіс і контролер без змін), in-memory під профілем, інтеграційні тести з Testcontainers |
| [`pz22-boardgames`](pz22-boardgames) | ПЗ 22 (заняття 2.2) | Liquibase: `createTable` + seed (23 гри у двох changeSet'ах), `ddl-auto: validate`; `GET /api/games/page` (`Pageable` → `PageDto`, `?page=&size=&sort=`); опис помилки контрольної суми — у [README роботи](pz22-boardgames/README.md) |
| [`pz23-boardgames`](pz23-boardgames) | ПЗ 23 (практичне 2.3) | `GameEvent` у PostgreSQL: Liquibase (25 заходів), `GET /api/events/page` з фільтром `?city=` і сортуванням, SQL-view `free_game_events`, функція `count_events_in_city`, автономні тести з Testcontainers — див. [README роботи](pz23-boardgames/README.md) |

Приклади запитів до кожної роботи наведено у файлі `requests.md` у її папці.

## Запуск

Потрібен JDK 21. Із папки потрібної роботи:

```bash
./mvnw spring-boot:run        # Linux / macOS / Git Bash
.\mvnw.cmd spring-boot:run    # Windows PowerShell
```

Застосунок слухає порт 8080. Тести запускаються командою `./mvnw test`.
