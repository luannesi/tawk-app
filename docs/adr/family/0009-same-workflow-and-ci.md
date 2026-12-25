# 0009. Same workflow and CI

**Status:** Accepted · **Date:** 2026-12-22

## Context

Each repository was organized differently.

## Decision

Nothing is merged into `main` without a pull request and passing CI. CI checks the shared base, code style (ktlint), tests, and Android Lint, renders the screens in all three modes, and updates the **teste** pre-release with the APK and the images.

Every repository has a README, CHANGELOG, `project-status.md`, CONTRIBUTING, `docs/adr`, `docs/apk-signing.md`, and pull request and issue templates.

## Consequences

Learning one repository means learning them all. Each pull request takes a few minutes of CI.
