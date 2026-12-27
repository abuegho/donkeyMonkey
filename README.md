# حكي / Haki

North American English for older Levantine Arabic speakers. The tablet app runs on Android 5.0.1 and up, with no Google Play Services.

Lessons are stored on the device. On a connection, the app first downloads the tiny file `packs/manifest.json`. It downloads `packs/en-us-levantine.json` only when the version number changes, then checks the SHA-256.

## Sideload

Install `dist/haki-english.apk`. Allow install from a known source. The app does not use the Play Store.

Open this project in Android Studio, or from `android/`:

```
export ANDROID_HOME=...
./gradlew assembleRelease
```

The sideload key is `android/haki-release.keystore`, alias `haki`, password `hakienglish`. Keep that key so an update installs over the old app.
