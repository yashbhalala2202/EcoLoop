# EcoLoop GitHub Issue Drafts

These are drafts only; this session cannot create GitHub issues. Create the repository labels and milestones before importing the issues.

## Repository setup

**Milestones:** Sprint 0 through Sprint 8.

**Label names used below:** `frontend`, `security`, `backend`, `docs`, `testing`, `devops`, `feature`, `ai-service`, `database`, `bug`, `chore`, `spike`, `P0-critical`, `P1-high`, `P2-medium`, `P3-low`, `sprint-0` through `sprint-8`, `role-citizen`, `role-collector`, `role-admin`.

The source contains inconsistent priority spellings (`critical`, `high`, `medium`, `P0critical`, `P1`, etc.) and misplaced labels; drafts normalize these to the canonical labels above. `Yash` is `@yashbhalala2202` from the supplied repository URL. Vihan's GitHub handle was supplied as a placeholder, so the assignee/reviewer is identified by display name until that handle is known.

## Shared Definition of Done

Append this checklist to each issue body:

- [ ] Code compiles and runs locally from IntelliJ IDEA.
- [ ] Backend work includes validated DTOs, service-layer logic, service unit tests, and an integration test for the main endpoint.
- [ ] Frontend work is mobile-first and handles loading, empty, and error states.
- [ ] Endpoints are documented in the Postman collection under `docs/postman/`.
- [ ] No secrets are committed; use git-ignored `application-local.properties` and `.env`.
- [ ] PR is reviewed and manually tested by the other developer.
- [ ] All issue acceptance criteria are checked.

---

## Sprint 0 — Foundation

### [S0-01] Initialize monorepo, branching rules and PR/issue templates
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 0  
**Labels:** `devops`, `chore`, `P0-critical`, `sprint-0`

Create the repository structure and establish the team workflow.

**Tasks**
- [ ] Create `backend`, `frontend`, `ai-service`, and `docs` folders.
- [ ] Add root README, Java/Node/Python/IntelliJ `.gitignore`, and `.editorconfig`.
- [ ] Protect `main` and `develop`; require PRs and one approval.
- [ ] Add `.github/pull_request_template.md` with the Definition of Done.
- [ ] Add feature and bug issue templates.
- [ ] Create the labels and milestones specified in the project setup reference.

**Acceptance criteria**
- [ ] Both developers can clone, branch, and open a PR requiring review.

### [S0-02] Bootstrap Spring Boot backend project in IntelliJ IDEA
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 0  
**Labels:** `backend`, `chore`, `P0-critical`, `sprint-0`

Create the Java 17/Maven Spring Boot backend foundation.

**Tasks**
- [ ] Add Web, JPA, Security, Validation, MySQL Driver, Lombok, DevTools, and Actuator dependencies.
- [ ] Create `config`, `controller`, `service`, `repository`, `entity`, `dto`, `exception`, `security`, and `util` packages.
- [ ] Configure `application.properties` and git-ignored `application-local.properties`.
- [ ] Implement a global exception handler with `{timestamp, status, error, message, path}`.
- [ ] Configure CORS for `http://localhost:5173`.
- [ ] Add `GET /api/v1/health` and enable Swagger/OpenAPI.

**Acceptance criteria**
- [ ] App starts from IntelliJ and `/api/v1/health` returns 200.
- [ ] Swagger UI is reachable.

### [S0-03] Design MySQL schema v1 and set up Flyway migrations
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 0  
**Labels:** `database`, `backend`, `P0-critical`, `sprint-0`

Establish the initial relational schema and migration.

**Tasks**
- [ ] Add Flyway and create `V1__init.sql`.
- [ ] Create tables for users, roles (or role column), collector profiles, waste reports, report images, report status history, tasks, task proofs, EcoPoints ledger, wallet transactions, payments, notifications, and complaints.
- [ ] Add indexes for waste-report latitude/longitude, status, user ID, and collector ID.
- [ ] Export the ER diagram to `docs/erd.png`.

**Acceptance criteria**
- [ ] A fresh database is built using the V1 migration.
- [ ] Yash reviews and approves the ERD.

### [S0-04] Bootstrap React + Vite + Tailwind frontend
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 0  
**Labels:** `frontend`, `chore`, `P0-critical`, `sprint-0`

Create the React frontend foundation.

**Tasks**
- [x] Create a JavaScript Vite/React app and install Tailwind, React Router, Axios, Leaflet, and React-Leaflet.
- [x] Create `api`, `components`, `pages`, `layouts`, `context`, `hooks`, `routes`, and `utils` folders.
- [x] Configure an Axios instance using `VITE_API_BASE_URL` and add a JWT-interceptor placeholder.
- [x] Add Public, Citizen, Collector, and Admin layouts with role-specific dashboard routes.
- [x] Add green eco theme tokens and reusable Button, Input, Card, Modal, Toast, and Loader components.

**Acceptance criteria**
- [x] `npm run dev` starts and placeholder routes respond for the public, citizen, collector, and admin paths.

### [S0-05] Bootstrap FastAPI AI service
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 0  
**Labels:** `ai-service`, `chore`, `P0-critical`, `sprint-0`

Create the initial Python AI service.

**Tasks**
- [x] Create `ai-service` with FastAPI, Uvicorn, Pillow, NumPy, `requirements.txt`, and virtual-environment instructions.
- [x] Add `GET /health`.
- [x] Add mock `POST /classify`, `/severity`, and `/duplicate-check` endpoints.
- [x] Define Pydantic request/response schemas.
- [x] Add a Dockerfile (recommended).

