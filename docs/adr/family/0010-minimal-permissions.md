# 0010. Minimal permissions and on-device data

**Status:** Accepted · **Date:** 2026-12-23

## Context

A banking app flagged Klip as a threat. The likely cause was the Accessibility service in an app installed from outside the store.

## Decision

- Request a permission only when it is used, and say what it is for.
- **Do not use Accessibility.** An exception requires an ADR for that app, must be off by default, and must never be needed for the main function.
- Data stays on the device. Anything that leaves the phone depends on the user setting it up or asking for it.
- No usage statistics, ads, or mandatory account. Tokens and keys stay on the device and never enter Git.

## Consequences

Some features become less automatic, such as capturing in Klip, which now goes through Share. Nyte still had optional Accessibility when this was written; it has since been removed.
