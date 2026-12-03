<p align="center">
  <img src="docs/images/banner.png" alt="Teleponto — voice-following teleprompter for Android" width="100%">
</p>

<h1 align="center">Teleponto — voice-following teleprompter for Android</h1>

<p align="center">
  <a href="LICENSE"><img alt="License: GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-blue?style=flat-square"></a>
  <img alt="Android 10+" src="https://img.shields.io/badge/Android-10%2B-3DDC84?style=flat-square&logo=android&logoColor=white">
  <a href="PRIVACY.md"><img alt="No internet permission" src="https://img.shields.io/badge/network-none-9F7AEA?style=flat-square"></a>
</p>

<p align="center"><a href="README.md">Português (Brasil)</a> · <b>English</b></p>

---

**Teleponto** is a free, open-source **teleprompter app for Android that follows your voice**, forked from [Suflyor (`olerast67/voice-teleprompter-android`)](https://github.com/olerast67/voice-teleprompter-android) and **optimized for traditional beam-splitter glass teleprompters**. It puts fullscreen mode front and center while still supporting a floating window over Instagram, TikTok, or the camera app, scrolling the script automatically as you speak — 100% offline with no internet permission.

### Key differences from upstream
- **Fullscreen as primary action:** **Start fullscreen** is the main script action (with mirror mode for teleprompter glass, text up to 80 sp, and hideable controls), with **Start in window mode** as the secondary option.
- **Hands-free voice commands:** control playback from behind the camera using customizable spoken phrases (*Pause / resume*, *Previous line*, *Next line*, *Restart*) — ideal when your phone is mounted inside a glass teleprompter rig — plus individually removable hardware key bindings (empty by default).
- **Landscape-optimized UX:** two-column script layout in landscape, scrollable bottom sheets, and a compact single-row fullscreen control bar to maximize reading area on horizontal rigs.
- **Glass-reading defaults:** *One phrase per line* off by default for natural paragraph flow, and a 3-word default lead.
- **Built-in languages:** UI and bundled speech models for **Brazilian Portuguese** and **English**, with smart language sorting (installed first, Latin A–Z, non-Latin last).

It is built for creators shooting through a conventional glass teleprompter in landscape — while still working great handheld or floating over a camera app. If you stumble and restart a sentence, the text moves back with you; if you skip a paragraph, it catches up.

> [!NOTE]
> **Built-in languages: Brazilian Portuguese and English.** Both the app interface and the bundled speech recognition models come ready in **Brazilian Portuguese** and **English** (no extra downloads required). 12 additional languages remain available as optional speech packs.

## Screenshots

<p align="center">
  <img src="docs/images/screens.png" alt="Teleponto library, script, editor and voice following settings" width="100%">
</p>

| Library | Script | Editor | Voice following |
|:---:|:---:|:---:|:---:|
| All your scripts, imported from almost any format | Preview, reading time and **Start fullscreen** as the primary action | Plain text with `**emphasis**`, `# headings` and `[notes]` | Built-in English and Portuguese, 3-word default lead, and optional packs |

## Features

**Follows your voice**
- On-device streaming speech recognition ([sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx)) with bundled models for **Portuguese** (Kroko) and **English** (LibriSpeech). No cloud, no account, no network latency.
- Searches the entire script, not just the next few words. Rare words weigh more than common ones so it doesn't jump accidentally.
- Re-reading a line brings the text back after about two words; a skipped block is found after three or four.
- Pauses and off-script talk leave the text where it is.
- Lines you have read dim away. `[Stage directions in brackets]` stay visible and are never expected to be spoken.

**Fullscreen or floating window over any camera**
- **Start fullscreen:** primary mode inside the app, with text up to 80 sp, remote key support, and mirror mode for teleprompter glass.
- **Start in window mode:** floating window that keeps listening while Instagram, TikTok, or the stock camera records video, positioned right below the front camera.
- **Lock mode:** touches pass through the floating window to the camera app's own controls.
- **Landscape & Quick Settings tile:** adjustable landscape width and orientation, plus a Quick Settings tile to launch from anywhere.
- **Quick adjustments (`Aa`) in the window:** font size, visible lines, background opacity, and scroll speed.

**Remotes and scrolling**
- Volume keys, Bluetooth selfie remotes, rings, clickers, and keyboards (each key can be assigned in Settings).
- Timed scrolling at a set speed (WPM) with a 3-2-1 countdown, or sound-activated scrolling for any language.

**Your scripts are yours**
- Share a script's text, duplicate it to test another version, or back up the entire library to a `.zip` archive of Markdown files.
- Imports **TXT**, **Markdown** (including Obsidian notes), **DOCX**, **ODT**, **RTF**, **HTML**, and **PDF** (Android 15, or Android 12–14 with recent Google Play system updates).

## How it works

```mermaid
flowchart LR
    Mic["Microphone"] --> ASR["sherpa-onnx<br/>streaming recognizer<br/>(on the phone)"]
    ASR -->|"last recognized words"| Tracker["Script tracker<br/>fuzzy local alignment<br/>over the whole script"]
    Tracker -->|"position"| View["Teleprompter<br/>(fullscreen or window)"]
    Script["Your script"] --> Tracker
```

## Privacy

**Everything stays on your phone.** The app does not declare the `INTERNET` permission, so Android prevents any network connection.

- Microphone audio is used only while a session is active and is never recorded, stored, or sent.
- The accessibility service runs only during a session, **cannot read screen content**, and is used solely to keep the microphone working while other apps record, display the floating window, and handle remote-control keys.
- No ads, no accounts, and no trackers. See [PRIVACY.md](PRIVACY.md).

## Build from source

You need **JDK 17** and the **Android SDK (platform 36)**.

```bash
git clone https://github.com/rodolfostanic/voice-teleprompter-android.git
cd voice-teleprompter-android
./gradlew assembleDebug testDebugUnitTest
```

- **Automatic download on first build:** the `fetchSpeechAssets` task downloads `sherpa-onnx` (1.13.8) and the **English** and **Portuguese** models, verifying every file by SHA-256.
- **Release builds** (`./gradlew assembleRelease`) are signed only when a key is configured via `keystore.properties` or environment variables. See [RELEASING.md](RELEASING.md).
- **ADB install:** `adb install -r app/build/outputs/apk/debug/app-debug.apk` (debug package: `com.rodolfostanic.teleponto.debug`, release package: `com.rodolfostanic.teleponto`).

## Project layout

| Path | Contents |
|---|---|
| `app/src/main/java/com/rodolfostanic/teleponto/ui` | Jetpack Compose screens: library, script, fullscreen, editor, settings, journal |
| `.../overlay` | Floating window, accessibility service, prompter view, Quick Settings tile |
| `.../track/ScriptTracker.kt` | Word alignment against the script |
| `.../speech` | Audio capture and `sherpa-onnx` recognizer |
| `.../session` | Session engine and foreground service |
| `.../doc` | Importers: TXT, Markdown, DOCX, ODT, RTF, HTML, PDF |
| `.../script` | Text normalization and phrase layout |
| `app/src/test` | Unit tests for tracker and importers |

## Credits

- [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) by the k2-fsa team: streaming speech recognition (Apache-2.0).
- [icefall](https://github.com/k2-fsa/icefall) streaming Zipformer trained on LibriSpeech: English model (Apache-2.0).
- [Kroko ASR](https://huggingface.co/Banafo/Kroko-ASR) community model by Banafo: Portuguese model (CC BY-SA).
- [ONNX Runtime](https://github.com/microsoft/onnxruntime) (MIT) and Jetpack Compose (Apache-2.0).
- Full list in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

## License

[GNU General Public License v3.0](LICENSE). You may use, study, share, and modify Teleponto; distributed modified versions must remain open source under the same license.