**Acceptance criteria**
- [x] `uvicorn main:app --reload` runs and `/docs` exposes the stub endpoints.

**Implementation delivered**
- FastAPI app with health check and mock classification, severity, and duplicate-check endpoints.
- Validated Pydantic request/response schemas with URL, enum, coordinate, confidence, and image-count constraints.
- Runtime/test dependencies, Windows virtual-environment instructions, Dockerfile, and `.dockerignore`.
- Endpoint tests covering expected stub responses and invalid input rejection.

**Validation**
- [x] `.\.venv\Scripts\python.exe -m pytest ai-service\test_main.py -q` — 6 passed.
- [x] `.\.venv\Scripts\python.exe -m pip check` — no broken requirements.
- [x] Live service smoke test: `/health`, `/docs`, and `/openapi.json` returned HTTP 200; `/duplicate-check` returned the documented stub shape.
- [ ] Docker image build/run (Docker Desktop daemon is not running).

### [S0-06] Add CI workflow (build and test on PR)
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 0  
**Labels:** `devops`, `chore`, `P1-high`, `sprint-0`

Add PR CI for each service.

**Tasks**
- [x] Add GitHub Actions jobs for backend (`mvn -B -f backend/pom.xml verify`), frontend (`npm ci` and `npm run build`), and AI service (`pytest`).
- [x] Run workflows on PRs targeting `develop` and `main`.

**Acceptance criteria**
- [ ] A PR displays three passing checks.

**Implementation delivered**
- Added `.github/workflows/ci.yml` with independent backend, frontend, and AI-service jobs, toolchain setup, dependency caching, and a manual dispatch option.
- Documented the CI checks in `docs/branching-strategy.md`.

**Local validation**
- [x] `mvn -B -f backend/pom.xml verify` — BUILD SUCCESS.
- [x] `npm ci` and `npm run build` from `frontend` — completed successfully.
- [x] `.\.venv\Scripts\python.exe -m pip install -r ai-service\requirements.txt` — requirements satisfied.
- [x] `.\.venv\Scripts\python.exe -m pytest ai-service -q` — 6 passed.
- [ ] GitHub PR checks have not run yet; the three-check acceptance criterion remains pending until this workflow runs on a PR.

### [S0-07] Cross-test foundation and write local setup guide
**Assignee:** Vihan and Yash · **Milestone:** Sprint 0  
**Labels:** `docs`, `testing`, `P1-high`, `sprint-0`

Cross-test the three-service local development setup and document gaps.

**Tasks**
- [ ] Each developer sets up the other developer's modules from scratch using only the documentation.
- [x] Fix setup gaps and write `docs/setup.md`.

**Acceptance criteria**
- [ ] All three services run on both developers' machines.

**Implementation delivered**
- Added `docs/setup.md` with Windows PowerShell prerequisites, dependency installation, per-service startup, health checks, build/test commands, and secret-handling guidance.
- Linked the local setup guide from the root README.
- Documented that the backend standalone app requires local MySQL credentials; Maven tests use H2 without those credentials.
- Added frontend and AI service smoke-check URLs and clarified that AI analysis routes are stubs.

**Local validation**
- [x] Maven backend verification passed; 7 tests passed, including the H2-backed health integration test.
- [x] Frontend `npm ci` and `npm run build` passed; Vite served `/` and citizen, collector, and admin dashboard routes with HTTP 200.
- [x] AI requirements were satisfied and all 6 tests passed; the live service health and `/docs` returned HTTP 200.
- [ ] Backend standalone health endpoint not verified because `DB_USERNAME` and `DB_PASSWORD` are unset on this laptop.
- [ ] Setup on the second developer's laptop is not verified; both-machine acceptance remains pending.

---

## Sprint 1 — Authentication and User Profiles

### [S1-01] Authentication: register, login, JWT, refresh (full stack)
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 1  
**Labels:** `security`, `feature`, `backend`, `frontend`, `P0-critical`, `sprint-1`, `role-citizen`, `role-collector`

Implement registration and token-based authentication for citizens and collectors (FR-AUTH-01, FR-AUTH-02).

**Tasks**
- [ ] Add User entity/repository and BCrypt password hashing.
- [ ] Implement `POST /api/v1/auth/register` with name, email, phone, password, and CITIZEN/COLLECTOR role.
- [ ] Implement login with 15-minute access and 7-day refresh tokens, plus refresh and logout endpoints.
- [ ] Add `JwtService`, `JwtAuthFilter`, and stateless `SecurityConfig`.
- [ ] Validate unique email, strong password, and phone format.
- [ ] Build register/login pages, role selector, form validation, AuthContext, and Axios JWT/401-refresh interceptor.
- [ ] Add logout and redirect behavior.

**Acceptance criteria**
- [ ] User can register, log in, and remain logged in after refresh.
- [ ] Invalid credentials show a clear error.
- [ ] Passwords are never returned in responses.

### [S1-02] Role-based access control and protected routes
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 1  
**Labels:** `security`, `feature`, `backend`, `frontend`, `P0-critical`, `sprint-1`

Enforce role authorization in APIs and frontend routes (FR-AUTH-03).

**Tasks**
- [ ] Add method security and `@PreAuthorize` checks for CITIZEN, COLLECTOR, and ADMIN.
- [ ] Seed a default admin user through a configuration property.
- [ ] Add ProtectedRoute and RoleRoute components and role-specific dashboard redirects.
- [ ] Add 401 and 403 pages.

**Acceptance criteria**
- [ ] Citizens cannot access collector/admin routes or APIs; API access returns 403.

