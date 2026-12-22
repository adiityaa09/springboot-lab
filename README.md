# Volunteer Shift Hub - Spring Boot Lab 02

A REST API for organizer profiles and their volunteer shift listings. Java 21, Spring Boot 3.5.8, Spring Data JPA and a persistent relational H2 database.

## Setup

Install JDK 21 and set JAVA_HOME to the JDK directory. Maven is downloaded automatically by the included wrapper on first use (internet required).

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
API base URL: `http://localhost:8080`. Alternatively build with `./mvnw package` and run `java -jar target/volunteer-shift-hub-0.0.1-SNAPSHOT.jar`.

## Database

No separate database installation is needed. Default JDBC URL: `jdbc:h2:file:./data/volunteer-shift-hub`, username `sa`, empty password. Hibernate creates/updates the schema. Data is stored in the ignored `data/` directory and survives application restarts. Run from the same working directory to reuse it. Stop the application before opening the same database elsewhere. Override `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` if needed (a different database vendor also requires its JDBC driver). Tests use isolated databases and never modify normal application data.

## API and DTO decisions

Base package: `edu.sst.volunteershifthub`. Each module has its own controller, service, repository, entity, and four separate request/response DTOs. Controllers return DTOs, never entities.

Profile fields: `organizationName`, `email`, `mission`, `tags` (array of strings). Listing fields: `title`, `description` (includes meeting details), `tags`, `ownerId`. Responses additionally contain generated `id`. A listing has a mandatory persisted many-to-one organizer relationship.

POST and PUT require all editable fields; tags may be an empty array. Text must be nonblank and at most 4000 characters; each tag is nonblank and at most 100 characters. Email must be valid and unique without regard to case. Owner IDs must be positive and refer to an existing profile. Emails and tags are trimmed and stored lowercase; other text is trimmed. Tag queries match a complete tag case-insensitively and return distinct records.

PATCH updates only non-null fields. Both omitted fields and explicit JSON `null` leave the existing value unchanged. An empty tags array clears tags. Empty text is rejected. PUT replaces the full editable state, while the generated ID remains unchanged. Reassigning a listing checks the new owner exists. Email uniqueness is also enforced by the database for concurrent writes.

| HTTP | Path | Result |
|---|---|---|
| POST | /api/profiles | Create profile, 201 |
| GET | /api/profiles | All profiles, 200 |
| GET | /api/profiles/{id} | Profile, 200 |
| PUT | /api/profiles/{id} | Replace profile, 200 |
| PATCH | /api/profiles/{id} | Patch profile, 200 |
| GET | /api/profiles/search?tag=environment | Matching profiles, 200 |
| POST | /api/listings | Create listing, 201 |
| GET | /api/listings | All listings, 200 |
| GET | /api/listings/{id} | Listing, 200 |
| PUT | /api/listings/{id} | Replace listing, 200 |
| PATCH | /api/listings/{id} | Patch listing, 200 |
| GET | /api/listings/search?tag=cleanup | Matching listings, 200 |
| GET | /api/listings/by-owner/{ownerId} | Owner's listings, 200 |

Invalid input returns 400, missing records/owners 404, and conflicting emails 409. Empty lists/searches return `[]`. Existing owners with no listings return `[]`; unknown owners return 404. Errors use Spring Boot's built-in handling; no global error handler is added.

## Sample requests

Use `Content-Type: application/json` for writes. Create a profile with POST `/api/profiles`:
```json
{"organizationName":"River Cleanup Collective","email":"river-team@example.test","mission":"Organizes riverside cleanups","tags":["environment"]}
```
Use its returned `id` as `ownerId` in POST `/api/listings`:
```json
{"title":"Riverside sorting shift","description":"Saturday 09:00 at the east entrance","tags":["cleanup"],"ownerId":1}
```
GET `/api/profiles/search?tag=ENVIRONMENT`, GET `/api/listings/search?tag=CLEANUP`, then GET `/api/listings/by-owner/1` (substitute the returned owner ID).

PATCH `/api/listings/1` with `{"title":"Updated sorting shift"}`; description, tags and owner must remain unchanged. PUT uses the complete POST body for the corresponding resource.

See [request checklist](docs/request-checklist.md) for repeatable manual verification.

## Scope

This submission implements Lab 02. Event publishing, sign-ups, capacity, cancellations, authentication and pagination belong to later labs/the final project and are excluded by the Lab 02 brief.

## Submission

Repository: https://github.com/adiityaa09/springboot-lab2

Use `git rev-parse HEAD` for the full evaluation commit hash and ensure that commit is pushed. Enter your full name, SST email and roll number exactly as recorded by SST. Confirm the instructor can access this repository.

## Verification results

Verified locally with JDK 21 using `mvnw.cmd -B clean verify`: BUILD SUCCESS. Five automated tests passed with zero failures/errors: four API integration scenarios covering both resource lifecycles, validation, conflicts, searches and owner lookups; one persistence test that shuts down and reopens the application against the same temporary file-backed database and verifies both records, the owner relationship and tags. The executable Spring Boot JAR was built successfully. GitHub Actions runs the same verification on pushes and pull requests.

## PostgreSQL and VS Code

A PostgreSQL JDBC driver and optional `postgres` Spring profile are included. Follow [the VS Code/PostgreSQL setup guide](docs/vscode-postgresql.md) to create the local database and run using your own credentials. H2 remains the default for convenient setup and isolated automated tests. Existing H2 data is not migrated automatically.
