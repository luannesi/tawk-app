# 0012. Specifications in their own repository, and file names

**Status:** Accepted · **Date:** 2026-12-23

## Context

The family rules were scattered across the apps, the style guide, and conversations. File names mixed uppercase letters, `_`, and long names.

## Decision

- The specifications live in `luannesi/software-specs` and apply to all software. If an app and the specification disagree, the specification wins, unless an ADR explains the exception.
- Every file follows the naming guide. `ferramentas/conferir-nomes.py` fails in CI when a name violates it.
- Files the apps generate for the user also follow the guide: PDF and JPG files from Skan and captures from Klip.
- Exceptions: names required by a language or tool (`README.md`, `AndroidManifest.xml`, Kotlin classes, Android resources) and the number in front of ADRs, which is used to cite them.

## Consequences

Names already stored on devices and in data repositories do not change, so links do not break: the standard applies to whatever is created from now on.
