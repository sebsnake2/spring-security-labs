# Spring Security Labs

Spring Boot project for university laboratory works.

The same project is extended step by step with each new lab.

## Implemented labs

### Lab 1 — Spring Security / Keycloak / CRUD

- Spring Boot REST API
- PostgreSQL + Liquibase
- Keycloak authentication
- JWT Bearer authentication
- Role-based authorization
- `@PreAuthorize`
- Thymeleaf UI

### Lab 2 — Unit Testing

- JUnit 5
- Mockito
- Unit tests for `TaskService`
- 100% line and method coverage for `TaskService`
- Mutation testing demonstration

### Lab 3 — Custom Annotations

Implemented three custom annotation mechanisms:

- Bean Validation annotation
- Composed Spring MVC annotation
- Custom `HandlerMethodArgumentResolver`

### Lab 4 — Spring AOP

Implemented three custom AOP annotations and aspects:

- `@MeasureExecutionTime` — `@Around`
- `@CountInvocation` — `@Before`
- `@RejectNullResult` — `@AfterReturning`

Also demonstrated Spring AOP self-invocation behavior:

- external call through proxy triggers the aspect
- internal self-invocation does not trigger the aspect

#### Lab 4 Tests

- `ExecutionTimeAspectTest`
- `InvocationCountingAspectTest`
- `NullResultGuardAspectTest`

All 5 tests pass successfully.

### Lab 5 — Async Processing

Implemented asynchronous processing with a custom limited thread pool:

- Fire-and-forget operation using `@Async`
- Custom `ThreadPoolTaskExecutor` with explicit pool and queue limits
- Parallel independent operations using `CompletableFuture`
- Result combination using `thenCombine`
- Exception handling with `exceptionally`
- `AsyncUncaughtExceptionHandler` for `void @Async` methods
- Timeout handling for long-running Future operations
- Predictable executor overload handling with task rejection

#### Lab 5 Tests

`AsyncProcessingTest` covers 6 scenarios:

- Fire-and-forget returns before the slow operation finishes
- Async methods use the configured executor
- Independent async calls execute concurrently
- Async failures are handled without crashing the caller
- Future waiting is limited by timeout
- Executor overload is handled predictably

All 6 tests pass successfully.

### Lab 6 — Quartz Scheduler

Implemented persistent scheduled jobs using Quartz Scheduler and PostgreSQL:

- Quartz JDBC JobStore with PostgreSQL
- Quartz `QRTZ_*` schema managed by Liquibase
- Spring Boot schema initialization disabled with `initialize-schema: never`
- Two lightweight Quartz jobs
- Three triggers, including two triggers for one job
- Explicit `JobKey`, trigger names and groups
- `JobDataMap` defaults with trigger-level overrides
- Explicit misfire instructions
- Cron triggers with `Europe/Kyiv` timezone
- `@DisallowConcurrentExecution` for non-concurrent job execution
- Idempotent job processing using unique execution keys
- Transaction boundaries located in Spring service methods
- Explicit failure strategy without unlimited retries
- Custom Spring-aware Quartz JobFactory

#### Lab 6 Tests

Implemented 13 tests covering:

- Job and trigger identities and relationships
- `JobDataMap` trigger override behavior
- Explicit misfire policies
- Cron timezone configuration
- Lightweight Job-to-Service delegation
- Missing JobDataMap parameter handling
- `@DisallowConcurrentExecution`
- Failure handling without immediate endless retry
- Transaction boundaries on service methods
- Idempotent report execution
- Idempotent reminder execution
- JDBC JobStore configuration
- Quartz schema management through Liquibase

All 13 Lab 6 tests pass successfully.

### Lab 7 — Multi-module Maven

The project was converted into a Maven multi-module architecture with two independent Spring Boot services.

#### Modules

- `task-service` — main application with task management, security, validation, AOP and asynchronous processing
- `scheduler-service` — independent Quartz Scheduler service

#### Implemented

