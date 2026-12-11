# VIBE KEYBOARD

**Your Video. Your Style. Your Keyboard.**

A native Android video-background keyboard built with Kotlin, Jetpack Compose, Android InputMethodService and Media3 ExoPlayer. No HTML, CSS, JavaScript, cloud backend or video upload.

## Current implementation

- Native Jetpack Compose dashboard with neon-purple styling.
- Real Android IME service and system activation flow.
- Local video selection through Android Storage Access Framework.
- Persisted content URI access; no video copies or cloud uploads.
- Looping muted video background while the keyboard is visible.
- English QWERTY, basic Devanagari key layout and numeric field layout.
- Shift, symbols, space, backspace and editor action/enter.
- Small offline Hinglish-to-Hindi word replacement dictionary on space.
- Emoji panel, RGB outline toggle, rainbow accent animation, key opacity, video brightness, keyboard height and battery saver preferences.
- Video playback pauses when the IME closes.
- Password fields do not show the suggestion/header strip and typed text is never stored by this app.

## Build

- Android Studio with JDK 17
- Android SDK Platform 35 and Build Tools 35.0.0
- Gradle 8.9
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21 with Kotlin Compose compiler plugin
- Compose BOM 2024.12.01
- Media3 1.5.1

Open the project in Android Studio and run the app configuration, or use:

    gradle assembleDebug

The GitHub Actions workflow builds a debug APK and uploads the artifact named vibe-keyboard-debug-apk.

## Activate the keyboard

1. Install the debug APK.
2. Open VIBE KEYBOARD.
3. Tap Enable VIBE KEYBOARD and approve Android's system warning.
4. Tap Select VIBE KEYBOARD and choose it in the Android input picker.
5. Open a text field to test.

## Privacy

Selected video remains on the device and is referenced using its content URI. The keyboard does not send or log typed text. Android controls when an IME is enabled and selected; this app does not bypass system security prompts.

## Scope notes

This is an initial native foundation, not a claim that every item in the long feature wishlist is complete. Hindi is a direct-key layout; Hinglish conversion is a small offline dictionary, not full predictive transliteration. Advanced word suggestions, full clipboard history, theme library, adjustable width, blur, full emoji categories/recent history, onboarding and comprehensive device testing remain future work.