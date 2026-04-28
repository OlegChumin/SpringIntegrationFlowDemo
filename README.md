# Spring Integration Flow Demo

Учебный multi-module проект про `Spring Integration` и `IntegrationFlow` для разработчика, который знает `Spring` и `Spring Boot`, но еще не работал с message-driven интеграцией.

В проекте специально показан путь:

1. сначала локальные flow без сетевого шума;
2. потом message-based patterns;
3. потом orchestration нескольких сервисов;
4. потом async уведомления через RabbitMQ;
5. потом ошибки, retry-мышление и compensation flow.

## Что это за проект

Цель проекта не просто "поднять еще несколько сервисов", а объяснить:

- что такое `Spring Integration`;
- зачем нужен `IntegrationFlow`;
- как мыслить сообщениями, а не только вызовами методов;
- как один бизнес-процесс раскладывается на цепочку интеграционных шагов;
- где это полезно;
- где это уже лишняя сложность.

Весь JavaDoc в коде написан на русском.  
Логи в приложениях намеренно на английском.

## Версии

- `Java 21`
- `Gradle 8.14.4`
- `Spring Boot 4.0.5`
- `Spring Integration 7.0.4`
- `JaCoCo 0.8.14`

Порогов по покрытию нет.  
Отчеты JaCoCo генерируются для каждого модуля и для всего проекта.

## Что такое Spring Integration простыми словами

Если очень грубо, то `Spring Integration` это фреймворк для реализации интеграционных паттернов уровня приложения.

Обычный Spring-разработчик часто мыслит так:

- пришел HTTP-запрос;
- контроллер вызвал сервис;
- сервис вызвал репозиторий или другой HTTP-клиент;
- вернул ответ.

`Spring Integration` предлагает другой взгляд:

- есть **сообщение**;
- сообщение идет по **каналу**;
- на каждом шаге с ним что-то происходит;
- шаги можно явно собирать в **pipeline**;
- pipeline можно ветвить, фильтровать, обогащать, дробить, собирать обратно, отправлять во внешние системы и отдельно обрабатывать ошибки.

То есть вместо "кучи кода внутри одного сервиса" ты получаешь явную схему процесса.

## Ключевая идея

Главная единица работы здесь не `DTO` и не `HTTP request`, а:

- `Message`

У сообщения есть:

- `payload` — полезные данные;
- `headers` — метаданные.

Пример мысли:

- в `payload` лежит заказ;
- в `headers` лежит `correlationId`, `orderId`, технические флаги, trace-данные.

Именно поэтому `Spring Integration` хорошо подходит там, где нужно не просто "вызвать метод", а **управлять маршрутом прохождения данных**.

## Базовые термины

### 1. Message

Объект вида:

- `payload`
- `headers`

Пример:

- `payload = CreateOrderRequest`
- `headers = correlationId, orderId, sequenceNumber`

### 2. Channel

Канал — это труба, по которой передается сообщение.

Частые варианты:

- `DirectChannel` — синхронная передача в том же потоке;
- `QueueChannel` — очередь в памяти;
- `PublishSubscribeChannel` — рассылка копий сообщения нескольким подписчикам.

### 3. Endpoint

Endpoint — это шаг обработки.

Например:

- transformer;
- filter;
- router;
- service activator;
- splitter;
- aggregator.

### 4. IntegrationFlow

`IntegrationFlow` — это Java DSL, которой ты описываешь pipeline.

Примерно так:

```java
IntegrationFlow.from("inputChannel")
    .transform(...)
    .filter(...)
    .handle(...)
    .get();
```

### 5. Gateway

Gateway — удобный вход в flow.

Для вызывающего кода это выглядит как обычный метод, но внутри создается сообщение и уходит в messaging pipeline.

### 6. Adapter / Gateway к внешнему миру

Через них flow общается с:

- HTTP;
- RabbitMQ;
- Kafka;
- JDBC;
- files;
- mail;
- FTP/SFTP;
- WebSocket и так далее.

## Какие задачи решает Spring Integration

### 1. Явная оркестрация процесса

Когда бизнес-процесс состоит из шагов:

- проверить;
- преобразовать;
- вызвать внешний сервис;
- разветвить;
- объединить;
- обработать ошибку.

### 2. Разделение интеграционной логики и бизнес-логики

Без SI часто получается так:

- сервис на 300 строк;
- внутри `if`, `try/catch`, `restTemplate`, ручная маршрутизация;
- непонятно, где сам процесс, а где детали транспорта.