### [S1-03] Forgot password and change password
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 1  
**Labels:** `feature`, `backend`, `frontend`, `P2-medium`, `sprint-1`

Implement secure password reset and authenticated password change (FR-AUTH-04).

**Tasks**
- [ ] Add `POST /api/v1/auth/forgot-password` with a time-limited token; log the reset link in development (SMTP optional).
- [ ] Add reset-password and `PUT /api/v1/users/me/password` endpoints.
- [ ] Build forgot, reset, and change-password screens.

**Acceptance criteria**
- [ ] Reset token expires after 15 minutes and cannot be reused.

### [S1-04] User profile management (full stack)
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 1  
**Labels:** `feature`, `backend`, `frontend`, `P1-high`, `sprint-1`

Allow users to view and edit their profile (FR-USER-01).

**Tasks**
- [x] Add `GET /api/v1/users/me` and `PUT /api/v1/users/me` for name, phone, address, city, and avatar URL.
- [x] Build a profile page with an edit form and avatar preview.

**Acceptance criteria**
- [x] Changes persist and appear in the navbar.

### [S1-05] Cloudinary upload service (reusable)
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 1  
**Labels:** `backend`, `frontend`, `feature`, `P0-critical`, `sprint-1`

Build reusable image upload support for later reporting and proof flows.

**Tasks**
- [x] Implement `CloudinaryService` upload/delete operations configured through environment variables.
- [x] Add `POST /api/v1/uploads/image` for multipart uploads, max 5 MB, jpg/png/webp only.
- [x] Build reusable ImageUploader with preview, multiple files, progress, and remove controls.

**Acceptance criteria**
- [x] Invalid type/oversized files are rejected with a clear message.
- [x] Successful uploads return secure URL and public ID.

### [S1-06] App shell: navbar, sidebar, dashboards skeleton and toasts
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 1  
**Labels:** `frontend`, `feature`, `P1-high`, `sprint-1`

Create the role-aware responsive app shell.

**Tasks**
- [x] Add responsive navbar, role-based sidebar items, and landing page.
- [x] Add citizen, collector, and admin dashboard skeletons.
- [x] Add global error boundary and toast notifications.

**Acceptance criteria**
- [x] Menus vary by role and work on mobile.

**Implementation delivered**
- Added role-specific desktop sidebars and accessible mobile navigation for citizen, collector, and admin workspaces.
- Updated the public header and landing page with responsive navigation and account entry points.
- Added role-specific dashboard summary and activity placeholders.
- Added a global React error boundary and dismissible, auto-expiring toast notifications.

**Verification**
- [x] `npm --prefix frontend run lint` — passed.
- [x] `npm --prefix frontend run build` — passed.

### [S1-07] Sprint 1 cross-testing and Postman collection
**Assignee:** Vihan and Yash · **Milestone:** Sprint 1  
**Labels:** `testing`, `docs`, `P1-high`, `sprint-1`

Cross-test Sprint 1 authentication, profile, and upload flows.

**Tasks**
- [ ] Test auth, profile, and upload flows against their acceptance criteria.
- [ ] Commit a Postman collection and environment under `docs/postman/`.

---

## Sprint 2 — Waste Reporting

### [S2-01] Create waste report with photos and location (full stack)
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 2  
**Labels:** `backend`, `frontend`, `feature`, `P0-critical`, `sprint-2`, `role-citizen`

Enable citizens to submit a waste report with 1–5 photos and a location (FR-REP-01).

**Tasks**
- [ ] Add WasteReport and ReportImage entities with coordinates, address, description, status, and creation time.
- [ ] Implement `POST /api/v1/reports` for 1–5 image URLs, lat/lng, address, and description.
- [ ] Validate coordinates and limit each user to 10 reports/day.
- [ ] Insert initial report status history.
- [ ] Reverse-geocode through server-side, cached OpenStreetMap Nominatim.
- [ ] Build a multi-step photo/location/details/review form with draggable Leaflet pin and current-location action.
- [ ] Autofill address from reverse geocoding and support mobile camera uploads.

**Acceptance criteria**
- [ ] New report has SUBMITTED status.
- [ ] Mobile browser camera upload works and location accuracy is shown.

### [S2-02] Reverse geocoding and location search helper
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 2  
**Labels:** `backend`, `frontend`, `feature`, `P2-medium`, `sprint-2`

Provide reusable address lookup and map search.

**Tasks**
- [ ] Add `GET /api/v1/geo/reverse?lat&lng` and `/api/v1/geo/search?q`.
- [ ] Follow Nominatim policy: User-Agent, caching, and throttling.
- [ ] Add a map search box that moves the map and pin.

**Acceptance criteria**
- [ ] Searching an area moves the map and pin to the result.

### [S2-03] Citizen report list with filters and pagination (full stack)
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 2  
**Labels:** `backend`, `frontend`, `feature`, `P0-critical`, `sprint-2`, `role-citizen`

Implement personal report history and status filtering (FR-REP-02).

**Tasks**
- [x] Add `GET /api/v1/reports/my?status=&page=&size=` with citizen-only ownership, status filtering, and bounded pagination.
- [x] Build My Reports page with status chips, thumbnails, dates, and pagination, including loading, empty, and error states.

**Acceptance criteria**
- [x] A citizen can see only their own reports.

### Definition of Done
- [ ] Code compiles and runs locally from IntelliJ IDEA.
- [x] Backend service logic, unit tests, and main-endpoint integration tests are in place.
- [x] Frontend handles mobile layouts, loading, empty, and error states.
- [x] Endpoint is documented in the Postman collection under `docs/postman/`.
- [x] No secrets are included in the feature changes.
- [ ] PR is reviewed and manually tested by the other developer.
- [x] Acceptance criteria are verified by tests.

