# Pitchy Implementation Plan

Pitchy is a high-performance instrument tuner and metronome. This document outlines the architectural decisions and implementation steps.

## Core Architectural Decisions

### 1. Ultra-Low Latency Audio
- **Library:** `flutter_soloud` will be used for high-performance audio output.
- **Input:** We will evaluate `flutter_soloud`'s input capabilities or potentially use a custom FFI binding to **Oboe** (Android's native low-latency audio API) if higher precision is needed.
- **Isolation:** All audio processing and DSP will happen in a dedicated **Flutter Isolate**. This ensures UI frame drops (60/120Hz) do not affect audio analysis or metronome timing.

### 2. Deterministic Metronome
- **Timing:** Instead of `Timer.periodic`, we will use a **clock-based drift correction** loop within the audio isolate.
- **Threading:** The metronome sound will be triggered directly from the audio thread/isolate to minimize latency between the "beat" logic and the audible click.

### 3. DSP (Tuner)
- **Algorithm:** Use **YIN** or **MPM** for pitch detection. These are time-domain/autocorrelation-based algorithms that provide much better resolution for musical frequencies than naive FFT-to-frequency bins.
- **Efficiency:** Minimal allocations in the audio buffer loop. No heavy Object-Oriented patterns inside the processing Isolate.

## Folder Structure

- `lib/src/audio_engine`: Isolate logic, FFI bindings, raw DSP components.
- `lib/src/features/tuner`: State providers and UI for the tuner.
- `lib/src/features/metronome`: State providers and UI for the metronome.
- `lib/src/shared`: Theme (Material You), global providers.

## Implementation Steps

1. [x] Project initialization & dependencies.
2. [ ] Engineering the Audio Isolate & Communication Bridge.
3. [ ] Implementing the Metronome Core (Isolate-side).
4. [ ] Implementing Pitch Detection (YIN/MPM).
5. [ ] Building the Material You UI (Tuner & Metronome).
6. [ ] Foreground Service integration for persistent metronome.
