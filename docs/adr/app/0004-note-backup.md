# 0004. Backup of notes to GitHub

**Status:** Accepted · **Date:** 2026-12-24

## Context

Notes existed only on the phone ([family ADR 0015](../family/0015-github-backup.md)).

## Decision

Each note is a Markdown file under `notas/`, with the date and title in its name. It can be read on GitHub and returns to the app complete: invisible markers separate notes, AI text, and transcript. The creation instant identifies the note, so restoring neither duplicates nor replaces what already exists. A note being recorded waits until it ends.

## Consequences

AI conversations and note templates are not included in the backup. Work notes may be subject to company restrictions: the screen warns about this before turning it on.