- root Maven POM with `packaging` set to `pom`
- `task-service` and `scheduler-service` declared in the root `<modules>` section
- both modules inherit from the root parent POM
- shared test dependency declared in the root POM
- each service has its own `pom.xml`
- each service has its own Spring Boot main class
- independent `application.yml` configuration for each service
- `task-service` runs on port `8080`
- `scheduler-service` runs on port `8081`
- Spring Boot Maven plugin configured for both modules
- services do not have Maven dependencies on each other
- separate Dockerfile for each service
- Quartz logic and configuration moved into `scheduler-service`
- root Maven reactor build successfully builds and verifies all modules

#### Lab 7 Tests

Implemented `MultiModuleStructureTest` with 4 tests covering:

- root POM aggregation and child parent configuration
- shared dependency configuration
- independent service runtime configuration
- absence of dependencies between services

All Lab 7 tests pass successfully.

The complete Maven reactor build also finishes with `BUILD SUCCESS` for:

- `spring-security-labs`
- `task-service`
- `scheduler-service`

### Lab 8 — Message Brokers

The project was extended with asynchronous communication between `task-service` and `scheduler-service` using RabbitMQ.

#### Architecture
- `task-service` acts as the event producer
- `scheduler-service` acts as the event consumer
- RabbitMQ is used as the message broker
- services do not communicate through HTTP for this process
- services do not depend on each other's Java classes

#### Implemented
- RabbitMQ broker configured in `compose.yml`
- durable `task.events.exchange`
- durable `task.events.scheduler` queue
- routing key `task.events`
- persistent RabbitMQ messages
- business events are published only after successful transaction commit
- failed or rolled-back transactions do not publish events
- `TASK_CREATED`, `TASK_COMPLETED` and `TASK_DELETED` events
- consumer stores processed events in PostgreSQL
- `processed_task_events` table added through Liquibase
- duplicate events are ignored using unique `event_id` and `ON CONFLICT DO NOTHING`
- events remain in RabbitMQ while the consumer is unavailable and are processed after it starts again
- RabbitMQ host is configured through `RABBITMQ_HOST`
- local IDE execution uses `localhost`
- Docker execution uses the Compose service name `rabbitmq`
- each service remains independently runnable

#### Lab 8 Tests
12 Lab 8 tests were added:

- `TaskMessagingTest` — 4 tests
- `RabbitMessagingConfigurationTest` — 4 tests
- `TaskEventProcessingTest` — 4 tests

The complete Maven reactor also successfully passes all previous and current tests:

- `task-service` — 36 tests passed
- `scheduler-service` — 17 tests passed
- 53 tests passed in total
- `mvn clean verify` — `BUILD SUCCESS`

### Lab 9 — REST and gRPC Integration

The project was extended with interchangeable REST and gRPC communication between `task-service` and `scheduler-service`.

#### Architecture
- `task-service` acts as Service A
- `scheduler-service` acts as Service B
- business logic depends only on port interfaces
- REST and gRPC are implemented as interchangeable adapters
- transport is selected through configuration without changing business code

#### Implemented
- separate `contracts` Maven module
- one `.proto` contract with 3 RPC operations
- Java gRPC classes are generated during Maven build and are not stored manually in the repository
- 3 business operations:
    - processing status lookup
    - last processed time lookup
    - processed event count lookup
- declarative REST client based on Spring HTTP Service Client
- REST base URL is configurable
- REST connect and read timeouts are configurable
- gRPC server in `scheduler-service`
- configurable gRPC server port
- gRPC server is disabled by default
- gRPC server starts and stops together with the Spring application
- configurable gRPC client host, port and deadline
- deadline is applied to every gRPC request
- transport is selected through `integration.scheduler.transport`
- supported values: `http` and `grpc`
- invalid transport configuration prevents application startup
- REST `404` and gRPC `NOT_FOUND` are mapped to the same application exception
- REST connection errors, HTTP 5xx, gRPC `UNAVAILABLE` and `DEADLINE_EXCEEDED` are mapped to service-unavailable errors
- controllers and application services do not depend directly on REST or gRPC APIs
- Docker configuration uses service names instead of `localhost`

#### Lab 9 Tests
11 Lab 9 tests were added:

