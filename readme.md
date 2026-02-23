# Toy Project: Spring WebFlux & Kotlin Coroutines

해당 ReadMe 는 gemini로 작성하였습니다.
-------

**Spring WebFlux**와 **Kotlin Coroutines**를 활용하여 **Non-blocking I/O** 기반의 고성능 백엔드 애플리케이션을 구현한 토이 프로젝트입니다.
전통적인 Blocking 방식(JPA, MVC)을 벗어나, **R2DBC**를 이용한 리액티브 데이터베이스 접근과 **Flow**를 이용한 데이터 스트리밍 처리를 실습하는 것을 목표로 합니다.

## 🛠 Tech Stack

- **Language**: Kotlin (JDK 17)
- **Framework**: Spring Boot 3.5.6 (WebFlux)
- **Database**: MySQL (R2DBC Driver)
- **Concurrency**: Kotlin Coroutines & Flow
- **Build Tool**: Gradle (Kotlin DSL)

## 🚀 Key Features

### 1. Fully Non-blocking Architecture
- **Netty** 기반의 이벤트 루프 서버 실행.
- **Spring Data R2DBC**와 `CoroutineCrudRepository`를 사용하여 DB 접근 시 스레드 차단 방지.

### 2. Kotlin Coroutines & Flow
- `Mono`/`Flux` 대신 **Coroutines(`suspend`)**와 **Flow**를 사용하여 가독성 높은 비동기 코드 작성.
- **Backpressure** 처리를 위한 스트림 제어.

### 3. Streaming API
- 대량의 데이터를 메모리에 모두 적재하지 않고, **Stream** 형태로 처리하여 메모리 효율성 극대화.
- **Server-Sent Events (SSE)** 지원.

## 📚 API Documentation

| Method | Endpoint                | Description | Note |
| :--- |:------------------------| :--- | :--- |
| `GET` | `/{id}`                 | SMS 단건 조회 | `suspend` function |
| `GET` | `/phone/{phone}`        | 특정 번호의 SMS 목록 조회 | Returns JSON Array |
| `GET` | `/phone/{phone}/stream` | 특정 번호의 SMS 목록 스트리밍 | **SSE** (`text/event-stream`) |
| `POST` | `/`                     | SMS 발송 (단건) | |
| `POST` | `/bulk`                 | SMS 대량 발송 | **Streaming Request/Response** (`Flow` 입출력) |
| `PATCH` | `/{id}`                 | 전송 결과 업데이트 | Query Param: `result` |

## 📝 Implementation Details

### Bulk Insert (Streaming)
`POST /bulk` 엔드포인트는 요청 본문(Body)을 `Flow<MessageRequest>`로 받아 처리합니다. 이는 클라이언트가 보내는 데이터를 다 받을 때까지 기다리지 않고, 들어오는 대로 처리하여 응답을 스트리밍하는 진정한 리액티브 패턴을 구현합니다.

```kotlin
// Controller Example
@PostMapping("/bulk")
fun sendBulkMessage(@RequestBody requests: Flow<MessageRequest>): Flow<MessageResponse> {
    return service.createBulkMessage(requests)
}
```

### R2DBC Repository
`CoroutineCrudRepository`를 상속받아 별도의 DAO 구현 없이 코루틴 기반의 DB 조작을 수행합니다.

```kotlin
interface SMSRepository: CoroutineCrudRepository<MessageData, String> {
    fun findByPhone(phone: String): Flow<MessageData>
}
```