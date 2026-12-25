# 0003. Important moments in the transcript

**Status:** Accepted · **Date:** 2026-12-24

## Context

During a meeting there is no time to write, but there is time to tap a button when something matters.

## Decision

The tap writes an `[hora] Momento importante` ("[time] Important moment") line in the middle of the transcript. The button appears while recording, in all three modes, and also in the notification.

Each passage carries the time at which the speech ended. The app therefore highlights the passages that ended up to 40 seconds before the tap and the first one after it. When there are marks, the AI request explains what they are.

## Consequences

The database does not change, and the mark travels along when copying, sharing, and exporting. Anyone editing the transcript can delete or move the mark like any other text.
