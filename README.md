# Poppy Tiles

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A zero ads, 100% off-line piano tiles game for kids.

Poppy Tiles is a colorful toddler piano-tiles game. Children tap falling tiles to play short songs across 10 progressive musical stages, then crack a surprise egg to hatch a toy. The collection includes cute animals and pop-star characters.

Owned by [Fried Code](https://friedcode.au). Maintained by Ibrahim Thayyib.

## Features

These features come from the current app code:

- **Piano-tiles play.** Colored tiles fall down 3 or 4 lanes. Tapping a lane plays the matching note. A tap on an empty lane plays a soft plink and does not count as a miss.
- **10 musical stages.** Stages unlock in order. Stage 1 starts unlocked. Clearing a stage unlocks the next one.
  - Stages 1–5 use 3 lanes. Stages 6–10 use 4 lanes. Stage 6 shows a “4 Lanes Unlocked!” banner.
  - Nursery stages: Twinkle Starlight, Happy Farm Bounce, Rainbow Boat, Melody Bus Ride, and Happy Clap Party.
  - Pop-star beat stages: Bubblegum Pop, Sugar Rush Dance, Starlight Encore, Neon Candy Beat, and Grand Pop Finale.
- **Gentle miss handling.** If a tile reaches the bottom, the game pauses with Continue or Retry. Continue lifts nearby tiles and runs a 3-2-1 countdown.
- **Speed that ramps up.** Each stage speeds up as it progresses, with Warm-Up, Groove!, and Super Star! labels.
- **Stars.** A cleared stage awards 1 to 3 stars from the share of notes hit (at least 85% for 3 stars, at least 55% for 2 stars, otherwise 1 star). The best star count is kept.
- **Surprise eggs.** Clearing a stage opens an egg named for that stage. Three taps crack it open and reveal the stage toy.
- **Toy Box.** Ten toys hatch from the ten stages: five cute animals (Mochi Bunny, Boba Corgi, Puddle Penguin, Bamboo Panda, Peaches Kitty) and five pop-star characters (Mina Star, Kai Beat, Sora Spark, Juno Groove, Hana Crown). Tapping a hatched toy plays its jingle and a dance animation.
- **On-device sound.** Music and effects are synthesized in the app with Android `AudioTrack`. A sound toggle mutes or unmutes playback.
- **Saved progress.** Stage unlocks, stars, best hit counts, hatched toys, and the sound setting are stored in a local Room database on the device.
- **Pause and resume.** Play can be paused, restarted, or left for the stage map. Backgrounding the app pauses an active game.

The app requests no Android permissions. Gameplay, audio, and progress stay on the device. See [Privacy](#privacy).

## Tech stack

| Item | Value |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Build | Gradle Kotlin DSL, Android Gradle Plugin 9.1.1, Gradle 9.3.1 |
| Persistence | Room |
| Navigation | Navigation Compose |
| `minSdk` | 24 |
| `targetSdk` | 37 |
| `compileSdk` | 37 |
| `versionName` / `versionCode` | 1.0 / 1 |
| Application ID | `com.aistudio.poppytiles.mzkqrw` |

Java source and target compatibility are set to 11. Android Gradle Plugin 9.1.1 itself needs JDK 17 or newer to run the build.

## Build and run

### Requirements

- JDK 17 or newer
- Android SDK with API 37 and SDK Build Tools 36.0.0 or newer
- Android Studio that supports Android Gradle Plugin 9.1.1 and API 37 (Android Studio Panda 3 / 2025.3.3 Patch 1 or newer)

### Android Studio

1. Open this repository in Android Studio.
2. Let Gradle sync finish.
3. Run the `app` configuration on an emulator or device with Android 7.0 (API 24) or newer.

### Command line

From the repository root:

```bash
./gradlew assembleDebug
```

The debug APK is written under `app/build/outputs/apk/debug/`.

Install on a connected device or emulator:

```bash
./gradlew installDebug
```

Run local unit tests:

```bash
./gradlew test
```

Run instrumented tests (device or emulator required):

```bash
./gradlew connectedAndroidTest
```

A release build uses the `release` signing config in `app/build.gradle.kts`. That config reads `KEYSTORE_PATH` (or `my-upload-key.jks` in the repo root), `STORE_PASSWORD`, and `KEY_PASSWORD`. Debug builds use the checked-in debug signing values.

```bash
./gradlew assembleRelease
```

## Project structure

```
.
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/
│       │   │   ├── MainActivity.kt
│       │   │   ├── audio/          # On-device synthesizer and stage tracks
│       │   │   ├── data/           # Room database, catalogs, progress repository
│       │   │   ├── model/          # Stage, toy, and note models
│       │   │   ├── ui/             # Compose screens, theme, and artwork
│       │   │   └── viewmodel/      # App progress and game session state
│       │   └── res/                # Strings, fonts, drawables, launcher icons
│       ├── test/                   # Local unit tests
│       └── androidTest/            # Instrumented tests
├── gradle/libs.versions.toml
├── metadata.json                   # Project export metadata
├── .env.example
├── PRIVACY.md
├── CONTRIBUTING.md
├── CHANGELOG.md
└── LICENSE
```

## Privacy

Poppy Tiles is built as an offline kids game. The current app:

- Requests no Android permissions
- Includes no ads SDK and no analytics SDK
- Makes no network calls from app code
- Stores progress only in a local Room database

The full policy is in [PRIVACY.md](PRIVACY.md).

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for how to report bugs, request features, and open a pull request.

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE).

Copyright (c) 2026 Fried Code.
