# EcoLoop Copilot Context

## Project

EcoLoop is an AI-powered, location-based community waste-management platform.

The platform connects citizens, waste collectors, and administrators. Citizens report waste with images and GPS locations. AI identifies waste categories and severity. Verified collectors discover and complete nearby tasks. Citizens earn EcoPoints and collectors receive task earnings after verification.

## Team

- Developer 1: Vihan Badeliya
- Developer 2: Yash Bhalala

Both developers must learn and work across frontend and backend. Responsibilities rotate across sprints, with primary and secondary responsibilities assigned by the sprint plan. Avoid permanent frontend-only or backend-only ownership.

## Technology

- Frontend: React.js, Vite, JavaScript, Tailwind CSS, React Router, Axios, Leaflet, OpenStreetMap
- Backend: Java 17, Spring Boot, Maven, Spring Data JPA, Spring Security, JWT
- Database: MySQL
- AI: Python, FastAPI, machine-learning/computer-vision models
- Integrations: Cloudinary, Razorpay test mode, OpenStreetMap
- Tools: IntelliJ IDEA, Git, GitHub, GitHub Copilot, Postman, MySQL Workbench

## Roles

### Citizen

- Register and log in
- Report waste with images and GPS location
- View nearby reports
- Track report status
- Verify completed collection
- Earn and redeem EcoPoints
- View reward and transaction history

### Collector

- Register and complete profile verification
- Discover nearby tasks
- Accept tasks
- Update progress
- Upload completion evidence
- View earnings and transactions

### Admin

- Manage citizens and collectors
- Verify collector accounts
- Manage reports and collection tasks
- Handle complaints
- Monitor payments and rewards
- View platform analytics

## Development Process

The team will follow Agile Scrum across nine weekly sprints. Every sprint must include planning, task distribution, development, frontend/backend integration, testing, code review, pull requests, sprint review, and retrospective.

The repository starts with no application implementation. Wait for a Sprint objective and requirements before major implementation work.

## GitHub Workflow

- `main`: reviewed integration and stable releases
- `develop`: legacy Sprint 0 integration branch; do not target new work here
- `feature/*`: individual development tasks
- `bugfix/*`: corrections
- `hotfix/*`: urgent production fixes, branched from `main`

Use lowercase, meaningful, hyphen-separated branch names, such as `feature/user-authentication` or `bugfix/booking-validation`. All feature, bugfix, and hotfix pull requests target `main`; never push feature commits directly to it. See [docs/branching-strategy.md](docs/branching-strategy.md).

For each task:

1. Pull the latest `main`.
2. Create a feature branch.
3. Implement the assigned work.
4. Run tests.
5. Commit with a meaningful message.
6. Push the branch.
7. Create a pull request.
8. Obtain review from the other developer.
9. Merge into `main` only after approval.

Do not directly push unfinished code to `main`.

## Architecture and Coding Rules

- Use modular, maintainable architecture.
- Use Spring controller-service-repository layering.
- Use DTOs for API communication.
- Use reusable React components.
- Follow consistent naming conventions.
- Implement validation and exception handling.
- Use environment variables for credentials.
- Never commit API secrets.
- Write unit and integration tests.
- Avoid duplicate code and unnecessary dependencies.
- Use real database operations.
- AI features must use real model inference, not hardcoded predictions.
- Razorpay integration must initially use test mode.
- Prioritize working end-to-end functionality.

## Copilot Working Agreement

For every sprint task:

1. Explain what is being built and why.
2. Explain the architecture and workflow.
3. Identify files to create or modify.
4. Identify dependencies.
5. Provide incremental implementation steps.
6. Explain important code.
7. Explain how to run and test the implementation.
8. Help debug errors.
9. Review changes before GitHub submission.

Do not generate the entire application in one response. Work incrementally and wait for developer approval before moving to the next major implementation step.

## Sprint Task Distribution

At the start of every sprint:

1. Understand the sprint objective.
2. Break it into small, independent tasks.
3. Divide work between Vihan Badeliya and Yash Bhalala.
4. Clearly identify frontend, backend, database, API integration, and testing tasks.
5. Assign at least one cross-learning task to each developer.
6. Identify task dependencies.
7. Keep workloads reasonably balanced.
8. Avoid assigning both developers to modify the same files simultaneously.

This document is shared repository context for GitHub Copilot sessions so both developers receive consistent project guidance.