### [S2-04] Report detail page with status timeline and map
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 2  
**Labels:** `backend`, `frontend`, `feature`, `P1-high`, `sprint-2`

Expose report details and lifecycle history to its owner.

**Tasks**
- [x] Add owner-only `GET /api/v1/reports/{id}` with images, status history, location, and assigned collector summary.
- [x] Build report detail with a status timeline, image gallery, and small location map.

**Acceptance criteria**
- [x] Other citizens cannot access the report; return 403.

### Definition of Done
- [ ] Code compiles and runs locally from IntelliJ IDEA.
- [x] Backend service logic, unit tests, and main-endpoint integration tests are in place.
- [x] Frontend handles mobile layouts, loading, empty, and error states.
- [x] Endpoint is documented in the Postman collection under `docs/postman/`.
- [x] No secrets are included in the feature changes.
- [ ] PR is reviewed and manually tested by the other developer.
- [x] Acceptance criteria are verified by tests.

### [S2-05] Cancel report before assignment
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 2  
**Labels:** `backend`, `frontend`, `feature`, `P2-medium`, `sprint-2`

Allow cancellation only before assignment (FR-REP-03).

**Tasks**
- [x] Add owner-only `PUT /api/v1/reports/{id}/cancel`, allowed only in SUBMITTED, AI_PROCESSED, or OPEN, with a recorded reason.
- [x] Add a cancel button, confirmation modal, and required reason.

**Acceptance criteria**
- [x] Cancelling after ASSIGNED returns 409 with a clear message.

### Definition of Done
- [ ] Code compiles and runs locally from IntelliJ IDEA.
- [x] Backend service logic, unit tests, and main-endpoint integration tests are in place.
- [x] Frontend handles mobile layouts, loading, empty, and error states.
- [x] Endpoint is documented in the Postman collection under `docs/postman/`.
- [x] No secrets are included in the feature changes.
- [ ] PR is reviewed and manually tested by the other developer.
- [x] Acceptance criteria are verified by tests.

### [S2-06] Sprint 2 cross-testing
**Assignee:** Vihan and Yash · **Milestone:** Sprint 2  
**Labels:** `testing`, `P1-high`, `sprint-2`

Cross-test waste reporting and its failure cases.

**Tasks**
- [ ] Test report creation on desktop and mobile, including missing GPS, large images, and offline errors.

---

## Sprint 3 — AI Service

### [S3-01] AI waste classification model and endpoint
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 3  
**Labels:** `ai-service`, `feature`, `P0-critical`, `sprint-3`

Classify submitted waste images into the supported waste categories (FR-AI-01).

**Tasks**
- [ ] Select a suitable dataset and map labels to PLASTIC, ORGANIC, E_WASTE, CONSTRUCTION, HAZARDOUS, MIXED, and OTHER.
- [ ] Train/fine-tune a lightweight CNN (e.g. MobileNetV2) or use a pretrained model; save the artifact.
- [ ] Implement `POST /classify` accepting an image URL and returning class/confidence.
- [ ] Fall back to MIXED below a configurable confidence threshold.
- [ ] Document model, accuracy, and limitations in `docs/ai.md`.

**Acceptance criteria**
- [ ] Sample-image response time is under 3 seconds.
- [ ] Evaluation metrics are recorded.

### [S3-02] Severity and volume estimation
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 3  
**Labels:** `ai-service`, `feature`, `P1-high`, `sprint-3`

Estimate severity and approximate volume (FR-AI-02).

**Tasks**
- [ ] Implement `POST /severity` returning severity and estimated volume using image heuristics, image count, classification type, and hazardous-type weighting.
- [ ] Document scoring rules.

**Acceptance criteria**
- [ ] Same input produces deterministic output with severity LOW through CRITICAL.

### [S3-03] Spring Boot to FastAPI integration and async processing
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 3  
**Labels:** `backend`, `feature`, `P0-critical`, `sprint-3`

Integrate AI processing without blocking report creation.

**Tasks**
- [ ] Add `AiClientService` using WebClient or RestTemplate with timeouts and retry.
- [ ] Trigger asynchronous AI processing after report creation and save waste type, severity, and confidence.
- [ ] Transition report through SUBMITTED → AI_PROCESSED → OPEN when processing succeeds.
- [ ] If AI is unavailable, mark AI_PENDING and retry through a scheduled job.

**Acceptance criteria**
- [ ] Report creation succeeds while the AI service is offline.

### [S3-04] Show AI results in the UI
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 3  
**Labels:** `frontend`, `feature`, `P1-high`, `sprint-3`

Display AI classification and severity in report views.

**Tasks**
- [ ] Add waste-type and severity badges to report list and detail pages.
- [ ] Let citizens correct the waste type; persist as `userCorrectedType` for feedback.

**Acceptance criteria**
- [ ] Severity badges have distinct colors and accessible text labels.

### [S3-05] Duplicate report detection
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 3  
**Labels:** `ai-service`, `backend`, `feature`, `P0-critical`, `sprint-3`

Detect and link likely duplicate reports (FR-AI-03).

**Tasks**
- [ ] Find non-closed reports within 50 m from the last 7 days using Haversine distance.
- [ ] Implement `/duplicate-check` using perceptual hash or image-embedding similarity.
- [ ] Above threshold, mark DUPLICATE, set `parentReportId`, and notify citizen with existing-report link.
- [ ] Make thresholds configurable.
- [ ] Support “report anyway” with an admin-review flag.

