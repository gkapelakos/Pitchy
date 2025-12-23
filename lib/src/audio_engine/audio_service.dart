import 'dart:async';
import 'dart:isolate';
import 'package:riverpod_annotation/riverpod_annotation.dart';
import 'audio_isolate.dart';

part 'audio_service.g.dart';

@riverpod
class AudioController extends _$AudioController {
  Isolate? _isolate;
  SendPort? _commandPort;
  final ReceivePort _receivePort = ReceivePort();
  
  @override
  AudioState build() {
    _init();
    ref.onDispose(() {
      _isolate?.kill();
      _receivePort.close();
    });
    return const AudioState();
  }

  Future<void> _init() async {
    _isolate = await Isolate.spawn(audioIsolateEntry, _receivePort.sendPort);
    
    await for (final message in _receivePort) {
      if (message is SendPort) {
        _commandPort = message;
      } else if (message is AudioEvent) {
        _handleEvent(message);
      }
    }
  }

  void _handleEvent(AudioEvent event) {
    switch (event) {
      case PitchDetectedEvent():
        state = state.copyWith(
          currentFrequency: event.frequency,
          volume: event.volume,
        );
      case MetronomeBeatEvent():
        state = state.copyWith(
          lastBeatIndex: event.beatIndex,
          lastBeatTimestamp: DateTime.now().millisecondsSinceEpoch,
        );
    }
  }

  void startTuner() {
    _commandPort?.send(const StartTunerCommand());
  }

  void stopTuner() {
    _commandPort?.send(const StopTunerCommand());
  }

  void updateMetronome({required bool isRunning, required double bpm}) {
    _commandPort?.send(UpdateMetronomeCommand(isRunning: isRunning, bpm: bpm));
  }
}

class AudioState {
  final double currentFrequency;
  final double volume;
  final int lastBeatIndex;
  final int lastBeatTimestamp;

  const AudioState({
    this.currentFrequency = 0.0,
    this.volume = 0.0,
    this.lastBeatIndex = -1,
    this.lastBeatTimestamp = 0,
  });

  AudioState copyWith({
    double? currentFrequency,
    double? volume,
    int? lastBeatIndex,
    int? lastBeatTimestamp,
  }) {
    return AudioState(
      currentFrequency: currentFrequency ?? this.currentFrequency,
      volume: volume ?? this.volume,
      lastBeatIndex: lastBeatIndex ?? this.lastBeatIndex,
      lastBeatTimestamp: lastBeatTimestamp ?? this.lastBeatTimestamp,
    );
  }
}
