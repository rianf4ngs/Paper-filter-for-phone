# Paper Filter for Phone

A native Android app that puts a **warm, matte paper layer over your whole screen** —
like a matte screen protector, but in software. It's made for people who read, write,
and draw on their phone for hours and want less eye strain.

![paper filter concept](docs/promo.png)

## What it does

- **Cuts blue light** with a warm paper tint that you can dial from barely-there to deep amber.
- **Softens glare** with a procedural paper grain (two noise layers) that lowers perceived contrast.
- **Dims** the screen a little further than the system brightness allows — great at night.
- **Floats above every app** — reading, notes, drawing, social media, all of it.
- **Four paper presets** (White Paper, Cream, Kraft, Graphite) plus four fine-tune sliders.
- **One-tap Quick Settings tile** and a **night schedule** (auto on/off at set times).
- **Live preview** in the app that uses the exact same colour math as the overlay.

## The four layers

| Layer | What it does | Slider |
| --- | --- | --- |
| Dimming | Black at low alpha, lowers overall brightness | Dimming |
| Warm tint | Reduces the green/blue channels → less blue light | Warmth + Tint strength |
| Fine grain | 160 px grey noise, tiled | Paper grain |
| Coarse grain | 384 px grey noise, softens contrast like matte film | Paper grain |

The tint colour is `rgb(255, 255·(1 − 0.30·w), 255·(1 − 0.78·w))`, where `w` is warmth.
The same formula lives in `android/app/src/main/java/com/paperfilter/app/overlay/PaperFilterMath.kt`
and in `web-preview/app.js`, so the preview is faithful.

## Get the app

### Option A — install a prebuilt APK (easiest)

Every push builds a debug APK with GitHub Actions.

1. Open the **Actions** tab on GitHub and pick the latest **Android build**.
2. Download the `paper-filter-debug-apk` artifact (or grab it from the
   [Releases](../../releases) page when a release is published).
3. On your phone, open the downloaded `app-debug.apk` and allow
   **"Install unknown apps"** for that browser/files app.
4. Open **Paper Filter**, tap **Grant overlay permission**, and toggle the filter on.

### Option B — build it yourself

Requirements: **Android Studio** (or JDK 17 + the Android SDK).

```bash
cd android
./gradlew :app:assembleDebug
# output: android/app/build/outputs/apk/debug/app-debug.apk
```

Install with adb:

```bash
adb install android/app/build/outputs/apk/debug/app-debug.apk
```

To build a proper release APK, add your own keystore and set the signing config in
`android/app/build.gradle.kts`. See [docs/BUILD.md](docs/BUILD.md).

## First-time setup

1. **Grant "Display over other apps"** when the app asks — without this Android won't let the
   filter float above other apps.
2. **Allow notifications** so the foreground-service notification can keep the filter alive.
3. Toggle the filter. A small persistent notification appears; the paper layer is now over everything.
4. Long-press the app icon or open Quick Settings → **Edit** → add the **Paper Filter** tile for
   one-tap control.

## Try the effect in your browser first

A live web preview uses the same four layers:

```
web-preview/index.html
```

Open it on your phone or desktop, drag the sliders, and flip **"Apply to this page"** to see the
filter float over the whole page — a stand-in for how it behaves over your other apps.

## Project layout

```
android/                 Gradle project (Kotlin + Jetpack Compose)
  app/src/main/java/com/paperfilter/app/
    MainActivity.kt      Compose UI: preview, presets, sliders, schedule
    data/                DataStore settings + paper presets
    overlay/             The filter: math, noise, overlay View, foreground Service
    schedule/            Alarm-based night schedule + boot receiver
    tile/                Quick Settings tile
  app/src/main/res/       icons, strings, themes
web-preview/             Live browser demo of the effect (HTML/CSS/JS)
.github/workflows/        CI: builds app-debug.apk on every push
docs/                    Build/release notes
```

## Notes & limitations

- The overlay is **non-touchable** by design: it never blocks your taps or typing.
- A software filter cannot physically diffuse light the way a real matte protector does, but the
  grain + warm tint + dimming combination is what reduces the *perceived* glare and blue-light load.
- On Android 12+ the schedule/boot start is best-effort; starting the filter from the app or the
  Quick Settings tile always works.
- Debug builds are signed with Android's debug key. For a long-term install, build a release APK
  with your own keystore so updates keep installing cleanly.

## Roadmap

- Screen-capture based true blur diffusion (MediaProjection) for a stronger matte effect.
- Per-app intensity and automatic day/night based on sunset.
- Paper canvas for handwriting/drawing with pencil-style strokes.
- Reading mode with warm paper typography for long articles.

## License

MIT — do whatever you like with it.