**Acceptance criteria**
- [ ] Images of the same pile are linked while different piles are not.
- [ ] Citizen can choose to report anyway.

### [S3-06] Priority scoring for open reports
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 3  
**Labels:** `backend`, `feature`, `P1-high`, `sprint-3`

Calculate and expose a priority score for open reports (FR-AI-04).

**Tasks**
- [ ] Weight severity, hazardous waste type, report age, duplicate count, and proximity to sensitive places when available.
- [ ] Recalculate every 15 minutes and on relevant events.
- [ ] Persist `priorityScore` and expose priority sorting.

**Acceptance criteria**
- [ ] Older and more severe reports rank higher.

### [S3-07] Duplicate and priority UI
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 3  
**Labels:** `frontend`, `feature`, `P2-medium`, `sprint-3`

Expose duplicate options and report priority to users.

**Tasks**
- [ ] Show “Similar report found” at submission, with merge or continue options.
- [ ] Add a priority indicator to report lists.

**Acceptance criteria**
- [ ] Merge link displays the original report status.

### [S3-08] Sprint 3 cross-testing with sample image set
**Assignee:** Vihan and Yash · **Milestone:** Sprint 3  
**Labels:** `testing`, `ai-service`, `P1-high`, `sprint-3`

Validate AI classification, severity, and duplicate behavior.

**Tasks**
- [ ] Prepare 20 test images and record expected versus actual outputs in `docs/ai-test-results.md`.

---

## Sprint 4 — Collector Onboarding and Task Assignment

### [S4-01] Collector profile and verification submission (full stack)
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 4  
**Labels:** `backend`, `frontend`, `feature`, `P0-critical`, `sprint-4`, `role-collector`

Implement collector onboarding and verification (FR-COL-01).

**Tasks**
- [ ] Add CollectorProfile with vehicle details, service area, ID proof/selfie URLs, masked bank/UPI details, and PENDING/APPROVED/REJECTED status.
- [ ] Add `POST /api/v1/collectors/profile` and `GET /api/v1/collectors/me`.
- [ ] Build multi-step onboarding with document uploads.
- [ ] Show waiting-for-approval state and block task access until approved.

**Acceptance criteria**
- [ ] Unapproved collectors receive 403 from task APIs.

### [S4-02] Collector availability and service radius
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 4  
**Labels:** `backend`, `frontend`, `feature`, `P1-high`, `sprint-4`

Let verified collectors control availability and coverage (FR-COL-02).

**Tasks**
- [ ] Add availability endpoint for online/offline and radius 1–15 km.
- [ ] Add location updates, sent every 60 seconds while online.
- [ ] Add online toggle to collector dashboard.

**Acceptance criteria**
- [ ] Offline collectors never receive offers.

### [S4-03] Admin approval of collectors (minimal version)
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 4  
**Labels:** `backend`, `frontend`, `feature`, `P1-high`, `sprint-4`, `role-admin`

Allow admins to approve/reject collector applications (FR-ADM-01 partial).

**Tasks**
- [ ] Add pending collector listing and approve/reject endpoints with reason.
- [ ] Build a simple admin page with document preview.
- [ ] Create a notification record for approved collectors.

**Acceptance criteria**
- [ ] Approval generates a notification record for Sprint 6 display.

### [S4-04] Nearby task discovery and offer engine
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 4  
**Labels:** `backend`, `feature`, `P0-critical`, `sprint-4`

Find nearby verified online collectors and offer open tasks (FR-TASK-01).

**Tasks**
- [ ] Add Task entity linking report and collector, with status and offer/accept timestamps and payout.
- [ ] Query verified online collectors within radius using indexed bounding box then Haversine.
- [ ] Offer to the top three nearest collectors in report-priority order.
- [ ] Add `GET /api/v1/collector/tasks/nearby` for tasks inside collector radius.
- [ ] Calculate payout by severity and waste type from configurable rates.

**Acceptance criteria**
- [ ] Collector sees only tasks within their radius, sorted by priority then distance.

### [S4-05] Accept, reject and auto-reassign tasks
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 4  
**Labels:** `backend`, `feature`, `P0-critical`, `sprint-4`

Support atomic task acceptance, rejection, and timeout reassignment (FR-TASK-02).

**Tasks**
- [ ] Add accept endpoint with atomic first-accept-wins semantics and optimistic locking.
- [ ] Add reject endpoint with reason.
- [ ] Expire unaccepted offers after 10 minutes and offer to the next collector.
- [ ] Set report status to ASSIGNED on acceptance.

**Acceptance criteria**
- [ ] Concurrent accepts produce one winner and one 409 response.

### [S4-06] Collector task UI (full stack)
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 4  
**Labels:** `frontend`, `feature`, `P0-critical`, `sprint-4`, `role-collector`

Build the collector task discovery and management experience.

**Tasks**
- [ ] Add dashboard map/list with nearby tasks, distance, payout, and severity.
- [ ] Add task detail with photos and accept/reject actions.
- [ ] Add My Tasks views for assigned, in-progress, and completed tasks.
- [ ] Add Google Maps or OSM directions links.

**Acceptance criteria**
- [ ] UI works on mobile viewports.

### [S4-07] Sprint 4 cross-testing
**Assignee:** Vihan and Yash · **Milestone:** Sprint 4  
**Labels:** `testing`, `P1-high`, `sprint-4`

Cross-test the collector onboarding-to-assignment journey.

**Tasks**
- [ ] Test collector registration, admin approval, online availability, citizen report creation, and collector task acceptance.

---

