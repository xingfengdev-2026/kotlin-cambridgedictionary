# Cambridge Dictionary APK

This Android app fetches and parses the Cambridge English-Chinese Traditional dictionary directly in a native Android screen so you can search meanings and pronunciations without leaving the APK.

## Features

- Search any English word inside the app
- Paste from clipboard and detect copied words
- Save recent searches automatically
- Favorite common words
- Browse with in-app back, forward, and refresh controls
- Open the current word in your external browser if Cambridge blocks an in-app fetch

## Open In Android Studio

1. Install Android Studio on Windows.
2. Install a JDK if Android Studio does not bundle one.
3. Open this folder: `C:\Users\86136\Desktop\math&eng`
4. Let Gradle sync.
5. Run on a device or build an APK.

## Build APK

Use one of these after Java and Android SDK are available:

```bat
gradlew.bat assembleDebug
```

or on a Unix-like shell:

```sh
./gradlew assembleDebug
```

The debug APK will be generated under `app/build/outputs/apk/debug/`.

## Notes

- The app depends on `https://dictionary.cambridge.org` being reachable.
- If Cambridge temporarily blocks or rate-limits the direct fetch, the app can fall back to the system browser for the current word.
- Audio playback is handled natively from Cambridge's audio URLs.
- If Cambridge changes the site markup, the parser may need to be updated.
