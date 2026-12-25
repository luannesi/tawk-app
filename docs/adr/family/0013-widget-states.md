# 0013. Widgets

**Status:** Accepted · **Date:** 2026-12-23

## Context

The Nyte widget inverted its colors when the filter was on: light background and black moon. A light square on the home screen clashed with the family's other icons.

## Decision

The widget background is always `#0B0B0B`. Only the symbol shows the state: outlined in `#D9D9D6` when off and filled in white when on. The widget uses its own symbol, different from any other family app's.

Every app has a one-tap widget for its fastest action, with the same design and code (`QuickWidget`, in the shared base). The drawing comes from `familia/ferramentas/gerar-icone-widget.py`.

| App | Widget | Symbol |
|---|---|---|
| Klip | Voice note | `audio-waveform` |
| Nyte | Turns on and off; a second, larger one lists the profiles | `moon` |
| Lyst | Adds items to a chosen list | `list-plus` |
| Tawk | Starts and stops recording a meeting; filled while recording | `circle-dot` |
| Skan | Opens the camera | `scan-line` |

Whatever a widget triggers can be opened only by the app itself when it turns on the microphone or writes data.

## Consequences

The widget matches the app icon in both states. The shape also changes, so the state does not depend on color alone.