## Sprint 5 — Task Execution, Verification and EcoPoints

### [S5-01] Task progress updates (on the way, started, collected)
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 5  
**Labels:** `backend`, `frontend`, `feature`, `P0-critical`, `sprint-5`, `role-collector`

Implement valid collector task progress transitions (FR-TASK-03).

**Tasks**
- [ ] Add `PUT /api/v1/collector/tasks/{id}/status` supporting ON_THE_WAY, ARRIVED, and IN_PROGRESS.
- [ ] Enforce the task state machine.
- [ ] Require collector within configurable 200 m to mark ARRIVED.
- [ ] Update citizen timeline.

**Acceptance criteria**
- [ ] Invalid transitions return 409.

### [S5-02] Before and after proof upload (full stack)
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 5  
**Labels:** `backend`, `frontend`, `feature`, `P0-critical`, `sprint-5`, `role-collector`

Capture auditable before/after cleanup evidence (FR-TASK-04).

**Tasks**
- [ ] Add proof endpoint for BEFORE/AFTER image URL, coordinates, and timestamp.
- [ ] Require at least one BEFORE and one AFTER proof before completion.
- [ ] Add camera capture input and side-by-side preview.
- [ ] Add task completion endpoint.

**Acceptance criteria**
- [ ] Task cannot complete without both proof types.
- [ ] Proof coordinates are stored for audit.

### [S5-03] Completion verification (AI plus citizen confirmation plus admin fallback)
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 5  
**Labels:** `ai-service`, `backend`, `frontend`, `feature`, `P0-critical`, `sprint-5`

Verify task completion using AI, citizen confirmation, and admin fallback (FR-VER-01).

**Tasks**
- [ ] Add AI `POST /verify-cleanup` comparing before/after photos and returning cleaned flag and score.
- [ ] Above threshold, transition to VERIFIED after a 24-hour citizen window; allow earlier/later confirm or dispute.
- [ ] Disputes create complaints and set DISPUTED for admin review.
- [ ] Build citizen before/after slider with Confirm/Dispute actions.

**Acceptance criteria**
- [ ] No payout or points are issued before VERIFIED.

### [S5-04] EcoPoints ledger and award rules
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 5  
**Labels:** `backend`, `feature`, `P0-critical`, `sprint-5`

Award and track EcoPoints for verified reports (FR-PTS-01).

**Tasks**
- [ ] Add EcoPointsLedger with user, points, reason, reference, and creation time; compute or cache balance.
- [ ] Configure severity-based points, first-report bonus, and duplicate/rejected penalty or zero.
- [ ] Make awards idempotent (one award per report).
- [ ] Add balance and history endpoints.

**Acceptance criteria**
- [ ] Points are awarded exactly once when report becomes VERIFIED.

### [S5-05] Citizen rewards UI
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 5  
**Labels:** `frontend`, `feature`, `P1-high`, `sprint-5`, `role-citizen`

Display EcoPoints and reward progress.

**Tasks**
- [ ] Add dashboard balance card, history table, and Bronze/Silver-style badges.

**Acceptance criteria**
- [ ] Balance updates after verification.

### [S5-06] Report reopen and failure handling
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 5  
**Labels:** `backend`, `feature`, `P2-medium`, `sprint-5`

Release abandoned or timed-out tasks back to the open pool.

**Tasks**
- [ ] If task is abandoned or remains in progress for 24 hours, return it to OPEN and record a collector rating penalty.
- [ ] Add collector rating field and update it after each task.

**Acceptance criteria**
- [ ] Released tasks reappear in nearby-task discovery.

### [S5-07] Sprint 5 cross-testing: end-to-end happy and dispute paths
**Assignee:** Vihan and Yash · **Milestone:** Sprint 5  
**Labels:** `testing`, `P1-high`, `sprint-5`

Cross-test task execution and verification.

**Tasks**
- [ ] Test the end-to-end successful collection and dispute paths, including proof, verification, points, and failure handling.

---

## Sprint 6 — Payments, Earnings and Notifications

### [S6-01] Collector wallet and earnings
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 6  
**Labels:** `backend`, `frontend`, `feature`, `P0-critical`, `sprint-6`, `role-collector`

Track collector earnings and wallet balances (FR-PAY-01).

**Tasks**
- [ ] Add WalletTransaction and idempotently credit payout when task becomes VERIFIED.
- [ ] Add wallet balance/pending/paid and date-filtered earnings endpoints.
- [ ] Build earnings page with totals and a simple chart.

**Acceptance criteria**
- [ ] Earnings match completed and verified tasks exactly.

### [S6-02] Razorpay test mode integration for payouts and payment records
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 6  
**Labels:** `backend`, `frontend`, `feature`, `P0-critical`, `sprint-6`

Integrate Razorpay test-mode payment/withdrawal records (FR-PAY-02).

**Tasks**
- [ ] Add Razorpay Java SDK with keys from environment variables.
- [ ] Add withdrawal request endpoint with a minimum amount.
- [ ] Let admins approve and create a test order/payout record; simulate if test-mode payouts are unavailable.
- [ ] Store Razorpay order ID, payment ID, and status.
- [ ] Verify webhook/endpoint signatures.
- [ ] Optionally support citizen tips through Razorpay Checkout.

**Acceptance criteria**
- [ ] A test payment completes with verified signature.
- [ ] Payments table records every attempt.

### [S6-03] In-app notification system
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 6  
**Labels:** `backend`, `frontend`, `feature`, `P0-critical`, `sprint-6`

Create in-app notifications for workflow events (FR-NOT-01).

