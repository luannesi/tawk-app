# 0016. Public repositories and a single signing key

**Status:** Accepted · **Date:** 2026-12-25 · Supersedes the signing section of [0008](0008-identity-and-signing.md)

## Context

The repositories became public. The key that signed the test builds was stored in them, which was acceptable only while they were private: anyone holding it could sign an APK that Android would accept as an update to the installed app. Commits also carried a personal email address.

## Decision

- No key enters Git, not even a test key. The existing key was removed from the entire history, given a new password, and moved to GitHub Actions secrets.
- The key itself is the same, so installed apps keep updating without losing data. For the same reason, the published identifier keeps the `.teste` suffix.
- A single build type (`previa`) is distributed. Each new version merged into `main` becomes a release with the APK under a fixed name; pull requests from the repository itself update the **teste** pre-release.
- Without the secrets, as in a fork, CI still checks everything but publishes nothing.
- Commits use the GitHub noreply address.
- The public repositories started with a cleaned history, because GitHub keeps the commits of old pull requests even after a branch is rewritten.

## Consequences

The download address is permanent: `releases/latest/download/<app>.apk`. Losing the key means users must uninstall to update, so a copy must be kept outside GitHub.
