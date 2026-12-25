# 0001. Record decisions as ADRs

**Status:** Accepted · **Date:** 2026-12-23

## Context

Decisions were scattered across conversations and the project status file. Returning to an app, there was no way to tell why something was built a certain way.

## Decision

Every important decision becomes a short ADR (architecture decision record) with context, decision, and consequences.

- `docs/adr/family/`: decisions that apply to every app. The folder is identical in every repository.
- `docs/adr/app/`: decisions for that app only.
- An accepted ADR is not rewritten. If the decision changes, a new ADR replaces it and the old one becomes **Superseded by NNNN**.
- Possible statuses: Proposed, Accepted, Superseded, Rejected.

## Consequences

Every pull request that changes a decision includes the ADR. `project-status.md` keeps only the current status and open items.