С SI маршрут становится отдельной сущностью.

### 3. Повторяемые EIP-паттерны

`Spring Integration` реализует EIP: Enterprise Integration Patterns.

То есть ты не изобретаешь каждый раз самодельные:

- fan-out;
- fan-in;
- request-reply;
- publish-subscribe;
- retry flow;
- error channel;
- compensation branch.

### 4. Гибкость в смене транспорта

Сегодня шаг у тебя синхронный через HTTP.  
Завтра — асинхронный через RabbitMQ.  
Если процесс уже выражен как messaging pipeline, менять его проще.

## Когда Spring Integration особенно полезен

- есть несколько внешних систем;
- есть сложный маршрут обработки;
- нужны ветвления и отдельные error-ветки;
- есть request-reply поверх messaging;
- есть split/aggregate сценарии;
- нужно явно работать с headers и correlation;
- нужно разнести sync и async части процесса.

## Когда это будет overengineering

Если у тебя:

- один контроллер;
- один сервис;
- один репозиторий;
- нулевая интеграционная сложность;
- никаких очередей, маршрутизации, веток, fan-out/fan-in,

то `Spring Integration` часто только утяжелит код.

То есть вопрос не "можно ли это сделать через Integration Flow", а:

- "есть ли тут интеграционная сложность, ради которой это оправдано?"

## Структура проекта

```text
SpringIntegrationFlowDemo
├─ libs
│  └─ common-contracts
├─ apps
│  ├─ demo-basic-flow
│  ├─ demo-patterns
│  ├─ order-orchestrator
│  ├─ inventory-service
│  ├─ payment-service
│  ├─ shipping-service
│  └─ notification-service
└─ docker-compose.yml
```

## Диаграммы

Диаграммы хранятся в `src/main/resources/diagrams` у соответствующих приложений.  
Это обычные `PlantUML` файлы, их удобно открывать прямо из IDE.

- [Общая диаграмма всей системы](apps/order-orchestrator/src/main/resources/diagrams/order-processing-system-overview.puml)
- [Admin Server](apps/admin-server/src/main/resources/diagrams/admin-server-overview.puml)
- [Demo Basic Flow](apps/demo-basic-flow/src/main/resources/diagrams/demo-basic-flow-overview.puml)
- [Demo Patterns](apps/demo-patterns/src/main/resources/diagrams/demo-patterns-overview.puml)
- [Order Orchestrator](apps/order-orchestrator/src/main/resources/diagrams/order-orchestrator-overview.puml)
- [Inventory Service](apps/inventory-service/src/main/resources/diagrams/inventory-service-overview.puml)
- [Payment Service](apps/payment-service/src/main/resources/diagrams/payment-service-overview.puml)
- [Shipping Service](apps/shipping-service/src/main/resources/diagrams/shipping-service-overview.puml)
- [Notification Service](apps/notification-service/src/main/resources/diagrams/notification-service-overview.puml)

## Что показывает каждый модуль

### `apps/admin-server`

Служебный модуль наблюдаемости.

Диаграмма:

- [admin-server-overview.puml](apps/admin-server/src/main/resources/diagrams/admin-server-overview.puml)

Что делает:

- поднимает `Spring Boot Admin Server`;
- собирает данные со всех учебных приложений как с `Admin Client`;
- показывает health, metrics, mappings, env, loggers и другие actuator-разделы;
- дает единое место, где видно, что именно живо, а что сломано;
- полезен в учебном проекте как точка наблюдения за распределенным сценарием.

На уровне архитектуры этот модуль не участвует в бизнес-потоке заказа.  
Его роль другая: он помогает видеть состояние всех остальных приложений в одном UI.

### `libs/common-contracts`

Общие DTO и транспортные контракты:

- запросы заказа;
- ответы инвентаря;
- ответы оплаты;
- ответы доставки;
- события уведомлений;
- RabbitMQ topology constants.

Это важно, потому что интеграция — это не только код, но и **договоренности между приложениями**.

### `apps/demo-basic-flow`

Самый первый модуль.

Диаграмма:

- [demo-basic-flow-overview.puml](apps/demo-basic-flow/src/main/resources/diagrams/demo-basic-flow-overview.puml)

Показывает:

- `gateway`
- `channel`
- `transformer`
- `filter`
- `service activator`
- `router`
- `errorChannel`

Идея:

