# Changelog

Based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and [semantic versioning](https://semver.org/).

## [0.12.4] - 2026-12-25

### Changed
- First version published in the public repository. The APK installs over the previous one and keeps your data.
- Documentation in American English.

## [0.12.3] - 2026-12-25

### Changed
- The app name no longer includes "teste" (test).

## [0.12.2] - 2026-12-24

### Changed
- While recording, tapping the widget stops and saves the note, without opening the app.

### Fixed
- The sentence still being spoken when recording stops is no longer lost.

## [0.12.1] - 2026-12-24

### Changed
- Suggested name for the data repository: `tawk-data`.

## [0.12.0] - 2026-12-24

### Added
- **GitHub backup**, off by default: each note becomes a file in your own private repository, updated on every change.
- Restore notes from the repository on a new phone.

## [0.11.0] - 2026-12-24

### Changed
- New widget symbol: `circle-dot`. It is filled while recording, and tapping it opens the note in progress.

## [0.10.0] - 2026-12-24

### Added
- **Send to:** sharing shows the installed family apps first. Only the next steps go to Lyst.
- Text sent by another app becomes a new note.

## [0.9.0] - 2026-12-24

### Added
- **Mark an important moment** while recording, in the app and the notification. The transcript highlights the mark and what was said around it.
- The request for AI notes prioritizes the marked moments.

## [0.8.0] - 2026-12-23

### Added
- At the time of each calendar meeting, a prompt asks whether to record. Tapping **Gravar** (Record) opens the meeting note and starts transcribing. It can be turned on or off in Settings.
- **Gravar reunião** (Record meeting) widget: one tap and transcription starts.
- Search is on the home screen and shows the excerpt where the word appears.
- Pro: folders work as filters.

### Changed
- The home screen has the same layout in every app of the family: search at the top, list in the middle, and two buttons at the bottom ([ADR 0004](docs/adr/family/0004-three-usage-modes.md)).
- Notes grouped by day.

### Fixed
- Switching modes and going back right away no longer loses the choice.
- A weekly recurring meeting gets one note per day instead of reopening the previous week's.

## [0.7.0] - 2026-12-23

### Changed
- New mode names: **Zen**, **Minimal**, and **Pro**. Each now has its own layout, identical across the family ([ADR 0004](docs/adr/family/0004-three-usage-modes.md)).
- Zen: the latest note in focus and a button that starts transcribing right away.
- Minimal and Pro: search at the top of the list, and Record and New note at the bottom of the screen.
- Pro: folders in a row below the search, and asking the meetings becomes an icon in the top bar.
- Repository files renamed under the naming guide and checked in CI ([ADR 0012](docs/adr/family/0012-specs-and-file-names.md)).

## [0.6.0] - 2026-12-23

### Added
- **Ultra minimalist** mode: one tap on the microphone starts transcribing, and the text is ready to share.
- Theme choice: system, light, or dark.

### Changed
- New icon: the Lucide audio waves in a single color, following the family's new standard.
- Same base as the family's other apps: theme, components, outlined Lucide icons, and the **Ajustes** (Settings) screen ([ADRs](docs/adr/family/README.md)).
- Complete mode is now called **Advanced**. Existing users remain in it.
- Settings save each choice immediately, without a Save button.
- The note tabs became filters, with the same design as the other apps, and "templates" are now called note models in the interface.

## [0.5.0] - 2026-12-22

### Added
- **Minimalist** and **Complete** modes, in Settings. New installs start in Minimalist; existing users stay in Complete.
- Minimalist: note list, transcription, and sending to the Claude app with the General template, without calendar, folders, chat, or API key.
- First automated tests: prompts, sharing, and screens.

### Changed
- New icon: the letter "T" in a light stroke with the family's gray line in the middle, with a monochrome version for themed icons.
- The app is now called **Tawk** (formerly Snowflakes). The internal identifier does not change.
- The installable APK is now produced by a publishing workflow, signed with the fixed key, instead of on every push.
- Repository structure identical to the family's other apps.

## [0.4.1] - 2026-12-22

Version prior to standardization.
