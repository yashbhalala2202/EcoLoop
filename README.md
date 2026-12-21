# EcoLoop

EcoLoop is an AI-powered, location-based community waste-management platform. It connects citizens reporting waste, verified collectors completing nearby collection tasks, and administrators managing the platform.

## Technology

- **Frontend:** React, Vite, JavaScript, Tailwind CSS, Leaflet
- **Backend:** Java 17, Spring Boot, Maven, Spring Data JPA, Spring Security
- **Database:** MySQL
- **AI service:** Python, FastAPI
- **Integrations:** Cloudinary, Razorpay (test mode), OpenStreetMap

## Repository layout

```text
backend/       Spring Boot REST API
frontend/      React web application
ai-service/   FastAPI image-analysis service
docs/          Project and development documentation
```

Follow the [local setup guide](docs/setup.md) to install dependencies and run the services. See [COPILOT_CONTEXT.md](COPILOT_CONTEXT.md) for project requirements and development conventions.

## Development workflow

We use `main` as the reviewed integration and stable release branch. New work branches from `main` and returns to `main` through a reviewed pull request; never push feature commits directly to it. `develop` is retained for earlier Sprint 0 history but is no longer the target for new work.

| Branch | Purpose | Branch from | Pull request target |
| --- | --- | --- | --- |
| `main` | Reviewed integration and stable releases | — | — |
| `develop` | Legacy branch for previously integrated work | — | Not used for new work |
| `feature/<short-description>` | New features | `main` | `main` |
| `bugfix/<short-description>` | Bug fixes | `main` | `main` |
| `hotfix/<short-description>` | Urgent production fixes | `main` | `main` |

Examples: `feature/user-authentication`, `feature/equipment-listing`, `bugfix/booking-validation`, `hotfix/payment-timeout`.

Use lowercase, hyphen-separated names that describe the work. Pull the latest `main` before creating a work branch. Have the other developer review and approve each pull request before merging. See [docs/branching-strategy.md](docs/branching-strategy.md) for commands and repository protection settings.

## Issue and pull request workflow

Use the repository's feature request and bug report issue templates. Link each pull request to its issue and complete the checklist in the pull request template.