- HTTP вызывает контроллер;
- контроллер вызывает `MessagingGateway`;
- request превращается во внутреннюю команду;
- filter либо пропускает, либо режет;
- router уводит в `express` или `standard`;
- исключения преобразуются в нормальный ответ через `errorChannel`.

Это модуль, с которого надо начинать чтение проекта.

Что делает подробнее:

- принимает обычный HTTP-запрос через контроллер;
- переводит его в messaging-модель через `MessagingGateway`;
- создает `Message`, где можно отделить `payload` от `headers`;
- преобразует внешний request во внутреннюю команду;
- проверяет, можно ли продолжать обработку;
- маршрутизирует заказ в разные ветки по приоритету;
- возвращает управляемую ошибку через `errorChannel`, если трансформация или валидация ломаются.

Это самый важный учебный модуль для первого знакомства, потому что он показывает базовую механику `IntegrationFlow` без HTTP outbound, брокеров и оркестрации нескольких сервисов.

### `apps/demo-patterns`

Показывает уже более интересные паттерны:

Диаграмма:

- [demo-patterns-overview.puml](apps/demo-patterns/src/main/resources/diagrams/demo-patterns-overview.puml)

- `HTTP inbound gateway`
- `splitter`
- "обогащение" сообщения каталожными данными
- `publish-subscribe`
- `wireTap`
- `aggregator`
- `errorChannel`

Сценарий:

- приходит запрос на расчет quote;
- сообщение получает headers;
- копия уходит в audit;
- список items дробится на отдельные сообщения;
- каждая позиция обогащается данными каталога;
- считается line total;
- aggregator собирает все обратно.

Очень важный учебный нюанс из этого модуля:

- стандартный интеграционный `correlationId` лучше не путать со своим бизнесовым correlation id;
- в этом проекте для учебной трассировки используется отдельный header.

Что делает подробнее:

- принимает запрос на расчет коммерческого предложения;
- сразу делает `wireTap`, чтобы копия сообщения ушла в аудит отдельно от основного потока;
- разбивает список товаров через `splitter` на отдельные item-level сообщения;
- обогащает каждый item данными каталога;
- считает стоимость строки независимо для каждой позиции;
- собирает все строки назад в единый `QuoteResponse` через `aggregator`;
- показывает, как ошибки внутри enrichment или pricing переводятся в понятный ответ.

Именно здесь лучше всего видно, зачем нужны `splitter` и `aggregator`: без них такой fan-out/fan-in сценарий обычно быстро превращается в ручной и запутанный код.

### `apps/order-orchestrator`

Главный модуль проекта.

Диаграммы:

- [order-orchestrator-overview.puml](apps/order-orchestrator/src/main/resources/diagrams/order-orchestrator-overview.puml)
- [order-processing-system-overview.puml](apps/order-orchestrator/src/main/resources/diagrams/order-processing-system-overview.puml)

Показывает:

- `HTTP inbound gateway`
- `HTTP outbound gateway`
- `splitter`
- `aggregator`
- headers и process context
- orchestration нескольких сервисов
- request-reply
- compensation flow
- RabbitMQ outbound через Spring Integration

Что делает подробнее:

- принимает `POST /orders` через `HTTP inbound gateway`;
- создает `OrderProcessContext`, в котором живет весь жизненный цикл заказа;
- валидирует входной запрос и добавляет технические headers для дальнейшего маршрута;
- пишет аудит процесса отдельно от бизнес-обработки;
- разбивает заказ на item-level запросы резервирования;
- синхронно ходит в `inventory-service` и ждет ответов по каждой позиции;
- агрегирует ответы резерва обратно в единый контекст;
- принимает решение, можно ли продолжать к оплате;
- вызывает `payment-service` для `charge`, а при проблемах позже и для `refund`;
- вызывает `shipping-service` для создания отправления;
- строит отдельные ветки компенсации для `payment failed` и `shipping failed`;
- публикует итоговое событие в RabbitMQ, не смешивая уведомления с главным HTTP reply;
- возвращает клиенту финальный HTTP-ответ уже после завершения sync-части процесса.

Это модуль, где становится видно, что `IntegrationFlow` полезен не для "еще одного REST API", а именно для явного моделирования процесса с ветвлением, fan-out/fan-in и компенсациями.

### `apps/inventory-service`

Показывает:

Диаграмма:

- [inventory-service-overview.puml](apps/inventory-service/src/main/resources/diagrams/inventory-service-overview.puml)

- HTTP inbound flow;
- резервирование товара;
- release резервов при компенсации.

