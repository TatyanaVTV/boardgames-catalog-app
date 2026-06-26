# Каталог настольных игр

Веб-приложение на Spring Boot для ведения каталога настольных игр с поддержкой логического удаления, хронологической сортировки и русскоязычным интерфейсом.

---

## Основные возможности

- Просмотр списка активных (не удалённых) игр, отсортированных по дате создания (от старых к новым).
- Добавление новой игры с указанием названия, количества игроков, рекомендуемого возраста, жанра и издателя.
- Логическое удаление игры (становится невидимой, но остаётся в базе данных).
- Восстановление удалённой игры.
- Автоматическое заполнение базы тестовыми данными при первом запуске.
- Управление издателями: просмотр, добавление, логическое удаление, восстановление.
- Глобальная обработка ошибок с выводом понятных сообщений на русском языке.
- Отдельный CSS-файл.

---

## Используемые технологии

- **Java 17**
- **Spring Boot 3.5** (Web, Data JPA, Thymeleaf)
- **PostgreSQL 15** (в Docker-контейнере)
- **Hibernate** (JPA)
- **Thymeleaf** (шаблонизатор)
- **Lombok** (сокращение шаблонного кода)
- **Gradle** (Kotlin DSL)
- **Docker Compose** (для запуска БД)
- **HTML5 + CSS3**

---

## Требования для локального запуска

- Установленные **Docker** и **Docker Compose**
- **Java 17** или выше
- **Gradle** (можно использовать встроенный wrapper `./gradlew`)

---

## Инструкция по запуску

1. **Клонируйте репозиторий**
   ``bash
   git clone https://github.com/ваш-логин/spring-catalog-app.git
   cd spring-catalog-app
   ``

2. **Запустите контейнер PostgreSQL**
   ``bash
   docker-compose up -d
   ``
   База будет доступна по адресу `localhost:5432`, имя БД – `bgcatalog_db`, пользователь – `bgcatalog_user`, пароль – `bgcatalog_pass`.

3. **Соберите и запустите приложение**
   ``bash
   ./gradlew bootRun
   ``
   (На Windows используйте `gradlew.bat bootRun`)

4. **Откройте браузер** и перейдите по адресу:
   ``http://localhost:8080``

5. **Автоматическое заполнение данных**
   При первом запуске, если таблица игр пуста, скрипт `DataLoader` добавит несколько тестовых игр от трёх издателей (Crowd Games, GaGa Games, Cosmodrome Games) с распределением по жанрам: Евро, Семейная, ККИ, Босс-батлер, Сюжетная RPG.

---

## Структура проекта

```
src/main/java/com/example/catalog/
├── CatalogApplication.java               // главный класс запуска
├── config/
│   └── DataLoader.java                    // загрузчик начальных данных
├── controller/
│   └── BoardGameController.java           // контроллер для игр
│   └── PublisherController.java           // контроллер для издателей
├── service/                               // интерфейсы сервисов
│   ├── BoardGameService.java
│   ├── PublisherService.java
│   └── impl/                              // реализации сервисов
│       ├── BoardGameServiceImpl.java
│       └── PublisherServiceImpl.java
├── repository/
│   ├── BoardGameRepository.java
│   └── PublisherRepository.java
├── model/
│   ├── BoardGame.java                     // сущность игры (UUID, поля, даты, флаг удаления)
│   ├── Publisher.java                     // сущность издателя (UUID, имя, сайт, даты, флаг удаления)
│   └── Genre.java                         // перечисление жанров с русскими названиями
└── exception/
    ├── NotFoundException.java             // кастомное исключение (приватный конструктор + статические методы)
    └── GlobalExceptionHandler.java        // глобальный перехват ошибок (500, 404, NotFound)
```

Ресурсы:
```
src/main/resources/
├── application.yml                        // конфигурация (БД, временная зона, Thymeleaf, обработка 404)
├── static/css/styles.css                  // файл со стилями
└── templates/
    ├── games.html                         // главная страница со списком игр и формой добавления
    ├── publishers.html                    // страница управления издателями
    └── error.html                         // страница ошибок
```

