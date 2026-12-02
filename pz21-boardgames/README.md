# ПЗ 21 — перенесення `BoardGame` на PostgreSQL (JPA)

Самостійна робота до заняття 2.1. Ігри магазину (`/api/games`) тепер зберігаються не в
пам'яті, а в **PostgreSQL**, і дані переживають перезапуск застосунку. Заходи
(`/api/events`) поки лишаються в пам'яті: їх перенесено на ПЗ 23.

## Запуск

```bash
docker compose up -d            # PostgreSQL 16 (alpine), БД/користувач/пароль: boardgames
./mvnw spring-boot:run          # під Java 21
```

Без бази даних (як у Модулі 1): `./mvnw spring-boot:run -Dspring-boot.run.profiles=inmemory`.

## Що змінилось

| Файл | Зміна |
|---|---|
| `docker-compose.yml` | PostgreSQL `postgres:16-alpine`, том `boardgames-pgdata`, healthcheck `pg_isready` |
| `pom.xml` | `spring-boot-starter-data-jpa`, `postgresql`; для тестів — `spring-boot-testcontainers`, `testcontainers` (`junit-jupiter`, `postgresql`); Ryuk вимкнено в surefire |
| `application.yaml` | datasource (з можливістю перевизначити через `SPRING_DATASOURCE_*`), `ddl-auto: update`, `open-in-view: false` |
| `domain/BoardGame` | `@Entity`, `@Table(name = "board_games")`, `@Id` + `@GeneratedValue(IDENTITY)`, `@Column` для обов'язкових полів і точності ціни |
| `repository/jpa/BoardGameJpaRepository` | `JpaRepository<BoardGame, Long>` + похідний метод `findByCategoryIgnoreCaseOrderByIdAsc` |
| `repository/jpa/JpaBoardGameRepositoryAdapter` | реалізує **наш** `BoardGameRepository` через Spring Data; `@Primary` |
| `repository/InMemoryBoardGameRepository` | лишився, але лише під `@Profile("inmemory")` |
| `config/BoardGameSeeder` | додає стартові ігри тільки в порожню таблицю (інакше дублікати після кожного рестарту) |

**Сервіс (`BoardGameServiceImpl`) і контролер (`BoardGameController`) не змінились** — вони
залежать від інтерфейсу `BoardGameRepository`, а не від конкретного сховища (DIP).

### Транзакції та `LazyInitializationException`

У `BoardGame` немає колекцій (`@ElementCollection`) — усі поля прості й завантажуються
одразу, тому лінивих колекцій, які довелося б «дотягувати» поза сесією, немає.
Кожен метод `JpaRepository` (`save`, `findById`, `deleteById` …) Spring Data виконує у
власній транзакції. OSIV вимкнено (`open-in-view: false`), щоб сесія не трималась на весь
HTTP-запит.

## Доказ персистентності

1. `./mvnw spring-boot:run` → `GET /api/games` повертає 5 стартових ігор.
2. `POST /api/games` (тіло з `game.json`) → `201`, `"id": 6`.
3. Зупинити застосунок і запустити знову → `GET /api/games/6` повертає «Азул», а в переліку
   6 ігор (стартові не задублювались).
4. Перевірка в самій БД:
   ```bash
   docker exec -it boardgames-postgres psql -U boardgames -d boardgames \
     -c "SELECT id, title, price, category FROM board_games ORDER BY id;"
   ```

## Тести

`./mvnw test` під Java 21.

- `repository/BoardGamePostgresIntegrationTest` — **Testcontainers**, справжній PostgreSQL:
  сервіс отримує саме JPA-адаптер; `save` призначає `id` і пише рядок у БД; фільтр за
  категорією без урахування регістру; `deleteById` true/false; повний CRUD через API з
  перевіркою, що дані справді в таблиці. Перед кожним тестом таблиця очищається.
- `web/GameEventApiTest` — наскрізний тест заходів; контекст теж підключається до Postgres.
- Модульні тести (Mockito) і `@WebMvcTest` з ПЗ 14–15 — без бази даних.

Спільний контейнер (singleton) описано в `AbstractIntegrationTest`. Якщо Docker на машині
немає, тести з Testcontainers **пропускаються** (`disabledWithoutDocker = true`), а
решта проходить.