Что делает подробнее:

- принимает команды резервирования от оркестратора;
- проверяет, можно ли зарезервировать конкретный `sku`;
- возвращает ответ по каждой позиции, чтобы оркестратор позже мог агрегировать их обратно;
- хранит in-memory состояние активных резервов;
- принимает команду release, если оркестратор запускает компенсацию;
- отдает текущее состояние резервов через отдельный REST endpoint для ручной проверки.

Этот сервис нужен для демонстрации того, что downstream-сервис тоже может быть выражен как integration flow, а не только как обычный MVC controller.

### `apps/payment-service`

Показывает:

Диаграмма:

- [payment-service-overview.puml](apps/payment-service/src/main/resources/diagrams/payment-service-overview.puml)

- HTTP inbound flow;
- charge;
- refund.

Что делает подробнее:

- принимает команду списания денег;
- имитирует успешную оплату или бизнесовый отказ в зависимости от входных данных;
- возвращает ответ в request-reply стиле обратно оркестратору;
- принимает отдельную команду на `refund`, когда доставка не смогла завершиться;
- позволяет увидеть разницу между "основным шагом процесса" и "компенсационным шагом".

Этот сервис важен для объяснения, что в orchestration почти всегда есть операции, которые потом приходится откатывать отдельной командой.

### `apps/shipping-service`

Показывает:

Диаграмма:

- [shipping-service-overview.puml](apps/shipping-service/src/main/resources/diagrams/shipping-service-overview.puml)

- HTTP inbound flow;
- успех создания shipment;
- бизнес-ошибку доставки для ветки компенсации.

Что делает подробнее:

- принимает запрос на создание отправления;
- моделирует нормальный happy path для доставки;
- моделирует осмысленную бизнес-ошибку, а не технический crash;
- отдает ответ оркестратору, по которому тот понимает, надо ли запускать refund и release;
- помогает увидеть, что ошибка интеграционного процесса не всегда равна исключению или `500`.

Этот сервис нужен именно для демонстрации компенсации после уже успешной оплаты.

### `apps/notification-service`

Показывает:

Диаграмма:

- [notification-service-overview.puml](apps/notification-service/src/main/resources/diagrams/notification-service-overview.puml)

- RabbitMQ inbound flow через Spring Integration;
- получение событий от orchestrator;
- in-memory хранение уведомлений;
- REST endpoint для ручной проверки.

Что делает подробнее:

- подписывается на RabbitMQ очередь через `AMQP inbound adapter`;
- получает итоговые события по заказам асинхронно от оркестратора;
- сохраняет уведомления в in-memory store;
- отдает список уведомлений через REST endpoint;
- показывает, как side effect можно вынести из главного HTTP-потока и сделать его независимым по времени.

Этот модуль особенно полезен для понимания разницы между sync orchestration и async event delivery.

## Учебный маршрут: как изучать проект

Вот правильный порядок.

### Шаг 1. `demo-basic-flow`

Сначала надо понять саму механику.

Смотреть:

- `BasicOrderGateway`
- `BasicFlowConfiguration`
- `BasicOrderTransformer`
- `BasicOrderValidationService`
- `BasicOrderRoutingService`
- `BasicOrderErrorService`

Что понять:

- как обычный Java-метод превращается во вход в flow;
- почему channel — это отдельное понятие;
- зачем transformer отделен от handler;
- что такое filter как бизнес-ворота;
- как router выбирает ветку;
- как `errorChannel` делает error-path явным.

### Шаг 2. `demo-patterns`

Потом надо понять обработку коллекций и ветвлений.

Смотреть:

- `PatternsFlowConfiguration`
- `ProductCatalogService`
- `QuotePricingService`
- `QuoteAggregationService`
- `QuoteAuditTrailService`

Что понять:

- зачем нужен `splitter`;
- как `aggregator` собирает ответы обратно;
- зачем делать audit отдельно через `wireTap`;
- чем `publish-subscribe` отличается от обычной линейной цепочки;
- почему headers важны после split.

### Шаг 3. `order-orchestrator`

Только после этого идти в orchestration.

Смотреть:

- `OrderOrchestratorFlowConfiguration`
- `OrderProcessContext`
- `ReservationAggregationService`
- `PaymentFlowService`
- `ShipmentFlowService`
- `CompensationFlowService`
- `NotificationEventFactory`
- `OrderResponseFactory`

Что понять:

