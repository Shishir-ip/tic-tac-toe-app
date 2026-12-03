# Tic Tac Toe (with sound + visual effects)

A polished Android Tic Tac Toe game:

- **Two modes** — 2-player hot-seat, or 1-player vs a CPU opponent.
- **Sound effects** — synthesized at runtime (no asset files): tap blips,
  an ascending victory fanfare, a descending defeat tone, and a draw beep.
- **Visual effects** — springy pop-in when placing marks, pulsing highlight
  of the winning line, falling confetti on victory, animated gradient background,
  and haptic feedback.

No extra permissions beyond vibration. Builds as a single signed APK.

## Build

```bash
./gradlew assembleRelease
```

APK output: `app/build/outputs/apk/release/app-release.apk`

## Install on your phone

1. Copy the `app-release.apk` to your device (or download from the GitHub release).
2. On the phone, open the file and allow installation from unknown sources.
3. Or use ADB: `adb install app-release.apk`
