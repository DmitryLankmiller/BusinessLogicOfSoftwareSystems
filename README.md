# BusinessLogicOfSoftwareSystems

## Что изменено

- Spring Boot понижен до ветки `3.5.x`.
- Приложение собирается как executable WAR: его можно запускать через `java -jar` и деплоить в WildFly.
- Добавлен `ServletInitializer` для внешнего servlet container.
- Добавлен dev-сервис `wildfly` в `docker-compose.yml`. Это отдельная среда для ручного деплоя WAR, основной сервис приложения остается `app`.
- JWT теперь содержит `id`, `login`, `email`, `role`; `Authentication` восстанавливается из токена без похода в БД на каждый запрос.
- Проверка пароля остается единственной: `DaoAuthenticationProvider` + `BCryptPasswordEncoder`.
- Данные платежей вынесены во вторую логическую БД `lab_payments`.
- Основная БД и платежная БД подключены как два XA datasource через Narayana JTA. Операции создания `Booking` и `PaymentConfirmation` выполняются в одной JTA-транзакции с двумя XA-ресурсами.
- Внешние API-вызовы платежей и отправка писем вынесены за границы транзакций.

## Docker Compose

Запуск всей среды:

```bash
docker compose up --build
```

По умолчанию используются значения:

```properties
DB_USER=postgres
DB_PASSWORD=postgres
DB_DATABASE_NAME=lab
DB_PAYMENT_DATABASE_NAME=lab_payments
DB_PORT=5432
```

Можно переопределить их через `.env`.

После запуска доступны:

- основное приложение: `http://localhost:8080/api`
- dev WildFly: `http://localhost:8081/api`
- WildFly management port: `http://localhost:9990`
- PostgreSQL: `localhost:5432`

`db/init.sql` создает основную БД `lab` и дополнительную логическую БД `lab_payments`. В основной БД лежат пользователи, жилье, заявки и бронирования. В платежной БД лежат `payment_data`, `yookassa_payment_data`, `payment_confirmation`.

## Локальный DEV без Docker-приложения

Поднять только БД и WildFly:

```bash
docker compose up -d db wildfly
```

Собрать WAR:

```bash
./gradlew bootWar
```

Собрать WAR и сразу скопировать его в директорию деплоя WildFly:

```bash
./gradlew assembleAndDeployWildfly
```

Файл будет скопирован в:

```text
wildfly/deployments/lab.war
```

Эта директория примонтирована в контейнер WildFly как:

```text
/opt/jboss/wildfly/standalone/deployments
```

WildFly подхватит новый deployment автоматически. Благодаря `src/main/webapp/WEB-INF/jboss-web.xml` context root установлен в `/api`, поэтому API в WildFly доступен по тому же пути:

```text
http://localhost:8081/api
```

## Запуск приложения локально

Если PostgreSQL поднят через compose:

```bash
docker compose up -d db
./gradlew bootRun
```

Локальные datasource по умолчанию:

```properties
app.datasource.main.url=jdbc:postgresql://localhost:5432/lab
app.datasource.main.username=postgres
app.datasource.main.password=postgres

app.datasource.payment.url=jdbc:postgresql://localhost:5432/lab_payments
app.datasource.payment.username=postgres
app.datasource.payment.password=postgres
```

## Проверка 2PC

В `BookingOrchestrationService.resolveBookingRequest(..., confirm=true, ...)` в одной JTA-транзакции сохраняются:

- `booking` в основной БД `lab`;
- `payment_confirmation` в платежной БД `lab_payments`.

Обе БД подключены через `PGXADataSource`, обернуты Spring Boot Narayana `XADataSourceWrapper`, поэтому коммит идет через JTA transaction manager.

Внешний capture платежа вызывается после коммита БД-транзакции. Если capture падает, запись бронирования и подтверждение платежа уже не откатываются внешним API-вызовом; клиент получает уведомление об ошибке capture.