- `GrpcTaskProcessingServiceTest` — 4 tests
- `IntegrationTransportSelectionTest` — 3 tests
- `TaskProcessingAdapterErrorMappingTest` — 4 tests

Live verification was also completed for both transports.

With `SCHEDULER_TRANSPORT=http`:
- processing status — `200 OK`
- last processed time — `200 OK`
- event count — `200 OK`
- missing task — `404`

With `SCHEDULER_TRANSPORT=grpc`:
- the same application endpoints return the same successful results
- missing task is also mapped to `404`
- no business code or controller code is changed when switching transport

The complete multi-module project successfully passes `mvn clean verify` with `BUILD SUCCESS`.

## Lab 10 — Resilience and Idempotency

Implemented:

- Resilience4j `Retry` and `CircuitBreaker` for scheduler communication.
- Fallback handling when the scheduler service is unavailable.
- Idempotency for `POST /api/tasks` using `Idempotency-Key`.
- Repeated requests with the same key return the same result without creating duplicate Tasks.
- ShedLock for scheduled jobs to prevent parallel execution by multiple service instances.
- Lock information stored in PostgreSQL through Liquibase migration.
- Configurable resilience and scheduling parameters.

Verification:

- Retry attempts and Circuit Breaker state transitions.
- Idempotent request processing.
- Single database record for repeated identical requests.
- ShedLock coordination between two scheduler-service instances.
- Full Maven test suite.

```text id="jabwc8"
BUILD SUCCESS
```

## Lab 11 — Auditing and Batch Import

Implemented:

- Spring Data JPA auditing for `Task`, `ImportExecution`, and `ImportSkippedRow`.
- `AuditorAware` based on Spring Security `SecurityContext`.
- Fallback audit identity `SYSTEM` and separate batch identity `IMPORT`.
- Hibernate Envers history with revision author and timestamp.
- ADMIN endpoint:
  - `GET /api/admin/audit/tasks/{taskId}`
- Spring Batch CSV import with configurable chunk size and skip limit.
- New records are created, existing records updated, unchanged records filtered.
- Invalid CSV rows are skipped and logged with row number and reason.
- Import start/status endpoints:
  - `POST /api/admin/imports`
  - `GET /api/admin/imports/{executionId}`
- Duplicate file detection by SHA-256 with `409 Conflict`.
- Forced rerun using `force=true`.
- Filename/path traversal protection.
- Batch metadata and audit tables created through Liquibase migrations.

Verification:

- audit identity `IMPORT` / authenticated user
- Envers `ADD` and `MOD` revisions
- read/write/filter/skip counters
- duplicate import protection
- full Maven test suite

```text id="3n72a9"
BUILD SUCCESS
```

## Lab 12 — Reporting

Implemented:

- PDF generation using FreeMarker and OpenHTMLtoPDF.
- Separate print DTOs; dates, timezone and summary values are calculated in Java.
- Shared PDF styles included through FreeMarker `#include`.
- Embedded font with startup validation for Ukrainian text support.
- Individual Task PDF:
  - `GET /api/tasks/{id}/pdf`
- Generated Task PDF is persisted in PostgreSQL and reused on subsequent requests and after application restart.
- SHA-256 hash is returned to verify PDF idempotency.
- ADMIN PDF report:
  - `GET /api/admin/reports/tasks.pdf`
- PDF report includes a repeating table header and page numbering.
- Configurable maximum record limit with `422 Unprocessable Entity` when exceeded.
- Streaming ADMIN CSV export:
  - `GET /api/admin/reports/tasks.csv`
- CSV records are read from the database in batches instead of loading the entire dataset into memory.
- PDF document storage is created through Liquibase migration.

Verification:

- initial PDF generation and cached PDF reuse
- same PDF returned after application restart
- ADMIN PDF report generation
- Ukrainian text rendering
- streaming CSV export
- PDF report record limit
- full Maven test suite

```text
BUILD SUCCESS
```

## Technologies

- Java 21
- Spring Boot 4
- Spring Security
- Spring AOP
- Spring Async
- Keycloak
- PostgreSQL
- Liquibase
- JUnit 5
- Mockito
- Maven