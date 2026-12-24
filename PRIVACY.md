# Privacy Policy for Poppy Tiles

**Effective date:** 24 December 2026

This privacy policy describes how the Poppy Tiles Android app handles information. Poppy Tiles is a kids piano-tiles game published by Fried Code ([https://friedcode.au](https://friedcode.au)). The maintainer is Ibrahim Thayyib.

This policy is written for a children’s app and follows the same topics parents expect under COPPA and the Google Play Families policies: what the app collects, why, whether it is shared, and how a parent can ask questions.

Every statement below is based on the current app source in this repository.

## Who this app is for

Poppy Tiles is a game for children. A parent or guardian should supervise use, as with any kids app.

## Summary

The current app is designed to run offline on the device:

- It requests **no Android permissions**.
- It includes **no advertising SDK** and **no analytics SDK**.
- App code makes **no network calls**.
- It does **not** use the Gemini API.
- It does **not** create accounts, and it does **not** ask for a name, email address, phone number, photo, location, or contacts.
- Game progress stays in a **local Room database** on the device.

## Information the app stores on the device

Poppy Tiles saves gameplay state locally so a child can continue later. The Room database `poppy_tiles_db` stores:

| Data | What it is |
| --- | --- |
| Stage progress | Stage number, whether the stage is unlocked, whether it is completed, stars earned, and best hit count |
| Collected toys | Toy id, stage number, hatch time, and how many times the toy was played |
| App settings | Whether sound is enabled |

This data stays on the device. The app does not send it to Fried Code or to any other server.

The app synthesizes music and sound effects on the device. It does not record audio from the microphone.

## Permissions

`AndroidManifest.xml` declares no `<uses-permission>` entries. The app does not request internet, camera, microphone, location, storage, contacts, or notification access.

## Network, ads, analytics, and Gemini

A review of the current source shows:

- No `INTERNET` permission.
- Active Gradle dependencies are AndroidX, Compose, Room, Navigation, and Kotlin coroutines. Networking libraries listed in the version catalog (OkHttp, Retrofit, Moshi) are commented out and unused.
- Firebase libraries listed in the version catalog are commented out and unused. There is no `google-services.json` in the repository.
- No ads SDK and no analytics SDK.
- No Gemini client code, and no use of a Gemini API key at runtime.

`metadata.json` lists `MAJOR_CAPABILITY_SERVER_SIDE_GEMINI_API`. `.env.example` contains a commented-out `GEMINI_API_KEY` placeholder. Those files are leftover project metadata. The running app does not call Gemini.

The Secrets Gradle plugin is configured so a `.env` file can supply build properties. `.env.example` leaves `GEMINI_API_KEY` commented out, and the comment in that file states that a commented-out key is not packaged in the APK.

## Android backup

The manifest sets `android:allowBackup="true"` and points at `backup_rules.xml` and `data_extraction_rules.xml`. Those files are the sample templates from the project export. They currently contain no include or exclude rules.

If a device or Google account has Android backup turned on, the operating system may copy app data as part of that system backup. That behavior is controlled by Android and the device settings, not by a network feature inside Poppy Tiles. A parent can turn off device backup in Android settings.

## Children’s privacy (COPPA)

Poppy Tiles does not knowingly collect personal information from children. There is no sign-in, no chat, no user-generated content upload, and no behavioral advertising.

Because the app does not collect personal information, there is no personal profile for a parent to review or delete on a Fried Code server. Local progress can be removed by clearing the app’s storage or uninstalling the app.

## How information is used

Local gameplay data is used only to:

- Unlock and show stages
- Award and display stars
- Remember hatched toys in the Toy Box
- Remember the sound on/off setting

## Sharing

The current app does not share gameplay data with third parties. There are no ads partners and no analytics providers in the app.

## Data retention and deletion

Local data remains on the device until it is cleared. To delete it:

1. Open Android **Settings**.
2. Open **Apps**, then **Poppy Tiles**.
3. Choose **Storage**, then **Clear storage** (wording varies by device), or uninstall the app.

## Changes to this policy

If the app later adds a permission, a network feature, ads, analytics, or any collection of personal information, this policy will be updated and the effective date will change.

## Contact

Questions about this policy or about a child’s use of Poppy Tiles:

**Email:** `hello@friedcode.au`

**Publisher:** Fried Code  
**Website:** [https://friedcode.au](https://friedcode.au)  
**Maintainer:** Ibrahim Thayyib
