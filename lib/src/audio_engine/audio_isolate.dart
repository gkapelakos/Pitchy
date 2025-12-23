import 'dart:async';
import 'dart:isolate';

/// Commands sent from Main Isolate to Audio Isolate
sealed class AudioCommand {
  const AudioCommand();
}

class StartTunerCommand extends AudioCommand {
  const StartTunerCommand();
}

class StopTunerCommand extends AudioCommand {
  const StopTunerCommand();
}

class UpdateMetronomeCommand extends AudioCommand {
  final bool isRunning;
  final double bpm;
  const UpdateMetronomeCommand({required this.isRunning, required this.bpm});
}

/// Events sent from Audio Isolate to Main Isolate
sealed class AudioEvent {
  const AudioEvent();
}

class PitchDetectedEvent extends AudioEvent {
  final double frequency;
  final double volume;
  const PitchDetectedEvent(this.frequency, this.volume);
}

class MetronomeBeatEvent extends AudioEvent {
  final int beatIndex;
  const MetronomeBeatEvent(this.beatIndex);
}

/// The entry point for the Audio Isolate
void audioIsolateEntry(SendPort mainSendPort) async {
  final receivePort = ReceivePort();
  mainSendPort.send(receivePort.sendPort);

  // Initialize SoLoud in the isolate if needed for sounds
  // Note: Capture logic would be here in a full implementation
  
  bool isTunerRunning = false;
  bool isMetronomeRunning = false;
  double bpm = 120.0;
  
  final stopwatch = Stopwatch()..start();
  double microsPerBeat = (60 * 1000000) / bpm;
  double nextBeatMicros = stopwatch.elapsedMicroseconds.toDouble();

  // Command listener
  receivePort.listen((message) {
    if (message is StartTunerCommand) {
      isTunerRunning = true;
    } else if (message is StopTunerCommand) {
      isTunerRunning = false;
    } else if (message is UpdateMetronomeCommand) {
      isMetronomeRunning = message.isRunning;
      bpm = message.bpm;
      microsPerBeat = (60 * 1000000) / bpm;
      if (isMetronomeRunning) {
        nextBeatMicros = stopwatch.elapsedMicroseconds.toDouble();
      }
    }
  });

  // High-frequency processing loop (Cooperative)
  // We use 1ms to keep the event loop responsive for commands
  Timer.periodic(const Duration(milliseconds: 1), (timer) {
    if (isMetronomeRunning) {
      final currentMicros = stopwatch.elapsedMicroseconds;
      if (currentMicros >= nextBeatMicros) {
        mainSendPort.send(const MetronomeBeatEvent(0));
        nextBeatMicros += microsPerBeat;
        
        // Safety: if we fall behind more than 1 beat, skip to catch up
        if (currentMicros > nextBeatMicros + microsPerBeat) {
          nextBeatMicros = currentMicros + microsPerBeat;
        }
      }
    }
    
    if (isTunerRunning) {
      // Here we would run PitchDetector.detectPitch(buffer)
      // This requires a real audio stream integration (e.g. ObOE via FFI or a capture plugin)
    }
  });
}
