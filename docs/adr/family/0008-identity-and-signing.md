# 0008. Identity, signing, and test builds

**Status:** Accepted; signing superseded by [0016](0016-public-repos-and-signing.md) · **Date:** 2026-12-23

## Context

Android updates an app only when the identifier and the key are the same. Changing either one forces an uninstall and loses the data.

## Decision

- The `applicationId` never changes after the first install.
- The published version uses a fixed key, stored outside Git and in GitHub secrets.
- The test build has an identifier ending in `.teste` and its own key. It installs alongside the regular version, and each test build updates the previous one.
- `versionName` follows semantic versioning; `versionCode` goes up by 1 with each version.

## Consequences

A pull request can be tested on a phone without touching the app in use. Data does not move from one version to the other.

**Change on 2026-12-25:** the test build uses the same name and icon as the regular one. While it was the only one in use, "teste" in the name got in the way.
