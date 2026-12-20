### 0) Запуск

Версия Java: 25.

Сборка с тестами и чекстайлом: .\gradlew.bat :kpo_dz_4:check (Windows) ./gradlew :kpo_dz_4:check (Linux / macOS)

Сборка конкретного сервиса:
- .\gradlew.bat :kpo_dz_4:gateway:check (Windows) ./gradlew :kpo_dz_4:gateway:check (Linux / macOS)
- .\gradlew.bat :kpo_dz_4:orders-service:check (Windows) ./gradlew :kpo_dz_4:orders-service:check (Linux / macOS)
- .\gradlew.bat :kpo_dz_4:payments-service:check (Windows) ./gradlew :kpo_dz_4:payments-service:check (Linux / macOS)

Тесты и покрытие:
- Для всех сервисов сразу: .\gradlew.bat :kpo_dz_4:check (Windows) ./gradlew :kpo_dz_4:check (Linux / macOS)
- Для конкретного сервиса: .\gradlew.bat :kpo_dz_4:gateway:test (Windows) ./gradlew :kpo_dz_4:gateway:test (Linux / macOS) (для остальных сервисов аналогично, но подставляем вместо gateway либо orders-service, либо payments-service)

Отчёты с покрытием лежат соответственно в:
- kpo_dz_4\gateway\build\reports\jacoco\test\html\index.html
- kpo_dz_4\orders-service\build\reports\jacoco\test\html\index.html
- kpo_dz_4\payments-service\build\reports\jacoco\test\html\index.html

JAR:
Сборка: .\gradlew.bat :kpo_dz_4:gateway:bootJar (Windows) ./gradlew :kpo_dz_4:gateway:bootJar (Linux / macOS) (аналогично для orders-service и payments-service)

Результаты лежат соответственно в kpo_dz_4/gateway/build/libs/gateway.jar, kpo_dz_4/orders-service/build/libs/orders-service.jar, kpo_dz_4/payments-service/build/libs/payments-service.jar.

Запуск JAR: java -jar kpo_dz_4/gateway/build/libs/gateway.jar (аналогично для orders-service и payments-service)

Примечание: перед запуском JAR нужно поднять инфраструктуру (Kafka, Kafka UI и две БД), написав в терминале:
`cd kpo_dz_4`
`docker compose up -d kafka kafka-ui orders-db payments-db`
После этого нужно запустить три JAR (в любом порядке, но в отдельных терминалах). По умолчанию сервисы подключаются к Kafka на localhost:29092, к БД на localhost:5435 (orders) и localhost:5436 (payments), а Gateway обращается к Payments на localhost:8083 и к Orders на localhost:8084. Одновременно с этим запускать docker compose up (с сервисами) нельзя, т. к. заняты те же порты.

Запуск с докером:
1. cd kpo_dz_4
2. docker compose up -d --build (первая сборка долгая, после запуска сервисам нужно 30–60 секунд, проверить состояние: docker compose ps)
3. Адреса: Gateway - http://localhost:8080, Payments - http://localhost:8083, Orders - http://localhost:8084, Kafka UI - http://localhost:8090. Для просмотра БД в DBeaver: localhost:5435 (orders, пользователь/пароль/база: orders) и localhost:5436 (payments, пользователь/пароль/база: payments).
4. Для постмэна нужно использовать коллекцию postman/postman_collection.json (папки 1-4 запускаются через Runner, а папка 5 требует ручной остановки и запуска сервисов командами docker compose stop / start).

### 1) Описание сценария взаимодействия

