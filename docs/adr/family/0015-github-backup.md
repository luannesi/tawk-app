# 0015. GitHub backup

**Status:** Accepted · **Date:** 2026-12-24

## Context

Data lives only on the phone. Losing it or uninstalling the app erased Tawk's notes and Skan's documents.

## Decision

- The backup goes to the user's own private repository, with a key restricted to it. The app refuses public repositories.
- **One repository per app:** `klip-data`, `lyst-data`, `tawk-data`, and `skan-data`. A Lyst invitation carries the key to its repository; in a single place, a guest could read everything else too.
- It is off by default. The code and the screen are the same in every app (`RepoCopy` and `RepoCopyPage`, in the base).
- The backup goes only from the phone to the repository: it uploads what changed and removes what was deleted. If a file was changed on GitHub, the phone's version wins.
- The key stays on the phone, excluded from the Android backup.

Klip and Lyst sync both ways and keep their own code. Nyte has no data to back up and no internet access.

## Consequences

GitHub's history keeps old versions, including what was deleted: erasing it for good requires deleting the repository. Files over 40 MB are left out.
