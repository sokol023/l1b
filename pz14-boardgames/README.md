# ПЗ 14 — тести та обробка помилок для `BoardGame`

Самостійна робота до заняття 1.4. Приріст до ПЗ 13: проєкт магазину настільних ігор
покрито тестами, а помилки API зведено до єдиного формату.

## Що зроблено

- **Валідація** вхідного `BoardGameRequest`: `@NotBlank` (`title`, `publisher`, `category`),
  `@NotNull` + `@Positive` (`price`), `@Positive` (кількість гравців, тривалість),
  `@PositiveOrZero` (`minAge`); `@Valid` на тілі `POST`/`PUT` у `BoardGameController`.
- **`ErrorResponse`** (record: `status`, `error`, `message`, `details`) — єдине тіло помилки.
- **`GlobalExceptionHandler`** (`@RestControllerAdvice`): «не знайдено» → `404`,
  невалідний `@Valid` → `400` з переліком полів, зламаний JSON → `400`.
- З `BoardGameNotFoundException` і `GameEventNotFoundException` прибрано `@ResponseStatus`.

## Тести

`./mvnw test` під **Java 21**. Усі тести зелені.

| Клас | Вид | Що перевіряє |
|---|---|---|
| `service/BoardGameServiceImplTest` | модульний (Mockito, репозиторій — `mock`) | перелік і фільтр за категорією, `findById` (знайдено / виняток), `create` призначає `id`, `update` і `delete` неіснуючого — виняток без збереження |
| `web/BoardGameControllerTest` | `@WebMvcTest` + `MockMvc` + `jsonPath`, сервіс — `@MockitoBean` | `200` перелік, `201` створення, `404` зі структурованим тілом (`GET`, `DELETE`), `400` з `details` для невалідного тіла |
| `web/BoardGameApiTest`, `web/GameEventApiTest` | наскрізні `@SpringBootTest` (з ПЗ 12–13) | повний CRUD на справжньому in-memory сховищі |

Сценарії помилок, покриті тестами: `404` (гру не знайдено — `GET`, `PUT`, `DELETE`) і `400`
(порожня назва + від'ємна ціна → два записи в `details`).