Пользователь работает через API Gateway, который направляет запросы в нужный сервис (/accounts/** в Payments, /orders/** в Orders). Пользователь определяется заголовком X-User-Id.

Сценарий создания заказа:

1. Пользователь отправляет POST /orders. Orders Service в одной транзакции сохраняет заказ со статусом NEW и пишет сообщение в таблицу outbox. Клиент сразу получает ответ с заказом.
2. Orders читает outbox и отправляет сообщение в топик Kafka payment.requests (ключ - id заказа). После подтверждения от Kafka сообщение отмечается как отправленное.
3. Payments Service получает сообщение и сохраняет его в таблицу inbox. Если такой заказ уже есть, сообщение считается дубликатом и пропускается.
4. Inbox в одной транзакции отмечает сообщение как обработанное, списывает деньги со счёта (если это возможно) и записывает результат в outbox Payments. Если счёта нет или не хватает средств, то оплата не проходит.
5. Payments отправляет результат в топик payment.results. Orders Service получает его и изменяет статус заказа: FINISHED при успешной оплате и CANCELLED при неуспешной (причины: ACCOUNT_NOT_FOUND, INSUFFICIENT_FUNDS).

Оплата выполняется асинхронно, поэтому статус заказа сначала NEW и меняется через примерно 2 секунды. Чтобы посмотреть статус можно сделать GET /orders/{id}.

### 2) Описание паттернов обеспечения отказоустойчивости при асинхронном взаимодействии

Transactional Outbox (Orders и Payments): заказ и сообщение для Kafka сохраняются в одной транзакции БД. Сообщение не потеряется, даже если Kafka недоступна, т. к. оно лежит в outbox и в случае, если Kafka недоступна, будет отправлено позже.

Transactional Inbox (Payments): сообщение на входе сначала сохраняется в inbox с ключом order_id. Повторная доставка одного и того же сообщения игнорируется, поэтому один заказ не будет оплачен дважды.

At-least-once доставка и идемпотентность обеспечивают эффективно exactly-once: Kafka и Outbox гарантируют доставку at-least-once, а Inbox убирает дубликаты, поэтому в итоге деньги списываются ровно один раз.

Атомарное списание: баланс меняется одним запросом UPDATE accounts SET balance = balance - :amount WHERE user_id = :id AND balance >= :amount. Параллельные списания не могут сделать баланс отрицательным, стоит ограничение CHECK (balance >= 0).

Идемпотентное обновление статуса в Orders: статус меняется только у заказа в статусе NEW, поэтому повторный результат оплаты ничего не сломает.

Откат при сбое: если Payments упал посреди обработки, то транзакция откатывается назад, сообщение остаётся необработанным и будет обработано заново. Если Orders или Payments был выключен, Kafka хранит сообщения, а consumer group продолжает с последнего подтверждённого места. 

Gateway: если сервис недоступен, Gateway возвращает ошибку 503 SERVICE_UNAVAILABLE, а работающий сервис продолжает отвечать.

### 3) Архитектура

Система состоит из трёх сервисов и брокера сообщений. Каждый сервис работает независимо и имеет собственную базу данных PostgreSQL.

API Gateway (порт 8080): единая точка входа. Она маршрутизирует запросы: отправляет пути /accounts/** в Payments Service, а пути /orders/** - в Orders Service. Бизнес-логики в нём нет.

Orders Service (порт 8084): создаёт заказы, показывает список заказов и статус заказа. Использует Transactional Outbox для отправки запросов на оплату.

Payments Service (порт 8083): создаёт счета, пополняет их, показывает баланс и списывает деньги за заказы. Использует Transactional Inbox для приёма запросов на оплату и Transactional Outbox для отправки результатов.

Kafka: брокер, через который сервисы общаются асинхронно. Здесь два топика: payment.requests (Orders -> Payments) и payment.results (Payments -> Orders).

Сервисы напрямую друг друга не вызывают, заказ и оплата связаны только сообщениями в Kafka.

### 4) API

Во всех запросах нужен заголовок X-User-Id, все запросы отправляются через Gateway (http://localhost:8080).

- POST /accounts: создать счёт пользователя.
- POST /accounts/deposit: пополнить счёт (в body - сумма пополнения).
- GET /accounts/balance: посмотреть баланс.
- POST /orders: создать заказ (в body - сумма и описание), возвращается заказ со статусом NEW, оплата идёт асинхронно.
- GET /orders: список заказов пользователя.
- GET /orders/{id}: статус конкретного заказа. 

Ошибки возвращаются в формате {code, message, timestamp}. Коды ошибок: VALIDATION_ERROR и INVALID_REQUEST (400), ACCOUNT_NOT_FOUND и ORDER_NOT_FOUND (404), ACCOUNT_ALREADY_EXISTS (409), SERVICE_UNAVAILABLE (503, если нужный сервис недоступен).

