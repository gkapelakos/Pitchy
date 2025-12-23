import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:riverpod_annotation/riverpod_annotation.dart';
import 'package:pitchy/src/audio_engine/audio_service.dart';

part 'metronome_page.g.dart';

class MetronomePage extends ConsumerWidget {
  const MetronomePage({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final audioState = ref.watch(audioControllerProvider);
    final audioNotifier = ref.read(audioControllerProvider.notifier);
    
    // Local state for UI responsiveness (BPM slider)
    final bpm = ref.watch(metronomeBpmProvider);
    final isRunning = ref.watch(metronomeRunningProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('Metronome'),
        centerTitle: true,
      ),
      body: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          _BeatIndicator(
            lastBeatTimestamp: audioState.lastBeatTimestamp,
            beatIndex: audioState.lastBeatIndex,
          ),
          const SizedBox(height: 48),
          Text(
            '${bpm.round()}',
            style: Theme.of(context).textTheme.displayLarge?.copyWith(
              fontWeight: FontWeight.bold,
              color: Theme.of(context).colorScheme.primary,
            ),
          ),
          Text(
            'BPM',
            style: Theme.of(context).textTheme.headlineSmall,
          ),
          const SizedBox(height: 48),
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 32.0),
            child: Slider(
              value: bpm,
              min: 30,
              max: 250,
              onChanged: (value) {
                ref.read(metronomeBpmProvider.notifier).set(value);
                if (isRunning) {
                  audioNotifier.updateMetronome(isRunning: true, bpm: value);
                }
              },
            ),
          ),
          const SizedBox(height: 48),
          FloatingActionButton.large(
            onPressed: () {
              final newRunning = !isRunning;
              ref.read(metronomeRunningProvider.notifier).set(newRunning);
              audioNotifier.updateMetronome(isRunning: newRunning, bpm: bpm);
            },
            child: Icon(isRunning ? Icons.stop : Icons.play_arrow),
          ),
        ],
      ),
    );
  }
}

class _BeatIndicator extends StatefulWidget {
  final int lastBeatTimestamp;
  final int beatIndex;

  const _BeatIndicator({
    required this.lastBeatTimestamp,
    required this.beatIndex,
  });

  @override
  State<_BeatIndicator> createState() => _BeatIndicatorState();
}

class _BeatIndicatorState extends State<_BeatIndicator> with SingleTickerProviderStateMixin {
  late AnimationController _controller;
  late Animation<double> _animation;

  @override
  void initState() {
    super.initState();
    _controller = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 150),
    );
    _animation = Tween<double>(begin: 1.0, end: 1.5).animate(
      CurvedAnimation(parent: _controller, curve: Curves.easeOut),
    );
  }

  @override
  void didUpdateWidget(_BeatIndicator oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (widget.lastBeatTimestamp != oldWidget.lastBeatTimestamp) {
      _controller.forward(from: 0.0).then((_) => _controller.reverse());
    }
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return ScaleTransition(
      scale: _animation,
      child: Container(
        width: 80,
        height: 80,
        decoration: BoxDecoration(
          shape: BoxShape.circle,
          color: Theme.of(context).colorScheme.primaryContainer,
          border: Border.all(
            color: Theme.of(context).colorScheme.primary,
            width: 4,
          ),
        ),
      ),
    );
  }
}

@riverpod
class MetronomeBpm extends _$MetronomeBpm {
  @override
  double build() => 120.0;
  
  void set(double value) => state = value;
}

@riverpod
class MetronomeRunning extends _$MetronomeRunning {
  @override
  bool build() => false;
  
  void set(bool value) => state = value;
}
