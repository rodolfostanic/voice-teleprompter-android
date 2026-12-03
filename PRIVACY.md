# Privacy

**Teleponto works entirely on your phone. It has no internet access at all.**

- **Speech packs** for additional languages are downloaded by your browser, not by Teleponto. The app only reads the file you pick and checks it against a list of SHA-256 hashes inside the APK.
- **No network.** The app does not request the `INTERNET` permission, so Android does not let it connect anywhere. You can check this in the app's full permission list (Permissions → ⋮ → All permissions), or with `aapt2 dump permissions Teleponto-<version>.apk`.
- **Microphone.** Audio is used only while the prompter listens: during a session over another app or fullscreen inside the app. During a session over another app, a notification is shown (on Android 13 and newer only if you allowed notifications; otherwise the session is listed among active apps in Quick Settings). On Android 12 and newer the system also shows its microphone indicator. The speech model built into the app turns the sound into words. Audio is never recorded to a file, stored or sent anywhere.
- **Accessibility service.** It is used only during a prompter session over another app:
  - Android keeps giving the prompter the microphone while another app (Instagram, TikTok, the camera) records video;
  - the floating window is shown;
  - volume and remote-control keys move the text. This is on by default with a preset set of keys, and you can turn it off or reassign the keys in Settings → Remote and buttons.

  It **cannot read screen content** (`canRetrieveWindowContent="false"`). The only thing it notices is the name of the app in front, which goes to the in-app journal. Between sessions it receives no key presses and ignores window events.
- **Display over other apps** (optional). This permission is only a fallback for showing the prompter window when the accessibility service is off. It gives no access to what is on the screen.
- **Your scripts** are stored in the app's private storage on the phone and are excluded from cloud backup. They leave the phone only if you share them yourself, or when Android's own phone-to-phone transfer moves your apps to a new device.
- **The log** (Settings → About → Log) keeps technical events in memory, including recognized phrases, so that problems can be diagnosed. It stays there until the app's process ends or you tap Clear, and it leaves the app only if you tap Share or Copy yourself. Release builds don't copy it to the system log. The bundled speech library may still write technical warnings there (for example, about audio resampling), but never your words.
- **Crash report.** If the app crashes or stops responding, it saves one report in its private folder: the error and the last log lines, without recognized phrases, app names or script titles. The log screen shows it; it leaves the phone only if you tap Share, and Delete removes it.
- **No analytics, no ads, no accounts, no tracking.** The app contains no third-party SDKs of this kind.

Questions: open an issue on GitHub (`https://github.com/rodolfostanic/voice-teleprompter-android/issues`).
