# Hotel Management API

RESTful API приложение для работы с отелями, разработанное с использованием Spring Boot.

## Технологии

- **Java 21**
- **Maven** - сборка проекта
- **Spring Boot 3.2.2** - основной фреймворк
- **Spring Data JPA** - работа с базой данных
- **H2 Database** - встроенная база данных
- **Liquibase** - управление миграциями БД
- **Swagger/OpenAPI** - документация API
- **Lombok** - уменьшение boilerplate кода
- **JUnit 5 & Mockito** - тестирование

## Требования

- Java 21
- Maven 3.6+

## Запуск приложения

### Из командной строки

```bash
mvn spring-boot:run
```

### Используя Maven wrapper

```bash
./mvnw spring-boot:run
```

Приложение будет доступно на порту **8092**: `http://localhost:8092`

## API Endpoints

Все endpoints имеют общий префикс `/property-view`

### 1. Получение списка всех отелей

**GET** `/property-view/hotels`

Возвращает список всех отелей с краткой информацией.

**Пример ответа:**
```json
[
  {
    "id": 1,
    "name": "DoubleTree by Hilton Minsk",
    "description": "The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms...",
    "address": "9 Pobediteley Avenue, Minsk, 220004, Belarus",
    "phone": "+375 17 309-80-00"
  }
]
```

### 2. Получение информации об отеле

**GET** `/property-view/hotels/{id}`

Возвращает расширенную информацию по конкретному отелю.

**Пример ответа:**
```json
{
  "id": 1,
  "name": "DoubleTree by Hilton Minsk",
  "description": "The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms...",
  "brand": "Hilton",
  "address": {
    "houseNumber": 9,
    "street": "Pobediteley Avenue",
    "city": "Minsk",
    "country": "Belarus",
    "postCode": "220004"
  },
  "contacts": {
    "phone": "+375 17 309-80-00",
    "email": "doubletreeminsk.info@hilton.com"
  },
  "arrivalTime": {
    "checkIn": "14:00",
    "checkOut": "12:00"
  },
  "amenities": [
    "Free parking",
    "Free WiFi",
    "Non-smoking rooms",
    "Concierge",
    "On-site restaurant",
    "Fitness center",
    "Pet-friendly rooms",
    "Room service",
    "Business center",
    "Meeting rooms"
  ]
}
```

### 3. Поиск отелей

**GET** `/property-view/search`

Поиск отелей по параметрам: `name`, `brand`, `city`, `country`, `amenities`

**Примеры запросов:**
- `/property-view/search?city=minsk`
- `/property-view/search?brand=hilton`
- `/property-view/search?amenities=Free WiFi&amenities=Pool`

**Ответ:** аналогичен GET `/property-view/hotels`

### 4. Создание нового отеля

**POST** `/property-view/hotels`

**Пример запроса:**
```json
{
  "name": "DoubleTree by Hilton Minsk",
  "description": "The DoubleTree by Hilton Hotel Minsk offers 193 luxurious rooms...",
  "brand": "Hilton",
  "address": {
    "houseNumber": 9,
    "street": "Pobediteley Avenue",
    "city": "Minsk",
    "country": "Belarus",
    "postCode": "220004"
  },
  "contacts": {
    "phone": "+375 17 309-80-00",
    "email": "doubletreeminsk.info@hilton.com"
  },
  "arrivalTime": {
    "checkIn": "14:00",
    "checkOut": "12:00"
  }
}
```

**Ответ:** краткая информация о созданном отеле (аналогично GET `/property-view/hotels`)

### 5. Добавление удобств к отелю

**POST** `/property-view/hotels/{id}/amenities`

**Пример запроса:**
```json
[
  "Free parking",
  "Free WiFi",
  "Non-smoking rooms",
  "Concierge",
  "On-site restaurant",
  "Fitness center",
  "Pet-friendly rooms",
  "Room service",
  "Business center",
  "Meeting rooms"
]
```

**Ответ:** HTTP 204 No Content

### 6. Получение гистограммы

**GET** `/property-view/histogram/{param}`

Параметры: `brand`, `city`, `country`, `amenities`

**Примеры:**
- `/property-view/histogram/city`
- `/property-view/histogram/brand`
- `/property-view/histogram/amenities`

**Пример ответа для** `/property-view/histogram/city`:
```json
{
  "Minsk": 1,
  "Moscow": 2,
  "Mogilev": 1
}
```

## Swagger Documentation

После запуска приложения, Swagger UI доступен по адресу:
- **Swagger UI:** `http://localhost:8092/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8092/api-docs`

## H2 Console

H2 консоль доступна по адресу: `http://localhost:8092/h2-console`

Параметры подключения:
- **JDBC URL:** `jdbc:h2:mem:hoteldb`
- **Username:** `sa`
- **Password:** (пустой)

## Архитектура проекта

Проект следует многослойной архитектуре:

```
com.hotel.api/
├── controller/       # REST контроллеры
├── service/          # Бизнес-логика
├── repository/       # Слой доступа к данным
├── entity/           # JPA сущности
├── dto/              # Data Transfer Objects
├── mapper/           # Преобразование Entity <-> DTO
├── exception/        # Обработка исключений
└── config/           # Конфигурация приложения
```

## Паттерны проектирования

- **DTO Pattern** - для передачи данных между слоями
- **Repository Pattern** - для абстракции работы с БД
- **Service Layer Pattern** - для бизнес-логики
- **Specification Pattern** - для динамических запросов
- **Builder Pattern** - для создания объектов (Lombok)
- **Dependency Injection** - через Spring

## Переключение базы данных

Приложение легко переключается на другую СУБД. Для этого:

### PostgreSQL

1. Добавьте зависимость в `pom.xml`:
```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

2. Измените `application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/hoteldb
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

### MySQL

1. Добавьте зависимость в `pom.xml`:
```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

2. Измените `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/hoteldb
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
```

## Тестирование

Запуск тестов:

```bash
mvn test
```

Проект включает:
- **Unit тесты** для сервисного слоя
- **Integration тесты** для контроллеров

## База данных

При запуске приложения Liquibase автоматически:
1. Создает таблицы `hotels` и `hotel_amenities`
2. Добавляет тестовые данные

## Структура базы данных

### Таблица hotels
- id (BIGINT, PK)
- name (VARCHAR)
- description (VARCHAR)
- brand (VARCHAR)
- house_number (INT)
- street (VARCHAR)
- city (VARCHAR)
- country (VARCHAR)
- post_code (VARCHAR)
- phone (VARCHAR)
- email (VARCHAR)
- check_in (VARCHAR)
- check_out (VARCHAR)

### Таблица hotel_amenities
- hotel_id (BIGINT, FK)
- amenity (VARCHAR)

## Валидация

API выполняет валидацию входящих данных:
- Обязательные поля (name, brand, address, contacts, arrivalTime)
- Формат email
- Корректность структуры данных

## Обработка ошибок

API возвращает структурированные ответы об ошибках:

**404 Not Found:**
```json
{
  "timestamp": "2026-02-16T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Hotel not found with id: 999"
}
```

**400 Bad Request:**
```json
{
  "timestamp": "2026-02-16T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "errors": {
    "name": "Name is required",
    "email": "Email should be valid"
  }
}