- почему здесь payload уже не входной DTO, а process context;
- как split по item-ам сочетается с aggregate обратно в заказ;
- как делается request-reply поверх нескольких HTTP-вызовов;
- как compensation идет по отдельной ветке;
- почему уведомления вынесены в tap/asynchronous часть.

## Финальный доменный сценарий

Итоговый процесс в `order-orchestrator` такой:

1. клиент шлет `POST /orders`;
2. orchestrator принимает request через `HTTP inbound gateway`;
3. request превращается в `OrderProcessContext`;
4. контекст валидируется;
5. в headers и payload появляются идентификаторы процесса;
6. заказ дробится на `InventoryReservationRequest` по каждой позиции;
7. orchestrator синхронно идет в `inventory-service`;
8. `aggregator` собирает ответы обратно;
9. если все зарезервировано — переход к оплате;
10. если нет — заказ отклоняется;
11. orchestrator идет в `payment-service`;
12. если оплата прошла — переход к доставке;
13. если оплата не прошла — release резервов;
14. orchestrator идет в `shipping-service`;
15. если доставка не создалась — refund + release;
16. при успехе или ошибке отправляется событие в RabbitMQ;
17. `notification-service` читает событие асинхронно.

## Какие DSL-операторы и паттерны здесь реально показаны

Ниже не "все методы всего фреймворка", а именно те строительные блоки, которые реально надо понять в первую очередь.

### `from(...)`

Старт flow.

Используется, когда нужно:

- начать flow из канала;
- начать flow из HTTP inbound gateway;
- начать flow из AMQP inbound adapter.

Примеры в проекте:

- `IntegrationFlow.from("basicOrderInputChannel")`
- `IntegrationFlow.from(Http.inboundGateway("/orders"))`
- `IntegrationFlow.from(Amqp.inboundAdapter(...))`

### `channel(...)`

Явный переход через канал.

Нужен, когда:

- ты хочешь выделить логическую границу в pipeline;
- нужно переиспользовать канал;
- нужно сделать схему flow более читаемой;
- позже возможно заменить тип канала.

### `transform(...)`

Преобразует `payload` из одного вида в другой.

Используется, когда:

- внешний DTO не подходит как внутренняя модель;
- надо нормализовать данные;
- надо подготовить запрос во внешний сервис;
- надо склеить ответ внешнего сервиса обратно в process context.

### `handle(...)`

Вызов business/service logic.

Обычно это место, где:

- вызывается бизнес-сервис;
- рассчитывается значение;
- пишется аудит;
- строится финальный ответ.

### `filter(...)`

Пропускает или отсекает сообщение.

Нужен, когда:

- часть сообщений вообще не должна идти дальше;
- есть быстрые бизнес-проверки;
- надо явно разделить "годные" и "негодные" сообщения.

### `route(...)`

Выбор следующей ветки.

Нужен, когда:

- дальше у процесса несколько возможных продолжений;
- выбор зависит от payload или headers;
- хочется сделать разветвление явным, а не зашить его в `if` внутри сервиса.

### `split(...)`

Разбивает одно сообщение на несколько.

Нужен, когда:

- в одном payload лежит коллекция;
- каждую часть надо обработать отдельно;
- нужен fan-out.

В проекте:

- заказ разбивается на item-level запросы резерва;
- quote request разбивается на отдельные строки.

### `aggregate(...)`

Собирает несколько сообщений обратно в одно.

Нужен, когда:

- после `split` надо вернуться к общей картине;
- нужен fan-in;
- надо дождаться полного набора ответов.

### `publishSubscribeChannel(...)`

Рассылка копии сообщения нескольким подписчикам.

Нужен, когда:

- одна и та же информация нужна нескольким независимым обработчикам;
- есть audit, metrics, side effects;
- не хочется смешивать побочные ветки с главным потоком.

### `wireTap(...)`

Очень полезный паттерн.

Он берет копию сообщения и отправляет ее в другой канал, не ломая главный маршрут.

Нужен для:

- логирования;
- аудита;
- async уведомлений;
- технической трассировки.

### `enrichHeaders(...)`

Добавляет headers в сообщение.

Это нужно, когда:

- payload не должен разрастаться техническими данными;
- нужно протащить `correlationId`, `orderId`, `customerId`;
- нужны метаданные для downstream шагов.

### `errorChannel`

Отдельный маршрут для ошибок.

Это одна из самых полезных идей фреймворка.

Вместо:

- случайных `try/catch` в разных местах;

можно:

