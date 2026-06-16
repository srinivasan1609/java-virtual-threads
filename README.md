# Java Virtual Threads Demo

A Spring Boot application that demonstrates the performance difference between **Java Virtual Threads** (Project Loom) and traditional **Platform Threads** for I/O-bound concurrent workloads.

## What It Does

The app fetches 100 blog posts from the [JSONPlaceholder](https://jsonplaceholder.typicode.com) public API and enriches each post concurrently with its author and comments — running the same pipeline twice using two different threading strategies:

| Endpoint | Threading Model |
|---|---|
| `GET /api/posts/normal` | Fixed pool of 10 platform (OS) threads |
| `GET /api/posts/virtual` | Virtual thread per task (Project Loom) |

Each response includes timing data so you can directly compare throughput.

## Sample Response

```json
{
  "threadType": "VIRTUAL",
  "timeTakenMs": 312,
  "count": 100,
  "results": [
    {
      "postId": 1,
      "title": "sunt aut facere repellat...",
      "body": "quia et suscipit...",
      "authorUsername": "Bret",
      "comments": [
        {
          "name": "id labore ex et quam laborum",
          "email": "Eliseo@gardner.biz"
        }
      ]
    }
  ]
}
```

## Architecture

```
GET /api/posts/virtual (or /normal)
        │
        ▼
PostController
        │
        ▼
PostOrchestrator
  ├─ fetchAllPosts()               ← single blocking call
  └─ For each post (parallel):
      ├─ fetchUser(userId)         ← concurrent via CompletableFuture
      └─ fetchComments(postId)     ← concurrent via CompletableFuture
        │
        ▼
ApiResponse { threadType, timeTakenMs, count, results[] }
```

### Key Classes

| Class | Responsibility |
|---|---|
| `PostController` | REST endpoints — routes `/normal` and `/virtual` |
| `PostOrchestrator` | Concurrency orchestration — submits per-post futures to the chosen executor |
| `ExternalApiService` | HTTP client — wraps JSONPlaceholder API calls |
| `AppConfig` | Beans — configures `RestClient`, platform executor, virtual executor |

### Models

- **`Post`** — raw post from JSONPlaceholder
- **`User`** — author details
- **`Comment`** — individual comment on a post
- **`PostSummary`** — enriched DTO combining post + author + comments
- **`ApiResponse`** — top-level response with thread type, timing, and results

## How Virtual Threads Help

This app is deliberately I/O-bound: each post enrichment blocks on two HTTP calls. With platform threads:

- A fixed pool of 10 threads means at most 10 posts enrich simultaneously.
- Threads sit idle while waiting for HTTP responses.

With virtual threads:

- Each task gets its own lightweight virtual thread (cheap to create, ~few KB vs ~1 MB for platform threads).
- The JVM unmounts a virtual thread when it blocks on I/O and remounts it when the response arrives.
- All 100 posts can be in-flight simultaneously with minimal overhead.

## Tech Stack

| | |
|---|---|
| Java | 26 |
| Spring Boot | 4.0.6 |
| HTTP Client | Spring `RestClient` |
| Concurrency | `CompletableFuture` + `Executors.newVirtualThreadPerTaskExecutor()` |
| External API | JSONPlaceholder (`https://jsonplaceholder.typicode.com`) |

## Getting Started

### Prerequisites

- Java 26+
- Maven 3.9+ (or use the included `mvnw` wrapper)

### Run

```bash
./mvnw spring-boot:run
```

The app starts on port **8080**.

### Try It

```bash
# Run with platform threads (10-thread fixed pool)
curl http://localhost:8080/api/posts/normal

# Run with virtual threads
curl http://localhost:8080/api/posts/virtual
```

Compare `timeTakenMs` in both responses to see the virtual thread advantage on I/O-bound workloads.

### Run Tests

```bash
./mvnw test
```
