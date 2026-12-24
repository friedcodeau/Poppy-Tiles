# Changelog

All notable changes to Poppy Tiles are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project uses the `versionName` from `app/build.gradle.kts`.

## [Unreleased]

## [1.0] - 2026-12-24

### Added

- Initial Android app: Poppy Tiles `versionName` 1.0 (`versionCode` 1).
- Stage map with 10 stages that unlock in order. Stages 1–5 use 3 lanes; stages 6–10 use 4 lanes.
- Piano-tiles gameplay with falling tiles, tap-to-play notes, pause, retry, and a Continue path after a missed tile.
- Stage speed that ramps through Warm-Up, Groove!, and Super Star!, plus 1–3 stars based on notes hit.
- Surprise-egg hatch after a stage clear (three taps) and a Toy Box of 10 toys: five cute animals and five pop-star characters.
- On-device synthesized music and sound effects, with a persisted sound toggle.
- Local Room storage for stage progress, collected toys, and the sound setting.
- `minSdk` 24, `targetSdk` 37, and `compileSdk` 37.
- Project documentation: README, MIT license, privacy policy, contributing guide, and issue templates.
