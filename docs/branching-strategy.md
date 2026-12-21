# Branching Strategy

## Branch roles

- `main` is the reviewed integration branch and stable release branch. Never push feature commits directly to it.
- `develop` is retained for historical Sprint 0 work; new tasks no longer branch from or target it.
- `feature/<short-description>` contains a new feature and starts from `main`; open its pull request against `main`.
- `bugfix/<short-description>` contains a bug fix and starts from `main`; open its pull request against `main`.
- `hotfix/<short-description>` contains an urgent production fix and starts from `main`; open its pull request against `main`.

Use lowercase, meaningful, hyphen-separated descriptions, for example:

- `feature/user-authentication`
- `feature/equipment-listing`
- `bugfix/booking-validation`
- `hotfix/payment-timeout`

## Starting work

```bash
git switch main
git pull origin main
git switch -c feature/short-description
```

For a bug fix, use `bugfix/short-description`. For an urgent production correction, use `hotfix/short-description`.

## Finishing work

Commit with a meaningful message, push the work branch, and open a pull request targeting `main`. Link the related issue and complete the pull request template. The other developer reviews and approves the changes before merge. Do not merge unfinished work or push feature commits directly to `main`.

## Continuous integration

Pull requests targeting `main` run the GitHub Actions workflow in
`.github/workflows/ci.yml`. It verifies the Spring Boot backend with Maven,
builds the frontend from a clean npm install, and runs the AI service tests.
The workflow can also be started manually from the Actions tab.

## Repository protection settings

A repository administrator should configure branch protection (or an equivalent ruleset) for `main`:

- Require changes to enter through a pull request.
- Require at least one approving review.
- Dismiss stale approvals when new commits are pushed.
- Require conversation resolution before merging.
- Prevent force pushes and branch deletion.
- Restrict direct pushes to `main`.

The team currently uses peer review for each pull request. These settings must be enabled by a repository administrator to make the review requirement enforceable by GitHub.
