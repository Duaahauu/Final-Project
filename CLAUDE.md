# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# Build
./gradlew build

# Run application
./gradlew bootRun

# Run all tests
./gradlew test

# Run a single test class
./gradlew test --tests "com.rikkei.forum.SomeTest"

# Clean build
./gradlew clean build
```

## Environment Setup

- Server runs on port **8082** with context path `/api`
- Requires a local MySQL instance; database name must be `forum_db`
- Set MySQL password in `src/main/resources/application.yaml` under `spring.datasource.password`
- Spring Security is fully excluded — no authentication is active (`SecurityAutoConfiguration` excluded)
- JPA DDL is set to `update` — schema is auto-managed by Hibernate

## Architecture

**Stack:** Spring Boot 3.5.11, Java 17, Gradle, Spring Data JPA, Lombok, MySQL

**Package layout** under `com.rikkei.forum`:
- `config/` — `CorsConfig` and `OpenApiConfig` stubs (not yet implemented)
- `common/enums/` — shared enums (`PostStatus`: PENDING, APPROVED, REJECTED, ARCHIVED)
- `exception/` — `GlobalExceptionHandler`, `ApiException`, `ErrorCode`, `ErrorResponse`
- `modules/forum/` — main feature module with layers: `controller/`, `service/`, `repository/`, `model/entity/`, `dto/request/`, `dto/response/`

**Domain hierarchy:**
```
Category (categories)
  └── SubForum (sub_forums)
        └── Post (posts)
```

**Post soft-delete:** `deletedAt` is set on delete rather than removing the row; repository queries filter by `deletedAt IS NULL`.

**API response envelope:** All endpoints wrap data in `ApiResponse<T>` with `code`, `message`, `data`. Use static factories: `ApiResponse.success()`, `ApiResponse.created()`, `ApiResponse.error()`.

**Exception handling:** `GlobalExceptionHandler` maps `EntityNotFoundException` → 404, `IllegalArgumentException` → 400, `MethodArgumentNotValidException` → 400 (field errors joined), `Exception` → 500. Throw standard exceptions from services — do not build `ResponseEntity` directly in services.

**Adding a new module:** Mirror the `modules/forum` structure — create `controller/`, `service/`, `repository/`, `model/entity/`, `dto/request/`, `dto/response/` under `modules/<name>/`.
