# 0003. A copied shared base, checked automatically

**Status:** Accepted · **Date:** 2026-12-23

## Context

The theme, components, icons, and modes must be identical in five separate repositories. Publishing a library would require another repository and an access key in every CI; a single repository would tie together apps with different release cycles.

## Decision

The `familia/` folder is a Gradle module that is identical in every repository. The family ADRs, version catalog, CI, `CONTRIBUTING.md`, and `.editorconfig` are kept identical along with it.

`ferramentas/base-familia.sh` handles this: `conferir` (check; runs in CI and fails if something changed by accident), `somar` (accept a change by updating the checksums), and `copiar` (copy the base to another app). The version is in `familia/versao-base.txt`.

## Consequences

A visual adjustment is made once and copied to the other four apps. Each app's CI checks only its own copy; comparing `base-familia.sha256` across repositories shows whether one fell behind. If copying becomes a burden, a single repository is the natural next step.
