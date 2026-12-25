# 0002. Kotlin and Jetpack Compose in every app

**Status:** Accepted · **Date:** 2026-12-23

## Context

Klip and Skan were written in Java with hand-built screens; Nyte, Lyst, and Tawk were in Kotlin with Compose. Every visual change had to be made in two ways, and the apps drifted apart.

## Decision

All apps use Kotlin and Jetpack Compose, with the same Gradle setup and the same version catalog (`gradle/libs.versions.toml`). New code is never written in Java.

During migration, whatever is already stored on the phone (application ID, database, preferences, and files) keeps the same format.

## Consequences

The former Java apps get larger, because they now ship Compose. In exchange, a screen, component, or fix serves every app. Versions are updated together, never in a single app.
