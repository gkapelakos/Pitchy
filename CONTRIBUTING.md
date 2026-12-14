# Contributing to Pitchy

[Open an issue](https://github.com/gkapelakos/Pitchy/issues) with your device model, Android version, and steps to reproduce the problem. For tuning errors, include the instrument, the note you played, and what Pitchy showed.

For code changes, fork the repo, create a branch from `main`, and open a pull request describing what changed and how you tested it.

## Build

The Rust pitch detector lives in `tuner/`. The Kotlin and Compose app lives in `app/`.

Use JDK 21, Rust 1.94.0, and the Android SDK command-line tools. Set `ANDROID_HOME` to your SDK directory. Run these commands from the repository root.

```sh
sdkmanager "platform-tools" "platforms;android-37.0" "build-tools;37.0.0" "ndk;28.2.13676358"
rustup target add aarch64-linux-android x86_64-linux-android
./gradlew :app:assembleDebug
```

The APK is at `app/build/outputs/apk/debug/app-debug.apk`.

## Test

```sh
cd tuner
cargo fmt --check
cargo clippy --locked --all-targets -- -D warnings
cargo test --locked --release
cd ..
./gradlew :app:testDebugUnitTest :app:lintDebug
```

For a phone test, sign in to GitHub and download the APK from a successful [Android build](https://github.com/gkapelakos/Pitchy/actions/workflows/android-build.yml). If the signing key changed, Android may require you to uninstall the previous build first. This clears its settings.
