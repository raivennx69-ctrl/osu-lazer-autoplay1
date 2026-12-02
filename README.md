# osu!lazer AutoPlay — Android prototype

A small Android Studio/Kotlin prototype using an AccessibilityService and `dispatchGesture()`.

## Current scope
- Reads a locally selected `.osu` beatmap.
- Accepts osu!standard (`Mode:0`).
- Parses and schedules ordinary hit circles.
- Skips sliders and spinners.
- Uses an approximate centered 4:3 playfield mapping.
- Starts scheduling after an approximate 3-second delay from the osu!lazer window-change event.

## Build
1. Open this folder in Android Studio (recent version with Android Gradle Plugin 8.7+).
2. Let Gradle sync.
3. Build and install the `app` configuration.
4. Select a `.osu` file in the app.
5. Enable `osu! AutoPlay service` in Android Accessibility settings.
6. Arm AutoPlay, then open osu!lazer and start a standard map.

## Important limitations
This is an experimental proof of concept, not a finished or reliable full-map bot. Android window events do not reliably indicate the exact audio start time. The screen mapping is approximate and will be wrong on many device orientations, aspect ratios, skins, or UI layouts. It does not handle sliders, spinners, mods, pause/retry, or hit-window calibration. It may send taps at the wrong positions/times. Use only in offline/practice contexts and check osu!'s rules before using automation.

For a robust version, the next steps are: a calibration screen for playfield bounds, explicit user-triggered timing sync, slider path following, spinner rotation, and support for the exact osu!lazer layout/device.
