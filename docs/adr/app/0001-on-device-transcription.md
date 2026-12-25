# 0001. On-device transcription, without storing audio

**Status:** Accepted · **Date:** 2026-12-22

## Context

Recording meetings stores other people's voices, takes up space, and requires a server for transcription.

## Decision

Transcription uses Android's speech recognition through the microphone, with a foreground service. Only the text is saved; audio is never written to a file.

## Consequences

More privacy and no cost. Quality depends on the phone's speech service, and calls in other apps need the speakerphone.
