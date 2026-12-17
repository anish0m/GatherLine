# Social Networking & Community Platform

Spring Boot REST backend for the assessment. The implemented stack is Java 21, Maven, Spring Boot 3.5.15, Spring Web, Spring Data JPA, Spring Security, BCrypt, and H2.

## Run and test

```bash
mvn -Dmaven.repo.local=/tmp/assessment-m2 test
mvn -Dmaven.repo.local=/tmp/assessment-m2 spring-boot:run
```

To build and run the backend and frontend together with Docker Compose:

```bash
docker compose up --build
```

Open the frontend at `http://localhost:5173`. The backend API is available at
`http://localhost:8080`, and Swagger UI is available at
`http://localhost:8080/swagger-ui.html`. Compose stores the file-backed H2 database
in the named `backend-data` volume. Stop with `Ctrl+C` or `docker compose down`;
the database volume is preserved unless `docker compose down -v` is used.

The server listens on `127.0.0.1:8080`. Tests use the isolated `test` profile and in-memory H2. Normal startup uses file-backed H2 at `./data/social-networking-platform`, username `sa`, with an empty password. The schema is initialized from `src/main/resources/schema.sql` and Hibernate validates it.

## Swagger UI

Springdoc generates the API documentation from the controllers. After starting the application, open:

```text
http://127.0.0.1:8080/swagger-ui.html
```

The raw OpenAPI document is available at `http://127.0.0.1:8080/v3/api-docs`. Use Swagger’s **Authorize** button for Basic credentials. State-changing operations also require the documented `X-Requested-With: REST-Client` header.

## Authentication and mutation guard

Protected requests use HTTP Basic with the registered username and password. Passwords are stored with BCrypt; there is no login endpoint or token flow. Every state-changing request must include:

```http
X-Requested-With: REST-Client
```

Cross-origin state-changing requests are rejected. Same-origin browser requests, including requests issued from Swagger UI, are allowed when they include the required mutation header. Public reads include user lookup, likes/counts, comments, and summaries; `/feed` requires Basic authentication.

Set a base URL for the examples:

```bash
BASE=http://127.0.0.1:8080
```

## API examples

The examples use `alice`, `bob`, and `carol` as registered users. Replace placeholder IDs with IDs returned by the API.

### 1. Users: registration and public lookup

```bash
curl -i -X POST "$BASE/users" \
  -H 'Content-Type: application/json' \
  -H 'X-Requested-With: REST-Client' \
  -d '{"name":"Alice","email":"alice@example.test","username":"alice","password":"Password123"}'

curl -i "$BASE/users/1"
```

Registration returns the user identity without a password or password hash. Duplicate email or username returns `409`.

### 2. Posts

```bash
curl -i -X POST "$BASE/posts" -u alice:Password123 \
  -H 'Content-Type: application/json' \
  -H 'X-Requested-With: REST-Client' \
  -d '{"text":"Hello from Alice"}'

curl -i -X PATCH "$BASE/posts/1" -u alice:Password123 \
  -H 'Content-Type: application/json' \
  -H 'X-Requested-With: REST-Client' \
  -d '{"text":"Edited post"}'

curl -i -X DELETE "$BASE/posts/1" -u alice:Password123 \
  -H 'X-Requested-With: REST-Client'
```

Post edits and deletes are owner-only.

### 3. Follows

```bash
curl -i -X POST "$BASE/users/2/follow" -u alice:Password123 \
  -H 'X-Requested-With: REST-Client'

curl -i -X DELETE "$BASE/users/2/follow" -u alice:Password123 \
  -H 'X-Requested-With: REST-Client'
```

Self-follow and duplicate relationships are rejected.

### 4. Likes

```bash
curl -i -X POST "$BASE/posts/2/likes" -u alice:Password123 \
  -H 'X-Requested-With: REST-Client'

curl -i "$BASE/posts/2/likes"

curl -i -X DELETE "$BASE/posts/2/likes" -u alice:Password123 \
  -H 'X-Requested-With: REST-Client'
```

Like counts use the database count query; duplicate likes return `409`.

### 5. Comments

```bash
curl -i -X POST "$BASE/posts/2/comments" -u alice:Password123 \
  -H 'Content-Type: application/json' \
  -H 'X-Requested-With: REST-Client' \
  -d '{"text":"Useful post"}'

curl -i "$BASE/posts/2/comments"

curl -i -X PATCH "$BASE/comments/1" -u alice:Password123 \
  -H 'Content-Type: application/json' \
  -H 'X-Requested-With: REST-Client' \
  -d '{"text":"Edited comment"}'

curl -i -X DELETE "$BASE/comments/1" -u alice:Password123 \
  -H 'X-Requested-With: REST-Client'
```

Only the comment owner may edit or delete it. Deleted posts cannot receive comments, and post deletion cascades to comments and likes.

### 6. Personalized feed

```bash
curl -i "$BASE/feed?page=0&size=20" -u alice:Password123
```

The response contains `content`, `page`, `size`, `totalElements`, and `totalPages`. It includes only current follows, orders by creation time descending then ID descending, and accepts `page >= 0` and `1 <= size <= 100`.

### 7. User summary

```bash
curl -i "$BASE/users/1/summary"
```

The response contains `totalPosts`, `totalFollowers`, `totalFollowing`, and `totalLikesReceived`, calculated by independent aggregate queries.

### 8. Popular posts

```bash
curl -i "$BASE/posts/popular"
```

The endpoint returns up to five `PostResponse` values, including zero-like posts, ranked by actual like count descending and post ID descending.

## Verification

The current isolated MockMvc suite uses test-profile H2 and covers users, posts, follows, likes, comments, feed, summary, popularity aggregation, ownership, duplicate prevention, deletion cascades, credentials, pagination, and the mutation guard.
