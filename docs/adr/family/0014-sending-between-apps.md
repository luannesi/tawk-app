# 0014. Sending from one app to another

**Status:** Accepted · **Date:** 2026-12-24

## Context

A screenshot of a shopping list, the next steps from a meeting, a scanned document: what starts in one app is often useful in another. Merging everything into one app would cost each of them its speed.

## Decision

- Sharing opens the `SendTo` dialog from the shared base: installed family apps first, each with what it does, and the phone's other apps last.
- Sending uses the Android share mechanism (`ACTION_SEND`). No app reads another app's data or needs a new permission.
- Each app handles what it receives: Klip saves it, Lyst asks which list to use, Tawk creates a note, and Skan creates a document.
- A file the target cannot open is sent as text, if text was recognized in it.

## Consequences

It works without an account or internet access. What is sent is a copy: changing it at the destination does not change the source. A new app that receives content is added to the `FamilyApp` list and to the base manifest.
