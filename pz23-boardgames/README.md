# ПЗ 23 — CRUD власної сутності `GameEvent` у PostgreSQL + пагінація, VIEW, функція

Практичне заняття 2.3. Власна сутність з ПЗ 13 — **ігрові заходи** (`/api/events`) —
перенесена з пам'яті в **PostgreSQL** за патерном занять 2.1–2.2: `@Entity`, JPA-адаптер за
тим самим інтерфейсом, схема й стартові дані через Liquibase, пагінація й сортування,
фільтр за містом, SQL-view і збережена функція.

## Запуск

```bash
docker compose down -v && docker compose up -d   # чиста база PostgreSQL 16 (alpine)
./mvnw spring-boot:run                           # під Java 21
```

Liquibase застосовує 7 changeSet'ів: 3 для ігор (ПЗ 22) і 4 нові для заходів. Якщо база
лишилась після ПЗ 22, він доганяє тільки нові: `Run: 4`, `Previously run: 3`.

## Що зроблено (відповідно до «Що здати»)

| № | Вимога | Де |
|---|---|---|
| 1 | CRUD `GameEvent` на PostgreSQL (БД у Docker) | `domain/GameEvent` (`@Entity`, `game_events`), `repository/jpa/GameEventJpaRepository`, `JpaGameEventRepositoryAdapter` (`@Primary`), `docker-compose.yml` |
| 2 | Схема й дані — Liquibase, `ddl-auto: validate`, 15–30 записів | `004-create-game-events.yaml` (`createTable` + індекс), `005-seed-game-events.yaml` (**25 заходів**, зсув лічильника на 26) |
| 3 | `/page` з `?page=&size=&sort=` і власним `PageDto` | `GET /api/events/page` → `PageDto<GameEventCardDto>` (`content`, `page`, `size`, `totalElements`, `totalPages`) |
| 4 | Фільтр за полем | `?city=` — похідні методи `findByCityIgnoreCase(city, Pageable)` і `findByCityIgnoreCaseOrderByStartsAtAscIdAsc` |
| 5 | Integration-тести з Testcontainers | `web/GameEventPostgresIntegrationTest`, `LiquibaseMigrationIntegrationTest` |
| 6 | Дві сторінки в `requests.md` | `page=0` і `page=1`, а також фільтр, view і функція |

**DIP.** `GameEventServiceImpl` і `GameEventController` для CRUD не змінились: вони залежать
від інтерфейсу `GameEventRepository`. Змінилась лише реалізація сховища: замість
`InMemoryGameEventRepository` (тепер `@Profile("inmemory")`) працює JPA-адаптер. Нові методи
в сервісі й контролері — це нові можливості (сторінка, view, функція), а не переробка CRUD.

## Пагінація

`GET /api/events/page?city=Київ&page=0&size=5&sort=entryFee,desc`

- `Pageable` Spring збирає з параметрів: `page` (з 0), `size` (за замовчуванням 10, максимум 100),
  `sort=поле,asc|desc`. Без `sort` діє сортування за датою (`@PageableDefault(sort = "startsAt")`).
- Репозиторій повертає `Page<GameEvent>`. Spring Data робить два запити: сторінку
  (`LIMIT/OFFSET`) і `count(*)` з тією самою умовою, тому `Page` знає `totalElements` і
  `totalPages`. `Slice` count-запиту не робить і знає лише, чи є наступна порція.
- Назовні віддається власний `PageDto`, а не `Page` зі службовими полями Spring.

## VIEW і збережена функція (`006-view-and-function.yaml`)

- **`free_game_events`** — SQL-view з безкоштовними заходами (`entry_fee = 0`). Це збережений
  запит: зміни в `game_events` одразу видно у view (перевірено тестом). Читається нативним
  `@Query(value = "SELECT * FROM free_game_events …", nativeQuery = true)` → `GET /api/events/free`.
- **`count_events_in_city(p_city varchar) RETURNS bigint`** — функція PostgreSQL на мові SQL,
  рахує заходи в місті без урахування регістру. Викликається нативним
  `@Query(value = "SELECT count_events_in_city(:city)", nativeQuery = true)` →
  `GET /api/events/count?city=…`. У Liquibase для неї вимкнено `splitStatements`, бо в тілі
  функції є `;`.
- Для обох changeSet'ів описано `rollback` (`dropView`, `DROP FUNCTION`).

## Тести

`./mvnw test` під Java 21. Тестам з Testcontainers потрібен Docker; без нього вони
пропускаються, решта проходить.

`GameEventPostgresIntegrationTest` — **автономні** тести: `@BeforeEach` очищає таблицю, кожен
тест сам створює свої 25 записів:
- `size=10` → 10 елементів, `totalElements=25`, `totalPages=3`; `page=1` починається з 11-го;
- фільтр `city=київ` разом із пагінацією (8 з 25, 2 сторінки по 5);
- сортування `entryFee,desc`;
- view повертає лише безкоштовні й одразу бачить зміни в таблиці;
- функція рахує без урахування регістру; без `city` → `400`;
- повний CRUD через API з перевіркою вмісту таблиці.

`LiquibaseMigrationIntegrationTest`: усі 7 changeSet'ів застосовано по разу й по порядку,
view і функція існують у БД, лічильники `id` зсунуто за seed-дані.
Модульні тести сервісу (Mockito) і `@WebMvcTest` доповнено для `/page`, `/free`, `/count`.

Спільний PostgreSQL-контейнер (singleton) описано в `AbstractIntegrationTest`.
