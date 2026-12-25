# Tawk

Android notepad for meetings, with AI, inspired by Granola. Written in Kotlin and Jetpack Compose.

**[Download the APK](https://github.com/luannesi/tawk-app/releases/latest/download/tawk.apk)** · [All releases](https://github.com/luannesi/tawk-app/releases)

The user interface is in Brazilian Portuguese. Labels are quoted below as they appear in the app, with a translation.

## Features

- **On-device transcription:** transcribes from the microphone with Android's speech recognition, with no bot in the call. Audio is never written to a file, only the text.
- **Important moments:** one tap while recording, in the app or the notification, marks what is being said. The transcript highlights it and the AI prioritizes it.
- **AI notes:** you write loose notes during the meeting, and Claude combines them with the transcript into organized notes (summary, decisions, and next steps with owners).
- **Note templates:** General, 1:1, Sales/Discovery, Interview, and Standup, all editable, plus your own.
- **Chat:** ask about one meeting, a whole folder, or every meeting.
- **Recipes:** ready-made shortcuts (follow-up email, action items, Slack message, coaching feedback, and more).
- **Search** across titles, notes, transcripts, and participants.
- **Folders** to group by project, client, or team, with a folder chat.
- **Calendar:** shows upcoming meetings from the device calendar (Google, Outlook) and creates the note with title and participants.
- **Share** notes (with or without the transcript) to Slack, Notion, email, or any app, or copy them as Markdown.
- **GitHub backup**, off by default: each note becomes a file in your own private repository.

## Usage modes

New installs start in **Minimal**. Switch modes in **Ajustes** (Settings); switching erases nothing.

| | Zen | Minimal | Pro |
|---|---|---|---|
| Home screen | The latest note | Search and notes by day | Plus folders and upcoming meetings |
| Buttons | Record | New note and Record | New note and Record |
| Top bar | Settings | Settings | Ask the meetings, and Settings |
| Note | Only the transcribed text | Notes and transcript | Plus chat, participants, and folders |
| AI notes | No | Through the Claude app, General template | Choice of template and optional API key |

The **Gravar reunião** (Record meeting) widget and the meeting-time prompt work in every mode. While recording, the widget symbol is filled and one tap stops it. The prompt only asks: transcription starts when you tap **Gravar** (Record).

Recording or transcribing a conversation may require the consent of the people involved. Check the law where you are.

## Install

Download the APK above, open it on Android, and allow installing from this source.

## How to use

1. Tap **Nova nota** (New note), then **Transcrever** (Transcribe).
2. When finished, tap **Enviar para o Claude** (Send to Claude): the Claude app opens with your notes, the transcript, and the note template, and uses your plan. Copy the answer and tap **Colar resposta** (Paste answer) to store the notes in the app.
3. Optionally, in Pro: with an Anthropic API key (console.anthropic.com) in **Ajustes**, notes and chat are generated inside the app.

## Known limitations

- Android does not let an app capture audio from other calls (Meet, Zoom, Teams). Transcription uses the microphone: during calls, use the speakerphone.
- On Android 13+, transcription is continuous: the app keeps the microphone open and passes the audio directly to speech recognition, without beeps. On older versions (or if the speech service does not support this), it runs in cycles and the app mutes media, system, and notification sounds while transcribing.
- Quality depends on the installed speech service (usually Google's). To work offline, download the Portuguese language pack in the Android speech recognition settings.

## Technology

Kotlin, Jetpack Compose (Material 3), Room, DataStore, Navigation Compose, and the official `anthropic-java` SDK with the `claude-opus-5-5` model.

## Development

JDK 21 and the Android SDK, on the same base as the family's other apps.

```bash
./gradlew ktlintCheck testDebugUnitTest   # style and tests; screenshots in app/build/screenshots
./gradlew :app:assemblePrevia              # optimized build, the one published in releases
```

## Documentation

- [Family decisions](docs/adr/family/README.md) and [decisions for this app](docs/adr/app/README.md)
- [CONTRIBUTING.md](CONTRIBUTING.md): workflow, commits, new screens, and shared base
- [project-status.md](project-status.md): status and open items
- [CHANGELOG.md](CHANGELOG.md): what changed in each version
- [docs/apk-signing.md](docs/apk-signing.md): signing key and publishing

## Authorship

Luan Nesi, with Claude (Anthropic) as co-author.
