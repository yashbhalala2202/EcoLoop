# EcoLoop local setup guide

This guide covers the current repository foundation: the Spring Boot backend,
React/Vite frontend, and FastAPI AI service. Use three terminal windows to run
all services together.

## Prerequisites

- Git
- Java 17 and Maven 3.9+
- Node.js 20.19+ or 22.12+, with npm
- Python 3.11+ and pip
- Windows PowerShell examples below; adapt paths for another shell/OS
- MySQL 8 only when using the backend's persistent local profile

Docker is optional. MySQL is required to run the backend as a standalone
development service; backend tests use an in-memory H2 database.

## Clone and prepare dependencies

```powershell
git clone https://github.com/yashbhalala2202/EcoLoop.git
Set-Location EcoLoop

py -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r ai-service\requirements.txt

Set-Location frontend
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
npm ci
Set-Location ..
```

The root `.gitignore` excludes `.venv`; the frontend ignores `.env`. Keep local
credentials and environment files out of commits.

Maven downloads backend dependencies the first time you run its Maven command.
The frontend lockfile and AI service `requirements.txt` make their installs
reproducible.

## Run the services

### 1. Backend

Start MySQL, create/use the `ecoloop` database, and configure credentials only
in your local environment or ignored
`backend\src\main\resources\application-local.properties`. Set `DB_USERNAME`,
`DB_PASSWORD`, `JWT_SECRET`, and optionally `DB_URL` in the IntelliJ run
configuration environment variables. Generate a private 32-byte JWT secret in
PowerShell and copy its Base64 output directly into the run configuration (do
not share or commit it):

```powershell
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
$bytes = New-Object byte[] 32
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
$rng.Dispose()
```

Set `AUTH_COOKIE_SECURE=false` for local HTTP development. Set it to `true`
behind HTTPS in a deployed environment.

#### Cross-test from a mobile device on your LAN

For a phone to reach a development server on your computer, use the computer's
LAN address rather than `localhost`. Run Vite with
`npm run dev -- --host 0.0.0.0`, set the ignored `frontend\.env` value
`VITE_API_BASE_URL` to the backend's reachable URL, and configure
`APP_CORS_ALLOWED_ORIGINS` in the backend environment to a comma-separated list
of exact frontend origins (for example,
`http://localhost:5173,https://192.168.1.10:5173`). Do not use `*`; credentialed
CORS only accepts explicit origins. Allow the frontend/backend ports through
the computer's firewall only on a trusted network.

Browser geolocation requires a secure context. For real phone GPS testing, serve
the frontend and backend over HTTPS using a locally trusted certificate whose
subject alternative names include the computer's LAN address, and set
`AUTH_COOKIE_SECURE=true`. Configure `VITE_API_BASE_URL` with the HTTPS backend
URL and include the HTTPS frontend origin in `APP_CORS_ALLOWED_ORIGINS`.
Install/trust the local certificate on the test phone as well as the computer.
Keep certificate and private-key files out of the repository; this project does
not generate or commit developer-specific TLS certificates.

To create the initial admin account, configure these additional IntelliJ
environment variables: `ADMIN_BOOTSTRAP_ENABLED=true`, `ADMIN_EMAIL`,
`ADMIN_PASSWORD`, and optionally `ADMIN_FULL_NAME`. The password must meet the
same strength requirements as a user password. The app creates the account
only when that email is unused; if the email belongs to a non-admin account,
startup fails rather than silently elevating its privileges. Keep the admin
password private and disable bootstrap after initial setup if it is no longer
needed. Regular public registration accepts only citizen and collector roles.

The backend uses 15-minute signed access tokens and a 7-day refresh cookie. The
refresh token is HttpOnly, stored hashed in the database, and rotated on use.
Flyway applies the V1-V4 migrations automatically.

Password reset tokens are random, stored only as SHA-256 hashes, expire after
15 minutes, and are single-use. In the `local`, `dev`, and `test` profiles the
backend logs the reset link; set `app.auth.password-reset.frontend-url` (or
`APP_AUTH_PASSWORD_RESET_FRONTEND_URL`) if the frontend is not at
`http://localhost:5173`. Reset links are never logged outside those profiles.
SMTP delivery is not configured yet, so password-reset requests in other
profiles return HTTP 503 until an email delivery provider is added. Do not
enable reset-link logging in production.

`PUT /api/v1/users/me/password` requires the current password and an access
token. It revokes all active refresh sessions, clears the current refresh
cookie, and requires signing in again. A password reset also revokes all refresh
sessions; existing access tokens remain valid until their 15-minute expiry.

```powershell
mvn -f backend\pom.xml spring-boot:run
```

Never put real credentials in tracked files.