---

## Конфигурация (application.yml)

Основные настройки:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/bgcatalog_db
    username: bgcatalog_user
    password: bgcatalog_pass
  jpa:
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        jdbc:
          time_zone: UTC
  thymeleaf:
    cache: false
  mvc:
    throw-exception-if-no-handler-found: true   # для обработки 404
  web:
    resources:
      add-mappings: false
```

---

## Особенности реализации

### Модель данных

- **UUID** генерируется базой данных (`@GeneratedValue(strategy = GenerationType.UUID)`).
- Поля дат: `createDate`, `updateDate`, `deleteDate` (аннотации `@CreationTimestamp`, `@UpdateTimestamp`).
- Флаг `deleted` (логическое удаление) – по умолчанию `false`.
- Связь `@ManyToOne` с издателем.

### Жанры (enum Genre)

Каждый жанр содержит русское название для вывода в интерфейсе:
```java
@RequiredArgsConstructor
@Getter
public enum Genre {
    EURO("Евро"),
    FAMILY("Семейная"),
    CARD_COLLECTION("ККИ"),
    BOSS_BATTLER("Босс-батлер"),
    STORY_RPG("Сюжетная RPG");

    private final String russianName;
}
```

### Сервисы

- Выделены интерфейсы (`BoardGameService`, `PublisherService`) и их реализации (`*ServiceImpl`).
- Методы возвращают только активные записи (где `deleted = false`).
- Сортировка по `createDate` (по возрастанию) реализована в репозитории: `findAllByDeletedFalseOrderByCreateDateAsc()`.

### Контроллеры

- **BoardGameController** (`/`)
    - `GET /` – список игр и форма добавления.
    - `POST /games/add` – добавление игры.
    - `POST /games/delete/{id}` – логическое удаление игры.
    - `POST /games/restore/{id}` – восстановление игры.

- **PublisherController** (`/publishers`)
    - `GET /publishers` – список издателей и форма добавления.
    - `POST /publishers/add` – добавление издателя.
    - `POST /publishers/delete/{id}` – логическое удаление издателя.
    - `POST /publishers/restore/{id}` – восстановление издателя.
    - 
### Обработка исключений

- `NotFoundException` – выбрасывается через статические методы `publisherNotFound(UUID id)` и `boardGameNotFound(UUID id)`, формирующие сообщение на русском.
- `GlobalExceptionHandler` перехватывает:
    - все `Exception` → статус 500, сообщение с деталями;
    - `NotFoundException` → статус 404, сообщение о ненайденном ресурсе;
    - `NoHandlerFoundException` → статус 404, сообщение "page not found".

### Интерфейс

- Отдельный файл `styles.css`.
- В таблице выводятся русские названия жанров (`game.genre.russianName`).

---

## Скрипт начальной загрузки (DataLoader)

При первом запуске (если нет ни одной активной игры) создаются три издателя и несколько игр. Пример фрагмента:

```java
var crowd = publisherService.save(CROWD_GAMES);
var gaga = publisherService.save(GAGA);
var cosmo = publisherService.save(COSMODROME_GAMES);

// Евро
boardGameService.create("Бессознательное", 2, 4, 14, Genre.EURO, gaga.getId());
boardGameService.create("Племена Ветра", 2, 4, 12, Genre.EURO, cosmo.getId());
```

---

## Пример взаимодействия

- **Главная страница** (`/`) – отображает таблицу со всеми активными играми.
- **Добавление** – форма внизу страницы, после отправки редирект на `/`.
- **Удаление** – кнопка "Удалить" (логическое удаление, редирект на `/`).
- **Восстановление** – кнопка "Восстановить" (удаляет флаг deleted, редирект на `/`).
- **Управление издателями** (`/publishers`) – отображает таблицу издателей, позволяет добавлять новых, удалять и восстанавливать.

---

## Дополнительная информация

- Проект собран на **Gradle Kotlin DSL**.
- Для работы необходима **база PostgreSQL**, запускаемая через `docker-compose.yml`.
- Все сообщения об ошибках – на русском языке.
