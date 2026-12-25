# APK signing

Android installs an update over an existing app only if both were signed with the same key. The key is stored by the owner and in GitHub Actions secrets, never in the repository ([0016](adr/family/0016-public-repos-and-signing.md)).

## Setup (once per repository)

In **Settings › Secrets and variables › Actions**, create:

| Secret | Value |
|---|---|
| `SIGNING_KEYSTORE_BASE64` | the keystore file as Base64 text: `base64 -w0 key.jks` (on macOS, `base64 -i key.jks`) |
| `SIGNING_STORE_PASSWORD` | the keystore password |

Keep a copy of the file and the password in a safe place. Without them, the installed app can no longer be updated.

## How a version is published

1. Raise `versionName` and `versionCode` in `app/build.gradle.kts` and describe the change in `CHANGELOG.md`.
2. Merge the pull request into `main`.
3. CI builds and signs the APK, then creates the `vX.Y.Z` release with the changelog entry as its notes. If the version already exists, nothing is published.

## Without the key

Forks and local builds use the Android debug key. The result runs normally but does not install over the published app.
