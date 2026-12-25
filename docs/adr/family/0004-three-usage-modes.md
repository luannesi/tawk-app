# 0004. Three usage modes in every app

**Status:** Accepted, revised on 2026-12-23 · **Date:** 2026-12-23

## Context

The modes were called Ultra minimalist, Minimalist, and Advanced. The first two showed almost the same screen: the smaller one only hid the search or a button, and each app did it its own way.

## Decision

The modes are called **Zen**, **Minimal**, and **Pro**. Each has its own layout, identical across apps and built with components from `familia` (`Structure.kt`):

| Mode | Top | Below the top | Middle | Bottom |
|---|---|---|---|---|
| **Zen** | Gear only | Nothing | One thing in focus, highlighted | The primary action at full width and, above it, a discreet link that opens the list |
| **Minimal** | Name and gear | Search | List | Two buttons: secondary action on the left, primary on the right |
| **Pro** | Name, up to two actions, and gear | Search and filters | List, with selection and details | The same two buttons as Minimal |

The layout applies to every app, with no exceptions. None has tabs, a side menu, or a floating button: whatever does not fit on the home screen opens on another screen, with a back arrow. The home screen is always `MainScreen` or `ZenHome` from the shared base, and the app only fills in the slots.

| App | Zen focus | List | Secondary action | Primary action | Pro top actions | Pro filters |
|---|---|---|---|---|---|---|
| Klip | Latest capture | Captures by day | Paste | Voice note | Select | Period and source |
| Nyte | How dark the screen is | Filter control and profiles | Timer | Turn on or off | Schedule and rules | Built-in and mine |
| Lyst | How many items are left | List items | Lists | Add | Share and options | Your lists |
| Tawk | Latest note | Notes by day | New note | Record | Ask the meetings | Folders |
| Skan | Latest document | Documents by day | Multiple items | Scan | Import from gallery | Favorites and folders |

- New installs start in Minimal. Users updating from a version without modes start in Pro.
- Switching modes never erases data or settings: whatever leaves the screen remains stored.
- New features start in Pro. They move down only if almost everyone needs them without configuring anything.
- Security notices, errors, and undo appear in every mode.
- The mode switch is always the first item in Settings.

## Consequences

Someone who knows a mode in one app can use it in the others. Nyte got a search field despite having few profiles, and in Lyst the add field opens from a button: the price of sharing one layout. Every new screen is designed and tested in all three modes. The stored names (`ULTRA`, `MINIMAL`, and `FULL`) do not change, so existing users keep their choice.
