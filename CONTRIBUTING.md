# Contributing to Poppy Tiles

Thanks for helping with Poppy Tiles. This repository is an Android app (Kotlin, Gradle Kotlin DSL) owned by [Fried Code](https://friedcode.au) and maintained by Ibrahim Thayyib.

## Ways to contribute

- Report a bug with the [bug report form](.github/ISSUE_TEMPLATE/bug_report.yml).
- Suggest a feature with the [feature request form](.github/ISSUE_TEMPLATE/feature_request.yml).
- Open a pull request with a focused change.

Please keep the game suitable for young children: clear taps, gentle feedback, and no ads or tracking.

## Before you start

1. Read [README.md](README.md) for build requirements and project layout.
2. Read [PRIVACY.md](PRIVACY.md). Changes that add permissions, network calls, ads, analytics, or data collection need a matching privacy-policy update.
3. Search existing issues so the same bug or request is not filed twice.

## Development setup

You need JDK 17 or newer, the Android SDK with API 37, and Android Studio that supports Android Gradle Plugin 9.1.1.

```bash
./gradlew assembleDebug
./gradlew test
```

Install on a device or emulator with API 24 or newer:

```bash
./gradlew installDebug
```

## Pull requests

1. Fork the repository and create a branch from `main`.
2. Keep the change focused. Do not mix unrelated refactors with a bug fix.
3. Match the existing Kotlin and Compose style.
4. Run `./gradlew test` and `./gradlew assembleDebug` before you open the pull request.
5. Describe what changed and how you checked it.
6. If the change affects privacy, permissions, or stored data, update `PRIVACY.md` in the same pull request.

## Code notes

- App sources live under `app/src/main/java/com/example/`.
- Stage content is in `StageCatalog`. Toys are in `ToyCatalog`.
- Progress is stored with Room in `poppy_tiles_db`.
- Sound is synthesized on device in `PolyphonicSoundEngine`.

In user-facing documentation, call the performer toys **pop-star characters**.

## License

By contributing, you agree that your contributions are licensed under the MIT License in [LICENSE](LICENSE).