**Tasks**
- [ ] Add Notification entity and `NotificationService.notify(userId, type, message, refId)`.
- [ ] Notify on duplicate, assignment, progress, completion, verification, points, collector approval/rejection, and payment status.
- [ ] Add list, mark-read, mark-all-read, and unread-count endpoints.
- [ ] Add bell dropdown with 30-second polling.

**Acceptance criteria**
- [ ] Each event creates exactly one notification for the correct user.

### [S6-04] EcoPoints redemption and leaderboard
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 6  
**Labels:** `backend`, `frontend`, `feature`, `P1-high`, `sprint-6`

Add reward redemption and leaderboard (FR-PTS-02).

**Tasks**
- [ ] Add admin-managed reward catalog for coupons, saplings, and donations.
- [ ] Add redemption endpoint with balance validation.
- [ ] Add monthly/all-time top-10 citizen and collector leaderboard.
- [ ] Build rewards and leaderboard pages.

**Acceptance criteria**
- [ ] Insufficient balance blocks redemption; ledger records the negative entry.

### [S6-05] Rating and feedback for collectors
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 6  
**Labels:** `backend`, `frontend`, `feature`, `P2-medium`, `sprint-6`

Collect citizen feedback after verification.

**Tasks**
- [ ] Allow citizen rating 1–5 and comment after verification.
- [ ] Show average rating on collector profile and use it in assignment ranking.

**Acceptance criteria**
- [ ] Only one rating is allowed per task.

### [S6-06] Sprint 6 cross-testing (payments and notifications)
**Assignee:** Vihan and Yash · **Milestone:** Sprint 6  
**Labels:** `testing`, `P1-high`, `sprint-6`

Cross-test wallet, test-mode payments, and notification events.

**Tasks**
- [ ] Verify payment attempts, signature validation, wallet reconciliation, and notification recipient/idempotency behavior.

---

## Sprint 7 — Admin Dashboard and Analytics

### [S7-01] Admin user and collector management (full stack)
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 7  
**Labels:** `backend`, `frontend`, `feature`, `P0-critical`, `sprint-7`, `role-admin`

Provide administrative user and collector controls (FR-ADM-01).

**Tasks**
- [ ] Add paginated/searchable users endpoint with role filter, suspend/reactivate, and activity summary.
- [ ] Extend collector management with documents, rating, earnings, and suspension views.
- [ ] Reject JWTs for suspended users.
- [ ] Add AuditLog recording actor, action, and timestamp.

**Acceptance criteria**
- [ ] Admin actions are audit logged.

### [S7-02] Complaint and dispute management
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 7  
**Labels:** `backend`, `frontend`, `feature`, `P0-critical`, `sprint-7`, `role-admin`

Support complaint intake, investigation, and resolution (FR-ADM-02).

**Tasks**
- [ ] Add complaint type/status model for DISPUTE, COLLECTOR_MISCONDUCT, FALSE_REPORT, OTHER and OPEN, IN_REVIEW, RESOLVED, REJECTED.
- [ ] Let citizens/collectors file complaints from report/task pages.
- [ ] Build admin filters, evidence view, and resolution actions: verify/pay, reject/withhold, or reassign.
- [ ] Trigger correct downstream status, points, and wallet effects.

**Acceptance criteria**
- [ ] Resolving in favor of collector releases payout and points exactly once.

### [S7-03] Admin operations overview: all reports and manual assignment
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 7  
**Labels:** `backend`, `frontend`, `feature`, `P1-high`, `sprint-7`, `role-admin`

Give admins operational control over reports.

**Tasks**
- [ ] Add report table with status/severity/type/date/area filters and CSV export.
- [ ] Allow manual assignment/reassignment, force-close, and reject.

**Acceptance criteria**
- [ ] Every status change is recorded in status history.

### [S7-04] Admin dashboard KPIs and charts
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 7  
**Labels:** `backend`, `frontend`, `feature`, `P0-critical`, `sprint-7`, `role-admin`

Provide administrative analytics (FR-ADM-03).

**Tasks**
- [ ] Add summary endpoint for total/open/in-progress/resolved reports, average resolution time, active collectors, payouts, and points issued.
- [ ] Add time series and breakdown by waste type and severity.
- [ ] Build KPI cards and charts with Recharts or Chart.js.

**Acceptance criteria**
- [ ] Date filters work and displayed counts match the database.

### [S7-05] Waste hotspot heatmap
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 7  
**Labels:** `backend`, `frontend`, `feature`, `P0-critical`, `sprint-7`, `role-admin`

Visualize waste-report hotspots by time period (FR-ADM-03).

**Tasks**
- [ ] Add hotspots endpoint with ~500 m grid clustering or top-N clusters, report counts, and dominant waste type.
- [ ] Add Leaflet heatmap (`leaflet.heat`) and cluster markers with time filter.
- [ ] Optionally flag cells with at least three reports in 30 days.

**Acceptance criteria**
- [ ] Heatmap updates with filters and clicking a cluster lists its reports.

### [S7-06] Payments tracking for admin
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 7  
**Labels:** `backend`, `frontend`, `feature`, `P1-high`, `sprint-7`, `role-admin`

Provide payment status and withdrawal oversight.

**Tasks**
- [ ] Add payments endpoint with status/date filters and totals, plus withdrawal approval queue.
- [ ] Build payments page with detail drawer and CSV export.

**Acceptance criteria**
- [ ] Payment totals reconcile with collector wallets.

### [S7-07] Admin reward catalog and configuration
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 7  
**Labels:** `backend`, `frontend`, `feature`, `P2-medium`, `sprint-7`, `role-admin`