- явно собрать отдельный error flow;
- преобразовать ошибку в контролируемый ответ;
- писать аудит и компенсацию отдельно от happy path.

## Sync vs Async

Это критически важная тема.

### Sync

Синхронный flow:

- текущий шаг ждет завершения следующего;
- часто используется с `DirectChannel`;
- естественно ложится на HTTP request-reply.

В проекте sync используется:

- в `demo-basic-flow`;
- в `demo-patterns`;
- в `order-orchestrator -> inventory/payment/shipping`.

Плюсы:

- проще reasoning;
- проще дебажить;
- удобно, если клиенту нужен мгновенный ответ.

Минусы:

- выше связность по времени;
- медленный downstream тормозит весь запрос;
- тяжелее масштабировать длинные цепочки.

### Async

Асинхронный flow:

- сообщение отправляется без ожидания немедленного ответа;
- шаги могут жить отдельно по времени;
- отлично ложится на очереди и event-driven сценарии.

В проекте async используется:

- `order-orchestrator` публикует `NotificationEvent` в RabbitMQ;
- `notification-service` читает событие отдельно.

Плюсы:

- развязывает сервисы по времени;
- проще выдерживать пики;
- удобно для событий и побочных эффектов.

Минусы:

- сложнее отслеживать сценарий;
- появляются eventual consistency и ретраи;
- нужен correlation/tracing.

## Headers и correlation id

Это одна из тем, которую чаще всего недооценивают.

Зачем headers:

- не тащить технические поля внутрь payload;
- передавать `orderId`, `customerId`, trace-метки;
- помогать router/filter/aggregator;
- строить аудит и отладку.

Важно понимать:

- у Spring Integration есть и свои технические headers;
- например `splitter/aggregator` используют correlation-related metadata;
- не надо бездумно конфликтовать с системными именами.

В этом проекте это специально видно на практике.

## Как работает request-reply

Обычный Spring MVC скрывает от тебя саму идею request-reply как messaging-паттерна.

В SI это становится явным:

1. пришел входной запрос;
2. создано сообщение;
3. сообщение прошло по flow;
4. где-то downstream появился reply;
5. reply вернулся обратно к gateway/inbound endpoint;
6. клиент получил HTTP response.

Это важно, потому что ты начинаешь видеть:

- где именно формируется reply;
- какие шаги участвуют в формировании ответа;
- где происходит преобразование ошибки в ответ.

## Compensation flow

Компенсация нужна не тогда, когда все сломалось сразу, а когда **часть процесса уже успела успешно выполниться**.

Примеры:

- inventory зарезервировал товар, но payment не списал деньги;
- payment списал деньги, но shipping не смог создать отправление.

Здесь "просто вернуть ошибку" уже недостаточно.

Надо:

- отменить сделанные побочные эффекты;
- привести систему в согласованное состояние.

В проекте:

### Сценарий 1. Payment failed

- inventory reserve уже выполнен;
- payment declined;
- orchestrator вызывает inventory release.

### Сценарий 2. Shipping failed

- inventory reserve выполнен;
- payment charge выполнен;
- shipping failed;
- orchestrator вызывает:
  - payment refund;
  - inventory release.

Это и есть compensation flow.

## Как запустить проект

### 1. Поднять RabbitMQ

```bash
docker compose up -d
```

RabbitMQ Management UI:

- `http://localhost:15672`
- login: `guest`
- password: `guest`

Логин:

- `username: guest`
- `password: guest`

### 2. Быстрый старт одной командой для Windows

В проект добавлены PowerShell-скрипты:

- [scripts/start-all.ps1](C:/Users/tschu/IdeaProjects/Learning/SpringIntegrationFlowDemo/scripts/start-all.ps1)
- [scripts/stop-all.ps1](C:/Users/tschu/IdeaProjects/Learning/SpringIntegrationFlowDemo/scripts/stop-all.ps1)
- [scripts/open-uis.ps1](C:/Users/tschu/IdeaProjects/Learning/SpringIntegrationFlowDemo/scripts/open-uis.ps1)

Полный запуск всех приложений, RabbitMQ и открытие UI:

```powershell
.\scripts\start-all.ps1
```

Если RabbitMQ уже поднят отдельно:

```powershell
.\scripts\start-all.ps1 -SkipDocker
```

Полная остановка всех приложений и удаление контейнеров `docker compose`:

```powershell
.\scripts\stop-all.ps1
```

