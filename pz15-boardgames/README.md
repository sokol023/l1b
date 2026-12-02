# ПЗ 15 — тести та обробка помилок для `GameEvent`

Продовження ПЗ 13: сутність **`GameEvent`** (ігрові заходи магазину, `/api/events`)
покрита тестами, а помилки API зведено до єдиного формату.

## Що зроблено

- **Валідація вхідного DTO** `GameEventRequest`: `@NotBlank` (`title`, `gameTitle`, `city`),
  `@NotNull` (`startsAt`), `@Positive` (`maxSeats`), `@PositiveOrZero` (`entryFee`);
  `@Valid` на тілі `POST`/`PUT`.
- **`ErrorResponse`** (record: `status`, `error`, `message`, `details`) — єдине тіло помилки.
- **`GlobalExceptionHandler`** (`@RestControllerAdvice`):
  - `GameEventNotFoundException`, `BoardGameNotFoundException` → `404`;
  - `MethodArgumentNotValidException` (не пройшов `@Valid`) → `400` з переліком полів;
  - `HttpMessageNotReadableException` (зламаний JSON, неправильна дата) → `400`.
- З винятків «не знайдено» прибрано `@ResponseStatus`: статус і тіло тепер формує обробник.

## Тести

Запуск: `./mvnw test` (під **Java 21**). Результат: **32 тести, усі зелені**.

| Клас | Вид | Що ізольовано | Тестів |
|---|---|---|---|
| `service/GameEventServiceImplTest` | модульний (Mockito) | репозиторій і маппер — `mock()` | 9 |
| `service/mapper/GameEventMapperTest` | модульний | без Spring | 2 |
| `web/GameEventControllerTest` | інтеграційний веб-шару (`@WebMvcTest` + `MockMvc` + `jsonPath`) | сервіс — `@MockitoBean` | 11 |
| `web/GameEventApiTest` | наскрізний (`@SpringBootTest`) | нічого, справжнє in-memory сховище | 3 |
| `web/BoardGameApiTest` | наскрізний (з ПЗ 12) | — | 7 |

> `@MockitoBean` — заміна анотації `@MockBean`, яку в Spring Boot 3.4 позначено застарілою.
> Працює так само: підміняє бін у контексті mock-об'єктом.

### Покриті сценарії (`GameEvent`)

| Операція | Успіх | Помилка |
|---|---|---|
| `GET /api/events` | `200`, картки; фільтр `?city=` передається в сервіс | — |
| `GET /api/events/{id}` | `200`, деталі | `404` + тіло (`status`, `error`, `message`, `details`) |
| `POST /api/events` | `201`, призначений `id` | `400` валідація (4 поля в `details`), `400` зламаний JSON / дата |
| `PUT /api/events/{id}` | `200`, `id` береться зі шляху | `404` + тіло |
| `DELETE /api/events/{id}` | `204`, без тіла | `404` + тіло |

Сервіс окремо: фільтр за містом (обрізання пробілів, без виклику `findAll`), `create`
передає в сховище об'єкт без `id`, `update`/`delete` неіснуючого кидають виняток і нічого
не зберігають.

### Що лишилося непокритим і чому

- **`InMemoryGameEventRepository` окремим тестом.** Сховище тимчасове (у Модулі 2 його
  замінить JPA/PostgreSQL), а його поведінку вже перевіряють наскрізні тести через API.
- **Одночасний доступ** (кілька потоків пишуть у `ConcurrentHashMap`). Для навчального
  in-memory сховища це не критично, а надійний тест конкурентності складний.
- **`500 Internal Server Error`.** Окремого обробника для непередбачених винятків немає,
  тому немає й тесту: такі помилки віддає стандартний механізм Spring Boot.
- **Валідація `BoardGameRequest`.** Завдання стосується власної сутності ПЗ 13, тому
  правила валідації додано лише для `GameEvent`. Для ігор перевірено тільки формат `404`.
- **Межі дат** (захід у минулому). Бізнес-правила для цього не задано, тому не перевіряємо.
