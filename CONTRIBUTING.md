# Contributing

Follow the specifications in [luannesi/software-specs](https://github.com/luannesi/software-specs). They apply to all software; this file covers only what is specific to the apps.

The same rules apply to the five apps in the family: Klip, Nyte, Lyst, Tawk, and Skan.

## Workflow

1. `main` is always ready to publish. Nothing is merged without a pull request and passing CI.
2. Create a short-lived branch from `main`: `feat/subject`, `fix/subject`, `docs/subject`, or `chore/subject`.
3. Open the pull request, fill in the template, and wait for CI.
4. Update `CHANGELOG.md` and `project-status.md` in the same pull request. If a decision changed, include the ADR.
5. Test on a phone with the **teste** pre-release, which CI updates for pull requests opened from this repository.
6. Raise `versionName` and `versionCode` for user-facing changes. Merging a new version into `main` publishes a release.

## File names

Lowercase, no accents, 2 to 5 words separated by hyphens: `apk-signing.md`. A file that freezes a moment starts with the date: `2026-12-23_SKAN_test-report_v01.pdf`. Only names required by a language or tool are exempt. CI checks this with `python3 ferramentas/conferir-nomes.py` ([0012](docs/adr/family/0012-specs-and-file-names.md)).

## Commits

[Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/), in English, one subject per commit:
`feat:`, `fix:`, `refactor:`, `docs:`, `test:`, `build:`, `ci:`, `chore:`.

Luan is the commit author, using his GitHub noreply address, and Claude is the co-author on the last line of the message: `Co-Authored-By: Claude <noreply@anthropic.com>`.

## Commands

```bash
./gradlew ktlintFormat          # fixes the code style
./gradlew testDebugUnitTest     # tests; screenshots in app/build/screenshots
./gradlew :app:assemblePrevia   # optimized build, the one published in releases
```

Without the signing key, a local build is signed with the Android debug key and does not install over the published app.

## Decisions

- Family: [docs/adr/family](docs/adr/family/README.md)
- This app: [docs/adr/app](docs/adr/app/README.md)

## Shared base

`familia/` provides the theme, components, icons, and modes, and is identical in every repository. To change something in it:

1. Make the change in one app, raise `familia/versao-base.txt`, and run `ferramentas/base-familia.sh somar`.
2. Once CI passes, copy it to the others: `ferramentas/base-familia.sh copiar ../other-app`.
3. Open a pull request in each one.

Before creating a component in the app, check whether it already exists in `familia`. If it serves two apps, it belongs there.

## New screens

- Work in all three modes and in both light and dark themes.
- Use only colors, text styles, spacing, and icons from `familia`.
- Have empty, error, and loading states where they make sense.
- Have a single primary button, and a description for every standalone icon.

## Language

Documentation is in American English. The user interface is in Brazilian Portuguese, so labels quoted in the docs appear in Portuguese. Some code comments, folders, and identifiers are also in Portuguese.

## Secrets

Signing keys, passwords, tokens, and personal email addresses never enter the repository. See [docs/apk-signing.md](docs/apk-signing.md).