Если Docker стенд был поднят отдельно и его не надо трогать:

```powershell
.\scripts\stop-all.ps1 -SkipDocker
```

Только открыть UI:

```powershell
.\scripts\open-uis.ps1
```

Что делают скрипты:

- `start-all.ps1` поднимает RabbitMQ через `docker compose up -d`, запускает все `bootRun` приложения и открывает UI;
- `stop-all.ps1` завершает локальные приложения по их портам и выполняет `docker compose down --remove-orphans`;
- после `stop-all.ps1` контейнер RabbitMQ не остается висеть в Docker как запущенный compose-контейнер.

### 2. Запустить приложения

Можно запускать из IDE по main-классам.  
Или через Gradle.

#### Demo modules

```bash
./gradlew :apps:demo-basic-flow:bootRun
./gradlew :apps:demo-patterns:bootRun
```

#### Order processing services

```bash
./gradlew :apps:inventory-service:bootRun
./gradlew :apps:payment-service:bootRun
./gradlew :apps:shipping-service:bootRun
./gradlew :apps:notification-service:bootRun
./gradlew :apps:order-orchestrator:bootRun
```

Для Windows PowerShell:

```powershell
.\gradlew :apps:inventory-service:bootRun
```

## Порты

- `demo-basic-flow` — `8081`
- `demo-patterns` — `8082`
- `order-orchestrator` — `8083`
- `inventory-service` — `8084`
- `payment-service` — `8085`
- `shipping-service` — `8086`
- `notification-service` — `8087`
- `rabbitmq management` — `15672`
- `admin-server` — `8090`

## UI и наблюдаемость

### Spring Boot Admin

В проект добавлен отдельный модуль:

- `apps/admin-server`

Он поднимает `Spring Boot Admin Server` и показывает:

- список зарегистрированных приложений;
- health;
- beans;
- mappings;
- env;
- loggers;
- metrics;
- config props;
- thread dump;
- scheduled tasks.

UI:

- `http://localhost:8090/applications`

Все учебные сервисы зарегистрированы как `Spring Boot Admin Client`.

### Swagger / OpenAPI

Во все HTTP-приложения добавлен `springdoc-openapi`.

Swagger UI:

- `http://localhost:8081/swagger-ui.html`
- `http://localhost:8082/swagger-ui.html`
- `http://localhost:8083/swagger-ui.html`
- `http://localhost:8084/swagger-ui.html`
- `http://localhost:8085/swagger-ui.html`
- `http://localhost:8086/swagger-ui.html`
- `http://localhost:8087/swagger-ui.html`

Что сделано:

- добавлены OpenAPI metadata для приложений;
- controller endpoint-ы получили Swagger-аннотации;
- endpoint-ы на `Spring Integration Http.inboundGateway(...)` вручную описаны в OpenAPI, чтобы они тоже попадали в Swagger UI;
- внешние request/response DTO получили `@Schema`.

### Spring Boot DevTools

Во все application-модули добавлен `spring-boot-devtools`.

Это полезно для локальной учебной работы:

- быстрый перезапуск при изменениях;
- удобнее ручной прогон сценариев;
- быстрее смотреть, как меняется flow после правок.

## Учебные запросы

### `demo-basic-flow`

Успешный express:

```bash
curl -X POST http://localhost:8081/demo/basic/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-1",
    "totalAmount": 1200,
    "priority": "EXPRESS",
    "trustedCustomer": false
  }'
```

Ошибка transformer через `errorChannel`:

```bash
curl -X POST http://localhost:8081/demo/basic/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "explode",
    "totalAmount": 500,
    "priority": "STANDARD",
    "trustedCustomer": true
  }'
```

### `demo-patterns`

Успешный quote:

```bash
curl -X POST http://localhost:8082/demo/patterns/quotes \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-1",
    "loyaltyLevel": "gold",
    "items": [
      { "sku": "BOOK-1", "quantity": 2 },
      { "sku": "PEN-1", "quantity": 5 }
    ]
  }'
```

Ошибка enrichment:

```bash
curl -X POST http://localhost:8082/demo/patterns/quotes \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-2",
    "loyaltyLevel": "silver",
    "items": [
      { "sku": "ERR-500", "quantity": 1 }
    ]
  }'
```

Аудит:

```bash
curl http://localhost:8082/demo/patterns/audit
```

### `order-orchestrator`: happy path