The backend tests use H2 and do not require MySQL credentials. To build and run
those tests without starting a persistent backend server, use the commands in
[Build and test](#build-and-test).

#### Cloudinary image uploads

Image uploads require a Cloudinary account. Set `CLOUDINARY_CLOUD_NAME`,
`CLOUDINARY_API_KEY`, and `CLOUDINARY_API_SECRET` in the backend process
environment, or map them in the ignored
`backend\src\main\resources\application-local.properties`. Never add real
credentials to tracked files or prefix these variables with `VITE_`.

The backend downloads the Cloudinary Java SDK through Maven. The authenticated
`POST /api/v1/uploads/image` endpoint accepts a multipart field named `file`
with one JPG, PNG, or WebP image up to 5 MB. It returns `secureUrl` and
`publicId`. The matching authenticated `DELETE /api/v1/uploads/image?publicId=...`
deletes only an image uploaded by the current account. The frontend's reusable
`ImageUploader` supports selecting multiple files and uploads them one at a
time.

Without all three Cloudinary variables, the backend still starts, but upload
requests return HTTP 503 with a configuration message.

#### Submit a waste report

Sign in as a citizen, open the citizen dashboard or **My reports**, and choose
**Report waste**. The four-step form uploads 1–5 photos, lets you select a map
pin or use browser GPS, shows the reported accuracy when GPS is used, and
submits the location, optional address, and description. On mobile, the photo
picker accepts JPG/PNG/WebP and requests the rear camera where the browser
supports the capture hint.

Photo upload requires the Cloudinary configuration above. The report API also
checks that every submitted Cloudinary URL and public ID belong to the signed-in
citizen. The authenticated `POST /api/v1/reports` endpoint accepts an `images`
array of `{ "secureUrl": "...", "publicId": "..." }` objects, coordinates,
optional address, and optional description. Coordinates are range-validated,
the daily limit is 10 reports per citizen using UTC day boundaries, and a
successful report starts in `SUBMITTED` status with an initial status-history
entry. Existing V1 schema tables are used, so this feature adds no migration.
The previously reported V3 checksum mismatch in some local databases remains
unrelated and can still prevent backend startup; resolve that existing issue
before manual end-to-end testing rather than repairing or resetting data blindly.

Address lookup uses the authenticated
`GET /api/v1/geo/reverse?lat=...&lng=...` endpoint. Area search uses
`GET /api/v1/geo/search?q=...`, which returns up to five display names and
coordinates; selecting a result recenters the map and moves its pin. The
previous `/api/v1/locations/reverse-geocode?latitude=...&longitude=...` route
remains available for compatibility.

Both endpoints call OpenStreetMap Nominatim from the server. Reverse lookups
cache coordinates rounded to five decimal places, and searches cache normalized
queries, each in memory for 24 hours. They share a one-request-per-second
outbound limit within each backend instance. The default identifying User-Agent
is `EcoLoop/1.0`; optionally set `APP_GEOCODING_USER_AGENT` to include a project
contact. The Nominatim
reverse and search URLs can be overridden with `APP_GEOCODING_ENDPOINT` and
`APP_GEOCODING_SEARCH_ENDPOINT`. No API key or extra local dependency is needed.
Nominatim is an external service and may be unavailable; the form displays an
error and still allows a manually entered address or direct map selection.

The Postman collection includes reverse-geocode, location-search, and
create-report requests.
Upload two images first; the upload test scripts save the returned URLs and
owner-scoped public IDs into the local environment. Then run reverse geocoding
or location search and create the report. Set `latitude` and `longitude` to
the intended point.

### 2. Frontend

In another terminal, from the repository root:

```powershell
Set-Location frontend
npm run dev
```

Vite starts at `http://localhost:5173`. The `.env` file uses
`VITE_API_BASE_URL=http://localhost:8080/api/v1`. Registration, login, profile
management, and citizen waste-report submission are available. Report browsing,
collector workflows, and admin operations remain in-progress sprint features.

### 3. AI service

In a third terminal, from the repository root:

```powershell
.\.venv\Scripts\Activate.ps1
Set-Location ai-service
uvicorn main:app --reload
```

The service listens at `http://127.0.0.1:8000`; interactive API documentation
is at `http://127.0.0.1:8000/docs`. `/classify`, `/severity`, and
`/duplicate-check` currently return clearly marked mock responses, not model
predictions.

If PowerShell blocks virtual-environment activation, run Uvicorn through the
environment directly from `ai-service`:

```powershell
..\.venv\Scripts\python.exe -m uvicorn main:app --reload
```

## Verify the setup

With the backend and frontend running, and the AI service running in its own
terminal, from a fourth PowerShell window:

```powershell
Invoke-RestMethod http://localhost:8080/api/v1/health
Invoke-RestMethod http://localhost:8000/health
Invoke-WebRequest http://localhost:5173 -UseBasicParsing
Invoke-WebRequest http://localhost:8000/docs -UseBasicParsing
```

Expected results: backend and AI health endpoints return JSON with HTTP 200;
the frontend and AI docs return HTTP 200. Open
`http://localhost:5173/citizen/dashboard`,
`http://localhost:5173/collector/dashboard`, and
`http://localhost:5173/admin/dashboard` to verify the role placeholders.

## Build and test

Run these commands from the repository root:

```powershell
mvn -B -f backend\pom.xml verify

Push-Location frontend
npm ci
npm run build
Pop-Location

.\.venv\Scripts\python.exe -m pytest ai-service\test_main.py -q
```

## Cross-machine setup record

Both developers should follow this guide on their own machines and confirm the
three service health checks before sprint review. Record any machine-specific
issues here or in the sprint review notes; a successful setup on one machine
does not verify the other developer's laptop. Each developer needs their own
MySQL credentials to run the backend outside its H2-backed test suite.

| Developer | Status |
| --- | --- |
| Yash | Frontend and AI service local smoke checks passed; backend Maven/H2 tests passed. Standalone backend needs configured MySQL credentials and a private `JWT_SECRET`. |
| Vihan | Pending independent setup and smoke test. |
