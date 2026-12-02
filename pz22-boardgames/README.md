# ПЗ 22 — міграції Liquibase, пагінація та сортування

Самостійна робота до заняття 2.2. Приріст до ПЗ 21: схему й стартові дані таблиці
`board_games` тепер створюють **міграції Liquibase**, Hibernate лише перевіряє схему
(`ddl-auto: validate`), а перелік ігор має **пагінований ендпоінт** із сортуванням.

## Запуск на чистій базі

```bash
docker compose down -v          # видалити том зі старими даними
docker compose up -d
./mvnw spring-boot:run          # під Java 21
```

У логах Liquibase:

```
Running Changeset: db/changelog/changes/001-create-board-games.yaml::001-create-board-games::b.sokol
ChangeSet ... 001-create-board-games ... ran successfully in 10ms
ChangeSet ... 002-seed-board-games ... ran successfully in 34ms
ChangeSet ... 003-seed-more-board-games ... ran successfully
UPDATE SUMMARY
Run:                          3
Previously run:               0
Total change sets:            3
```

Під час повторного старту: `Run: 0`, `Previously run: 3`. Уже застосовані changeSet'и не
виконуються вдруге.

```bash
docker exec -it boardgames-postgres psql -U boardgames -d boardgames \
  -c "SELECT id, author, filename FROM databasechangelog ORDER BY orderexecuted;"
```

## Міграції

| Файл | Що робить |
|---|---|
| `db/changelog/db.changelog-master.yaml` | лише підключає файли змін (`include`) у потрібному порядку |
| `changes/001-create-board-games.yaml` | `createTable board_games`: типи й імена колонок збігаються з сутністю `BoardGame` |
| `changes/002-seed-board-games.yaml` | `insert` 20 ігор (id 1–20) + `ALTER TABLE … RESTART WITH 21` |
| `changes/003-seed-more-board-games.yaml` | **другий, окремий** changeSet: ще 3 гри (id 21–23) + `RESTART WITH 24` |

`id` у seed задано явно, тому наприкінці кожного seed-changeSet лічильник автоінкремента
зсувається. Інакше перший `POST` отримав би вже зайнятий `id` і впав би з помилкою ключа.
Перевірено: після міграцій новий `POST` отримує `id: 24`.

`BoardGameSeeder` у коді лишився тільки для профілю `inmemory`, бо в БД дані тепер
створює Liquibase.

## Що буде, якщо змінити вже застосований changeSet

Liquibase для кожного застосованого changeSet зберігає в `DATABASECHANGELOG` **контрольну
суму** (MD5) його вмісту. Перед кожним запуском він перераховує суми з файлів і звіряє їх із
записаними.

Експеримент: у вже застосованому `002-seed-board-games.yaml` змінено ціну «Колонізаторів»
(1650.00 → 1550.00), після чого застосунок запущено на тій самій БД. Він **не стартує**:

```
liquibase.ui : ERROR: Exception Primary Class:  ValidationFailedException
     1 changesets check sum
          db/changelog/changes/002-seed-board-games.yaml::002-seed-board-games::b.sokol
          was: 9:45957cc9847f529aac3d7d98e49bac62 but is now: 9:328e4145a4592438dd91acfb2793135b
BeanCreationException: Error creating bean with name 'entityManagerFactory' ... Failed to initialize dependency 'liquibase'
```

**Чому так.** Changeset уже виконано, і база відповідає його *старому* вмісту. Liquibase не
перезапускає змінений changeSet, бо не знає, як «відкотити» старі дані й застосувати нові
(повторний `insert` дав би дублікати або конфлікт ключів). Тому він зупиняє старт, щоб схема
в різних середовищах не розійшлась непомітно. Правило: **застосовані changeSet'и не
редагують, зміни додають новим changeSet'ом.** Наприклад, ціну виправили б окремим
`004-update-...yaml` з `update`.

## Пагінація і сортування

`GET /api/games/page` приймає `Pageable`, який Spring збирає з параметрів запиту:
`page` (з 0), `size` (за замовчуванням 10, максимум 100), `sort=поле,asc|desc` (можна кілька).
Повертає власний вузький `PageDto`, а не Spring-тип `Page` цілком:

```json
{"content":[...], "page":0, "size":5, "totalElements":23, "totalPages":5}
```

Шари: контролер (`@PageableDefault(size = 10, sort = "id")`) → сервіс (`Page<BoardGame>` →
`PageDto<BoardGameCardDto>`) → `BoardGameRepository.findAll(Pageable)` → JPA-адаптер →
`JpaRepository.findAll(pageable)`: два SQL-запити, сторінка з `LIMIT/OFFSET` і `count(*)`.
Сортування за неіснуючим полем (`?sort=colour`) повертає `400` у форматі `ErrorResponse`.
Старий `GET /api/games` без пагінації лишився для сумісності.

## Тести

`./mvnw test` під Java 21 (тести з Testcontainers потребують Docker; без нього вони пропускаються).

- `LiquibaseMigrationIntegrationTest`: три changeSet'и застосовано по одному разу й у
  правильному порядку, lock знято, після seed лічильник `id` ≥ 24.
- `web/BoardGamePaginationIntegrationTest`: 25 власних ігор; `size=10` → 10 елементів,
  `totalElements=25`, `totalPages=3`; остання сторінка має 5 елементів; `sort=price,desc`;
  сортування за двома полями; `400` для невідомого поля.
- `BoardGameControllerTest` (`@WebMvcTest`): `?page=1&size=5&sort=price,desc` перетворюється
  на правильний `Pageable`, а без параметрів діють типові значення.
- `BoardGameServiceImplTest`: мапінг `Page` → `PageDto` з метаданими.
- Решта тестів з ПЗ 14, 15 і 21.
