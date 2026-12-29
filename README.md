# Volunteer Shift Hub - Spring Boot Lab 03

A REST API for organizer profiles and their volunteer shift listings. Lab 03 extends Lab 02 with strict request validation, database pagination, custom exceptions and centralized JSON errors.

Java 21, Spring Boot 3.5.8, Spring Data JPA/Hibernate, PostgreSQL support and file-backed H2. Base package: `edu.sst.volunteershifthub`; entry point: `VolunteerShiftHubApplication`.

## Setup and database

Install JDK 21 and set JAVA_HOME. The Maven wrapper downloads Maven on its first run (internet required).

Windows PowerShell:
```powershell
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run
```
Linux/macOS:
```sh
chmod +x mvnw
./mvnw clean verify
./mvnw spring-boot:run
```
API base URL: `http://localhost:8080`. Keep the terminal running while using the API. Alternatively build with `./mvnw package` and run `java -jar target/volunteer-shift-hub-0.0.1-SNAPSHOT.jar`.

Default database: `jdbc:h2:file:./data/volunteer-shift-hub`, username `sa`, empty password. Data survives restarts when run from the same directory. Hibernate creates/updates tables. Database files are ignored by Git. Tests use separate temporary/in-memory databases.

For PostgreSQL, create `volunteer_shift_hub` first, activate `SPRING_PROFILES_ACTIVE=postgres`, and supply `DB_USERNAME` and `DB_PASSWORD`. Override `DB_URL` to change the host/port/database. Follow [the VS Code and PostgreSQL guide](docs/vscode-postgresql.md). Existing H2 records are not automatically migrated. Existing Lab 02 PostgreSQL tables can be reused; records are validated against the new rules when edited.

## API and DTO design

Each module has a REST controller, transactional service and JPA repository. Controllers use request/response DTOs; entities stay in persistence/service layers. A shift has a mandatory `@ManyToOne` owner. Generated IDs are preserved on updates. Tags are persisted through `@ElementCollection`.

Profile fields: `organizationName`, `email`, `mission`, `tags`. Listing fields: `title`, `description` (meeting details), `tags`, `ownerId`. Write/single-record responses include the generated `id`; listing responses expose `ownerId` rather than a nested JPA entity.

| Field | Rule |
|---|---|
| organizationName / title | Nonblank, 2-100 characters after trimming |
| email | Nonblank valid email, maximum 254 characters; case-insensitive uniqueness |
| mission / description | Nonblank, 5-1000 characters after trimming |
| tags | Required array, 0-10 entries; each non-null, nonblank, 1-40 characters after trimming |
| ownerId | Positive integer, must refer to an existing organizer |

POST and PUT require every editable field. PUT replaces the full editable state. PATCH validates supplied fields and preserves omitted fields; **explicit null is rejected with 400**. `{}` is a valid no-op, and `{"tags":[]}` clears tags. PATCH DTO setters use Jackson `Nulls.FAIL` to distinguish missing fields from explicit null. Request tags use lists so the ten-entry limit applies before duplicates are removed. Stored tags and emails are lowercase; text is trimmed. Tag search matches a complete tag case-insensitively, not a substring.

`@Valid` validates write DTOs. Jakarta constraints and a custom `@TrimmedText` constraint validate fields and nested tags. Method parameter constraints validate paths and query parameters. Services additionally validate inputs for non-HTTP callers. Numeric coercions such as a fractional owner ID are rejected.

## Routes

| HTTP | Path | Result |
|---|---|---|
| POST | /api/profiles | Create profile, 201 |
| GET | /api/profiles | Profile page, 200 |
| GET | /api/profiles/{id} | Profile, 200 |
| PUT | /api/profiles/{id} | Replace profile, 200 |
| PATCH | /api/profiles/{id} | Patch profile, 200 |
| GET | /api/profiles/search?tag=environment | Profile page, 200 |
| POST | /api/listings | Create listing, 201 |
| GET | /api/listings | Listing page, 200 |
| GET | /api/listings/{id} | Listing, 200 |
| PUT | /api/listings/{id} | Replace listing, 200 |
| PATCH | /api/listings/{id} | Patch listing, 200 |
| GET | /api/listings/search?tag=cleanup | Listing page, 200 |
| GET | /api/listings/by-owner/{ownerId} | Owner's listing page, 200 |

