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

We use `main` for stable, production-ready releases and `develop` to integrate sprint work. All work is done on a named branch and submitted as a pull request; do not commit feature development directly to `main`.

| Branch | Purpose | Branch from | Pull request target |
| --- | --- | --- | --- |
| `main` | Stable, production-ready releases | — | — |
| `develop` | Integrated development work | `main` | — |
| `feature/<short-description>` | New features | `develop` | `develop` |
| `bugfix/<short-description>` | Bug fixes | `develop` | `develop` |
| `hotfix/<short-description>` | Urgent production fixes | `main` | `main`, then merge the fix into `develop` |

Examples: `feature/user-authentication`, `feature/equipment-listing`, `bugfix/booking-validation`, `hotfix/payment-timeout`.

Use lowercase, hyphen-separated names that describe the work. Pull the latest base branch before creating a work branch. Have the other developer review and approve each pull request before merging. See [docs/branching-strategy.md](docs/branching-strategy.md) for commands and repository protection settings.

## Issue and pull request workflow

Use the repository's feature request and bug report issue templates. Link each pull request to its issue and complete the checklist in the pull request template.
