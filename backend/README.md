# EcoLoop Backend

Spring Boot REST API using Java 17, Maven, Spring Data JPA, Spring Security, and MySQL.

## Run from IntelliJ IDEA

1. Open the repository root or `backend/pom.xml` in IntelliJ IDEA.
2. Set the Project SDK to Java 17 and import the Maven project. The local project SDK setting is set to Java 17; if IntelliJ does not have an SDK named `17`, select the installed Temurin JDK 17 in Project Structure.
3. Ensure MySQL is running and create/use the `ecoloop` database. The JDBC URL enables database creation for a local MySQL account that has permission.
4. Configure `DB_USERNAME`, `DB_PASSWORD`, and a private Base64 `JWT_SECRET` in the run configuration environment. Use `AUTH_COOKIE_SECURE=false` for local HTTP.
5. Run `com.ecoloop.backend.EcoLoopBackendApplication`.
6. Open `http://localhost:8080/api/v1/health` and `http://localhost:8080/swagger-ui.html`.

The committed `application.properties` contains local defaults and environment-variable overrides. `src/main/resources/application-local.properties` is ignored by Git and may contain developer-specific overrides; do not commit credentials.

Registration and login are available under `/api/v1/auth`. Access JWTs expire after 15 minutes; refresh tokens last 7 days, are sent only as an HttpOnly cookie, and are stored hashed and rotated by the server.

Citizens can submit reports with `POST /api/v1/reports` after uploading 1–5
photos through `POST /api/v1/uploads/image`. The API stores the coordinates,
optional address and description, the photo references, and the initial
`SUBMITTED` status history. Authenticated `GET /api/v1/geo/reverse?lat=...&lng=...`
and `GET /api/v1/geo/search?q=...` proxy OpenStreetMap Nominatim. Reverse
coordinates and normalized search queries are cached in memory for 24 hours;
both operations share a per-backend-instance one-request-per-second outbound
limit and identifying User-Agent. The previous
`/api/v1/locations/reverse-geocode` route remains available for compatibility.
Citizens can view their own report history with
`GET /api/v1/reports/my?status=OPEN&page=0&size=20`; `status` is optional,
pages are zero-based, and page sizes are limited to 100. The paginated response
includes report details, ordered image URLs, and page metadata. The authenticated
identity determines report ownership; clients cannot request another user's reports.
`GET /api/v1/reports/{id}` returns the report's location, ordered photo gallery,
chronological status history, and assigned collector summary to its owner only;
the collector summary is `null` until a task is accepted.
Owners can cancel reports before assignment with
`PUT /api/v1/reports/{id}/cancel` and a non-blank `reason` (up to 500 characters).
Cancellation is limited to `SUBMITTED`, `AI_PROCESSED`, or `OPEN` reports;
later status transitions return `409 Conflict` and record the reason in history.
See [the local setup guide](../docs/setup.md) for the full flow and
Cloudinary/geocoding configuration.

Role-based route protection is enabled for `/api/v1/citizen/**`, `/api/v1/collector/**`, and `/api/v1/admin/**`. To seed an initial admin, explicitly set `ADMIN_BOOTSTRAP_ENABLED=true`, `ADMIN_EMAIL`, and a strong `ADMIN_PASSWORD` in the local run configuration. Public registration cannot create admin users. See [the setup guide](../docs/setup.md) for details.

Credentialed CORS uses the exact origins listed in `APP_CORS_ALLOWED_ORIGINS`;
the default is `http://localhost:5173`. Set a comma-separated allowlist for
additional local browser origins. Wildcard origins are rejected.

## Build and test

From the repository root:

```shell
mvn -f backend/pom.xml verify
```

Tests use an in-memory H2 database and do not require a running MySQL server. The local application profile uses MySQL and requires `DB_USERNAME` and `DB_PASSWORD`.

## Database schema and migrations

Flyway applies versioned SQL migrations from `src/main/resources/db/migration` before Hibernate validates the schema. V1 creates the initial 12 tables, including report, report-image, and report-status-history tables; V2 adds profile fields, and V3/V4 add hashed refresh and password-reset tokens. `ddl-auto=validate` prevents Hibernate from silently modifying a migrated database. The test profile applies all migrations to a fresh in-memory H2 database in MySQL compatibility mode.

The schema uses one `role` column on `users` (one platform role per account), a separate collector profile, and append-only EcoPoints and wallet ledgers. Task offers are represented as one task row per report/collector pair. See [the ERD](../docs/erd.png), [its editable Mermaid source](../docs/erd.mmd), and [the schema design notes](../docs/schema-v1.md).

## API security and CORS

The health endpoint and OpenAPI documentation are public so local setup can be checked. Other API paths require authentication and return 401 until JWT authentication is added in the authentication sprint. CORS allows the Vite development origin `http://localhost:5173`.
