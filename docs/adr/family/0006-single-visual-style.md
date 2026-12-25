# 0006. One visual style and the same usage patterns

**Status:** Accepted · **Date:** 2026-12-23

## Context

Even with matching colors, the apps differed in details: two different names for Settings, dialog versus full screen, margins, and text sizes.

## Decision

The style is the one in the [visual style specification](https://github.com/luannesi/software-specs/blob/main/docs/visual-style.md): neutral base, one blue accent, light and dark themes, and no gradients, glows, or card shadows. In practice:

- Colors, text styles, spacing, and corner radii come only from the `familia` module. No hard-coded colors on screens.
- One primary button per screen, within thumb reach. Touch targets of 48 dp.
- Text: 24 title, 22 value, 15 body, 13 secondary, 12 caption. Weights 400 and 500.
- **Ajustes** (Settings) is always a full screen, opened from the gear in the top-right corner, with mode first and appearance second.
- Deleting offers **Desfazer** (Undo). A confirmation dialog appears only when there is no way back.
- An empty screen says what it is and what to do. An error says how to fix it, without blaming the user.
- Color is never the only signal, and every standalone icon has a screen reader description.

## Consequences

A screen that must deviate requires its own ADR. The theme based on system colors remains only in Nyte, as a Pro option.
