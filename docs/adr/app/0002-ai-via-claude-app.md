# 0002. AI through the Claude app, with an optional API key

**Status:** Accepted · **Date:** 2026-12-22

## Context

Calling the API requires a separately paid key, while many users already have a plan in the Claude app.

## Decision

By default, notes and transcript are sent to the Claude app, and the answer is pasted back. Users who want everything generated inside the app can enter a key in Pro, stored only on the device.

## Consequences

It works at no extra cost, with two more taps. Nothing leaves the phone unless the user asks.
