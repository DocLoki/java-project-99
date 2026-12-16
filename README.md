# Менеджер задач (Java)

[![hexlet-check](https://github.com/DocLoki/java-project-99/actions/workflows/hexlet-check.yml/badge.svg)](https://github.com/DocLoki/java-project-99/actions)

[![Build](https://github.com/DocLoki/java-project-99/actions/workflows/build.yml/badge.svg)](https://github.com/DocLoki/java-project-99/actions/workflows/build.yml)

Менеджер задач — веб-приложение для управления задачами. Пользователи могут создавать и редактировать задачи, назначать исполнителей, выбирать статусы и метки. Приложение предоставляет REST API с JWT-аутентификацией и документацией Swagger/OpenAPI.

Учебный проект Хекслета: https://ru.hexlet.io/programs/java
Как это должно работать: https://files.hexlet.app/a/xg6yxv

## Стек

-Java 21

-Spring Boot

-Spring Data JPA

-Spring Security

-JWT

-PostgreSQL

-H2

-React Admin

-Swagger / OpenAPI

-Sentry

-Gradle


## Установка

### Требования

-Java 21

-Git

### Клонирование репозитория
```bash
git clone https://github.com/DocLoki/java-project-99.git
cd java-project-99
```

### Сборка и проверка проекта

Linux / macOS:
```bash
./gradlew clean check
```

Windows PowerShell:
```bash
.\gradlew.bat clean check
```

### Запуск приложения

Linux / macOS:
```bash
./gradlew bootRun
```

Windows PowerShell:
```bash
.\gradlew.bat bootRun
```

Локально приложение использует профиль dev и базу данных H2.

## Переменные окружения

Для production необходимо настроить следующие переменные окружения:

-SPRING_PROFILES_ACTIVE — профиль приложения (prod).

-DATABASE_URL — JDBC URL базы данных PostgreSQL.

-DATABASE_USERNAME — имя пользователя базы данных.

-DATABASE_PASSWORD — пароль базы данных.

-JWT_SECRET — секретный ключ для подписи JWT.

-SENTRY_DSN — DSN проекта Sentry.

-SENTRY_AUTH_TOKEN — токен Sentry для загрузки исходного кода и контекста ошибок при сборке.

Секретные значения не хранятся в репозитории. Их необходимо задавать через переменные окружения.

## Использование

### Веб-приложение

После локального запуска приложение доступно по адресу:

http://localhost:8080/

### API и документация

Интерактивная документация Swagger UI:

http://localhost:8080/swagger-ui.html

### Основные API-ресурсы:

/api/login — аутентификация и получение JWT.

/api/users — управление пользователями.

/api/task_statuses — управление статусами задач.

/api/tasks — управление задачами.

/api/labels — управление метками.

Для доступа к защищённым API-методам необходимо передавать JWT в заголовке Authorization: Bearer <token>.

### Деплой

Приложение доступно на платформе Render:

https://java-project-99-s3pd.onrender.com/

Проверка доступности приложения:

https://java-project-99-s3pd.onrender.com/welcome

Swagger UI:

https://java-project-99-s3pd.onrender.com/swagger-ui.html

В production используется PostgreSQL. Для мониторинга ошибок подключён Sentry.



---

<details>
<summary>Автоматические тесты Хекслета</summary>

Тесты запускаются на каждый коммит. За запуск отвечает файл `.github/workflows/hexlet-check.yml` — не удаляйте и не переименовывайте ни его, ни репозиторий.

</details>

## О Хекслете

[Хекслет](https://ru.hexlet.io/) — школа программирования: авторские программы обучения с практикой, поддержкой наставников и реальными проектами, которые остаются в резюме. Этот репозиторий — один из таких проектов.
