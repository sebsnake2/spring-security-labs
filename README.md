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

### Lab 10 — Resilience

The project was extended with resilience patterns for interservice communication, idempotent request processing, and distributed locking for scheduled jobs.

#### Resilience4j

Resilience4j was added to `task-service` as a decorator around the existing task-processing integration port.

Implemented:
- Retry for temporary service failures
- Circuit Breaker for repeated failures
- Fallback for an open circuit
- configurable retry attempts and delay
- configurable sliding window size
- configurable failure-rate threshold
- configurable open-state duration
- configurable half-open probe count
- `NOT_FOUND` errors are ignored by Retry and Circuit Breaker
- temporary service-unavailable errors participate in Retry and Circuit Breaker
- custom `SchedulerCircuitOpenException`
- open circuit is mapped to HTTP `503 Service Unavailable`
- Retry attempts are written to application logs
- Circuit Breaker state transitions are written to application logs
- controllers and business services remain independent of Resilience4j

Live verification confirmed transitions including:

```text
CLOSED -> OPEN
OPEN -> HALF_OPEN
```

and multiple retry attempts when `scheduler-service` was unavailable.

#### Idempotency-Key

Idempotency support was added to the existing:

```text
POST /api/tasks
```

The endpoint accepts the optional request header:

```text
Idempotency-Key
```

Implemented:
- first request with a new key creates the task and stores the response
- repeated request with the same key returns the stored response
- repeated request does not create another task
- the idempotency key is scoped by authenticated user
- the same key used by different users represents different requests
- requests without `Idempotency-Key` continue to work normally
- blank and excessively long keys are rejected
- failed requests are not stored as successful idempotent responses
- PostgreSQL unique constraint protects `(user_id, idempotency_key)`
- concurrent duplicate requests are protected using `INSERT ... ON CONFLICT DO NOTHING`

Manual verification confirmed that two POST requests with the same key returned the same task ID and only one task record was created in the database.

#### ShedLock

Distributed locking was added to `scheduler-service` for a scheduled maintenance job.

Implemented:
- `@Scheduled` task
- ShedLock JDBC provider
- PostgreSQL-backed lock storage
- configurable cron expression
- `@SchedulerLock`
- database time is used for lock calculations
- scheduled execution is protected when multiple service instances are running
- execution logs contain the instance identifier

The application was started as two independent instances:

```text
instance-1 -> port 8081
instance-2 -> port 8082
```

Both instances used the same PostgreSQL database.

Verification confirmed that only one instance executes the protected scheduled task at a given time.

The lock is persisted in the `shedlock` table with:
- lock name
- `lock_until`
- `locked_at`
- `locked_by`

#### Lab 10 Tests

Added tests include:
- `IdempotencyServiceTest` — 5 tests
- `LockedMaintenanceJobTest` — ShedLock configuration verification

The complete multi-module project successfully passes:

```text
mvn clean verify
```

Final reactor result:

```text
spring-security-labs   SUCCESS
contracts              SUCCESS
task-service           SUCCESS
scheduler-service      SUCCESS

BUILD SUCCESS
```

Final `scheduler-service` test result:

```text
Tests run: 22
Failures: 0
Errors: 0
Skipped: 0
```

#### Manual verification

Manual verification was completed for all three resilience areas:

- Resilience4j retry attempts are logged when `scheduler-service` becomes unavailable
- Circuit Breaker transitions from `CLOSED` to `OPEN` and later to `HALF_OPEN`
- repeated POST requests with the same `Idempotency-Key` return the same task ID
- only one task is stored for repeated requests with the same key
- two running `scheduler-service` instances use the same ShedLock database lock
- only one instance executes the protected scheduled job at a time
- ShedLock state is persisted in PostgreSQL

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