All collection routes accept `page` (default 0, minimum 0) and `size` (default 10, range 1-100). Search requires a nonblank `tag`, 1-40 characters after trimming. All path IDs must be positive. An unknown positive owner ID returns 404 even if there are no listings.

Example: `GET /api/listings/search?tag=CLEANUP&page=0&size=2`
```json
{
  "content": [],
  "page": 0,
  "size": 2,
  "totalElements": 0,
  "totalPages": 0,
  "first": true,
  "last": true
}
```

Pagination happens in the database with `Pageable`, ordered by generated ID ascending. Search/owner filters run before pagination. JPQL uses bound parameters and distinct count queries. An out-of-range page returns 200 and empty content while retaining correct totals. With zero matches, both first and last are true. For a nonempty result set, an out-of-range page has first=false and last=true.

## Errors and transactions

`GlobalExceptionHandler` uses `@RestControllerAdvice`. Responses have exactly these fields:
```json
{
  "status": 400,
  "message": "Validation failed",
  "path": "/api/listings",
  "errors": {"title": "must be nonblank and have 2 to 100 characters after trimming"}
}
```

Validation and malformed requests return 400 with field/parameter details. Custom runtime exceptions map to 404 (missing organizer/shift), 409 (duplicate profile email) and 400 (invalid service input). Non-field errors use `{}`. Framework HTTP errors retain their status, including 405 and 415. Unexpected exceptions are logged server-side and return 500 with `Internal server error` and `{}`; internal exception details are not exposed.

Services are transactional: failed updates roll back all modifications. Email checks give useful conflict messages; a database unique constraint also enforces uniqueness on normalized email values. Database unique-violation errors are translated into `DuplicateOrganizerProfileEmailException`.

## Sample requests and verification

POST `/api/profiles` with Content-Type application/json:
```json
{"organizationName":"River Cleanup Collective","email":"river-team@example.test","mission":"Organizes riverside cleanups","tags":["environment"]}
```
Use the returned ID in POST `/api/listings`:
```json
{"title":"Riverside sorting shift","description":"Saturday 09:00 at the east entrance","tags":["cleanup"],"ownerId":1}
```

Use [the complete request checklist](docs/request-checklist.md) for successful operations, invalid data, paging, errors and restart checks. `mvnw.cmd clean verify` runs API, validation, pagination, rollback, safe-error and persistence tests. The unexpected-error test mocks the service in the test context; no deliberate failure endpoint exists in the application.

## Scope and submission

This repository contains the evolving lab project. Authentication, volunteer sign-ups, event publishing, capacity and cancellations remain outside Lab 03.

Repository: https://github.com/adiityaa09/springboot-lab

Submitted Lab 02 commit (preserved): `830937775bdd4bab7f91d4604900f78fb278af0d`. To inspect Lab 02 without changing this working copy, open that commit on GitHub.

For Lab 03, submit the full **new pushed commit hash** from `git rev-parse HEAD`, the current repository URL, and your official name/SST email/roll number. Ensure the instructor has repository access.

## Verified results

Local `mvnw.cmd -B clean verify`: **BUILD SUCCESS**, 29 tests, zero failures/errors/skips. Coverage includes both resource lifecycles, all five paginated routes, distinct search counts, ordering, empty/out-of-range pages, trimmed validation boundaries, explicit-null PATCH rejection, malformed requests, 405/415 preservation, transactional rollback, safe simulated 500 responses and persistence across restart. The executable JAR was packaged successfully. Automated tests use H2; PostgreSQL support is retained, but this Lab 03 run did not independently exercise a PostgreSQL server with local credentials.
