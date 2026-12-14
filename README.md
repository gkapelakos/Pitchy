<p align="center"><img src="artwork/pitchy.svg" width="92" alt="Pitchy tuning fork"></p>

# Pitchy

An offline, single-note Android tuner. Android 17 (API 37) target, Android 8+ on ARM64 and x86-64. The app follows the system language (English or Greek), light/dark mode and Android 12+ wallpaper colors.

Tap **Start tuning** and grant microphone access. Play one string at a time. The large note is the target. The Hz value is the measured pitch. A negative cents value means the note is flat, a positive value means sharp. The dial covers ±50 cents and the numeric readout continues beyond the scale. The check mark appears within ±5 cents.

Tap the instrument above the dial to switch modes. Tap a string or chromatic note to lock it. Tap it again or choose **Auto** to follow the nearest target. In chromatic mode the octave buttons also lock the target. Tap **A4** to change the reference (415–466 Hz, default 440). The app remembers the preset and reference.

| Mode | Targets |
| --- | --- |
| Chromatic | All semitones, manual C1–B6 |
| Guitar | E2 A2 D3 G3 B3 E4 |
| Bass | E1 A1 D2 G2 |
| Violin | G3 D4 A4 E5 |
| Ukulele | G4 C4 E4 A4 |
| Three-course bouzouki | D3 A3 D4 |
| Four-course bouzouki | C3 F3 A3 D4 |

Bouzouki presets show the lower string of each course. For octave partners use chromatic mode. Mute the other strings while tuning.

## Test on a phone

Sign in to GitHub on your phone, open [Android builds](https://github.com/gkapelakos/Pitchy/actions/workflows/android-build.yml) and select a successful run. Tap **Download Pitchy-debug-…apk** in the summary, then open the downloaded APK to install it. No extraction is needed.

The workflow builds on pushes to `main` and `testing/**`, pull requests targeting `main` and manual runs. The two numbers in the APK filename identify the run and attempt. Each runner can generate a different debug signing key. If Android reports a signature conflict, uninstalling the previous debug build clears its settings and lets you install the new one.

## Build

Use JDK 21, Rust 1.94.0 via rustup and the current Android command-line tools. Set ANDROID_HOME or create local.properties with sdk.dir. Install the SDK and Rust targets, then build from the repository root.

```sh
sdkmanager "platforms;android-37.0" "build-tools;37.0.0" "ndk;28.2.13676358"
rustup target add aarch64-linux-android x86_64-linux-android
./gradlew :app:assembleDebug
```

Gradle invokes Cargo and the NDK linker for each ABI. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Distribution builds require a separate release signing key. An older installation signed with another key cannot be updated in place.

## Checks

```sh
cd tuner
cargo fmt --check
cargo clippy --locked --all-targets -- -D warnings
cargo test --locked --release
cd ..
./gradlew :app:testDebugUnitTest :app:lintDebug
```

The Rust tests synthesize PCM at 44.1 and 48 kHz. The JVM suite exercises JNI with a host Rust build and renders Compose screens using Robolectric. Test captures are in `app/build/screenshots`. For a hardware check, compare a sustained A4 and a low E1 against a reference, then test permission denial, microphone privacy controls and pause/resume on the device.

## Design

- `tuner/` implements streaming YIN pitch detection, median filtering, equal temperament, string selection and the JNI bindings in Rust. Each session processes 1,536-sample blocks and uses a four-block window.
- `app/` contains the Material 3 Compose UI, permission flow and Android AudioRecord integration. Audio stays in memory on a dedicated thread and capture ends on pause. No network permission is requested.
- `artwork/` contains the standalone SVG mark. Android uses adaptive and monochrome vector resources.

This Android rewrite replaces the Flutter project. The former Linux app and metronome remain in Git history.