```bash
curl -X POST http://localhost:8083/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-1",
    "items": [
      { "sku": "BOOK-1", "quantity": 1 },
      { "sku": "PEN-1", "quantity": 2 }
    ],
    "totalAmount": 106,
    "paymentToken": "OK-1",
    "shippingAddress": "Main Street 1",
    "priority": "STANDARD"
  }'
```

### `order-orchestrator`: inventory reject

```bash
curl -X POST http://localhost:8083/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-2",
    "items": [
      { "sku": "OUT-1", "quantity": 1 }
    ],
    "totalAmount": 30,
    "paymentToken": "OK-2",
    "shippingAddress": "Main Street 2",
    "priority": "STANDARD"
  }'
```

### `order-orchestrator`: payment compensation

```bash
curl -X POST http://localhost:8083/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-3",
    "items": [
      { "sku": "BOOK-1", "quantity": 1 }
    ],
    "totalAmount": 20,
    "paymentToken": "DECLINE-1",
    "shippingAddress": "Main Street 3",
    "priority": "EXPRESS"
  }'
```

### `order-orchestrator`: shipping compensation

```bash
curl -X POST http://localhost:8083/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-4",
    "items": [
      { "sku": "BOOK-1", "quantity": 1 }
    ],
    "totalAmount": 20,
    "paymentToken": "OK-4",
    "shippingAddress": "FAIL_SHIP Street 5",
    "priority": "EXPRESS"
  }'
```

### Проверка уведомлений

```bash
curl http://localhost:8087/api/notifications
```

## Как читать код orchestrator без боли

Если открыть `OrderOrchestratorFlowConfiguration` первый раз, можно легко потеряться.  
Читай его в таком порядке:

1. вход через `Http.inboundGateway("/orders")`;
2. `transform` в `OrderProcessContext`;
3. `wireTap` на аудит;
4. `validate`;
5. `split` на inventory reservation requests;
6. `aggregate` обратно в `OrderProcessContext`;
7. `route` после резервирования;
8. payment branch;
9. shipping branch;
10. compensation branches;
11. notification tap flows;
12. AMQP outbound flow.

То есть всегда сначала ищи:

- откуда сообщение пришло;
- что сейчас лежит в payload;
- какие headers добавлены;
- где ветвление;
- где формируется финальный reply.

## Чем полезен `OrderProcessContext`

Многие новички пытаются тянуть в flow только исходный request.

Проблема в том, что процесс постепенно обрастает данными:

- reserve results;
- charge response;
- refund response;
- shipment response;
- failure reason.

Поэтому для orchestration удобнее иметь отдельный process context.

Это один из самых важных архитектурных выводов из проекта.

## Какие вопросы надо себе задавать при проектировании flow

Перед тем как писать Integration Flow, полезно ответить на такие вопросы:

1. Что является payload на каждом шаге?
2. Какие headers нужны дальше по маршруту?
3. Где happy path заканчивается и начинается error path?
4. Какие шаги синхронные, а какие асинхронные?
5. Где может понадобиться split?
6. Где потом понадобится aggregate?
7. Какие побочные эффекты надо компенсировать?
8. Нужно ли здесь вообще SI, или обычного сервиса достаточно?

## Какой практический смысл у этого проекта

После прохождения этого проекта разработчик должен начать уверенно различать:

- обычный Spring service call;
- messaging gateway;
- message channel;
- integration endpoint;
- orchestration flow;
- side-effect branch;
- compensation branch.

Если это стало понятно, значит проект сработал.

## Тесты и покрытие

Все тесты запускаются так:

```bash
./gradlew test
```

Сводный coverage report:

```bash
./gradlew jacocoRootReport
```

HTML-отчет:

- `build/reports/jacoco/jacocoRootReport/html/index.html`

У каждого модуля также есть свой локальный JaCoCo отчет.

## Куда смотреть дальше после этого проекта

После этого проекта логично углубляться в:

- `ExecutorChannel` и threading model;
- retry advice;
- dead-letter patterns;
- transaction boundaries;
- JDBC/JPA outbound adapters;
- Kafka/RabbitMQ event choreography;
- SAGA orchestration vs choreography;
- Integration Graph и observability.

## Короткий итог

Если совсем коротко:

- `Spring Integration` это про явное моделирование интеграционного процесса;
- `IntegrationFlow` это DSL для сборки этого процесса;
- payload и headers живут отдельно;
- sync и async части можно разделять;
- сложные ветвления, split/aggregate и compensation лучше выражать явно;
- применять это надо там, где реально есть интеграционная сложность.