Allow admins to manage rewards and operational configuration.

**Tasks**
- [ ] Add reward CRUD.
- [ ] Add editable payout rates, point rules, duplicate threshold, and offer timeout settings.

**Acceptance criteria**
- [ ] Configuration changes take effect without redeployment.

### [S7-08] Sprint 7 cross-testing
**Assignee:** Vihan and Yash · **Milestone:** Sprint 7  
**Labels:** `testing`, `P1-high`, `sprint-7`

Cross-test admin workflows and analytics.

**Tasks**
- [ ] Verify access controls, audit trails, report/complaint resolution, filters, exports, and analytics against stored data.

---

## Sprint 8 — Hardening, Testing, Deployment and Demo

### [S8-01] Security hardening
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 8  
**Labels:** `backend`, `security`, `P0-critical`, `sprint-8`

Harden the application and document security review (FR-NFR-01).

**Tasks**
- [ ] Review endpoint authorization and object-level ownership checks.
- [ ] Add rate limits on auth/uploads and login-attempt lockout.
- [ ] Validate/sanitize inputs, validate file types server-side, configure secure headers and CORS allowlist.
- [ ] Keep secrets in environment variables and document JWT secret rotation.
- [ ] Run dependency vulnerability scans (OWASP dependency-check or `npm audit`).

**Acceptance criteria**
- [ ] OWASP Top 10 checklist is reviewed and recorded in `docs/security.md`.

### [S8-02] Backend test coverage
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 8  
**Labels:** `backend`, `testing`, `P1-high`, `sprint-8`

Expand backend automated test coverage.

**Tasks**
- [ ] Add JUnit 5/Mockito service tests for assignment, points, wallet, and verification.
- [ ] Add key-flow integration tests using Testcontainers/MySQL or H2 profile.
- [ ] Target at least 70% coverage for service classes.

**Acceptance criteria**
- [ ] Tests pass in CI.

### [S8-03] Performance, logging and error handling
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 8  
**Labels:** `backend`, `P2-medium`, `sprint-8`

Improve API performance and production observability.

**Tasks**
- [ ] Review DB indexes, fix N+1 queries, and ensure pagination.
- [ ] Add structured logs with request IDs and Actuator metrics.
- [ ] Document image compression and lazy-loading guidance.

**Acceptance criteria**
- [ ] Reports-list API responds under 500 ms against a seeded 10,000-report dataset.

### [S8-04] UI/UX polish and accessibility
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 8  
**Labels:** `frontend`, `P1-high`, `sprint-8`

Polish responsive UX and accessibility.

**Tasks**
- [ ] Audit empty/loading/error states and mobile responsiveness.
- [ ] Audit labels, contrast, and keyboard navigation.
- [ ] Add first-time onboarding hints for citizens and collectors.

**Acceptance criteria**
- [ ] Lighthouse accessibility score is at least 90 on key pages.

### [S8-05] End-to-end tests
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 8  
**Labels:** `frontend`, `testing`, `P1-high`, `sprint-8`

Automate the primary user journey.

**Tasks**
- [ ] Add Playwright or Cypress tests for registration/login, report creation, collector acceptance/completion, and admin verification.
- [ ] Add the suite to CI (nightly run optional).

**Acceptance criteria**
- [ ] Main user journey passes end to end.

### [S8-06] Seed data and demo scenario
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 8  
**Labels:** `backend`, `docs`, `P1-high`, `sprint-8`

Prepare reproducible demo data and walkthrough.

**Tasks**
- [ ] Add SQL or runner seed data for admin, citizens, collectors, and reports across areas for heatmap.
- [ ] Write scripted walkthrough in `docs/demo.md`.

### [S8-07] Deployment
**Assignee:** Vihan · **Reviewer:** Yash · **Milestone:** Sprint 8  
**Labels:** `devops`, `P0-critical`, `sprint-8`

Deploy services and document production configuration.

**Tasks**
- [ ] Add backend/AI Dockerfiles and local `compose.yml` with MySQL.
- [ ] Deploy frontend (Vercel/Netlify), backend and AI service (Render/Railway or similar), and managed MySQL.
- [ ] Document environment variables, production CORS, and HTTPS.
- [ ] Write post-deployment smoke-test checklist.

**Acceptance criteria**
- [ ] Public URL supports the complete user flow.

### [S8-08] Final documentation and project report
**Assignee:** Yash · **Reviewer:** Vihan · **Milestone:** Sprint 8  
**Labels:** `docs`, `P1-high`, `sprint-8`

Complete project and user documentation.

**Tasks**
- [ ] Update README with architecture diagram, setup, environment variables, and API summary/Swagger link.
- [ ] Document AI model, ER diagram, and main-flow sequence diagrams.
- [ ] Add user manual with screenshots for all three roles.

### [S8-09] Final cross-testing, bug bash and release
**Assignee:** Vihan and Yash · **Milestone:** Sprint 8  
**Labels:** `testing`, `P0-critical`, `sprint-8`

Run final regression, resolve release blockers, and record retrospective.

**Tasks**
- [ ] Run full regression and fix all P0/P1 bugs.
- [ ] Tag release `v1.0.0`.
- [ ] Record retrospective notes in `docs/retro.md`.

---

## Post-v1 backlog (intentionally not included as sprint issues)

Email/SMS/push notifications and WhatsApp alerts; real-time WebSocket tracking; collector route optimization; English/Hindi/Gujarati support; recycler/scrap-dealer marketplace; React Native app or installable PWA; municipal ward reporting and SLA tracking; corporate/society subscriptions.
