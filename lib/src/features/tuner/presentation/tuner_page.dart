import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:riverpod_annotation/riverpod_annotation.dart';
import 'package:pitchy/src/audio_engine/audio_service.dart';
import 'package:pitchy/src/features/tuner/data/note_converter.dart';

part 'tuner_page.g.dart';

class TunerPage extends ConsumerWidget {
  const TunerPage({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final audioState = ref.watch(audioControllerProvider);
    final noteInfo = NoteConverter.fromFrequency(audioState.currentFrequency);
    final isTuning = ref.watch(tunerRunningProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('Instrument Tuner'),
        centerTitle: true,
      ),
      body: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          if (noteInfo != null && isTuning) ...[
            Text(
              '${noteInfo.name}${noteInfo.octave}',
              style: Theme.of(context).textTheme.displayLarge?.copyWith(
                fontSize: 100,
                fontWeight: FontWeight.bold,
              ),
            ),
            const SizedBox(height: 16),
            Text(
              '${audioState.currentFrequency.toStringAsFixed(1)} Hz',
              style: Theme.of(context).textTheme.titleLarge,
            ),
            const SizedBox(height: 48),
            _CentsIndicator(cents: noteInfo.centsOff),
          ] else
            const Text('Play a note to start tuning'),
          const SizedBox(height: 100),
          FloatingActionButton.large(
            onPressed: () {
              final newRunning = !isTuning;
              ref.read(tunerRunningProvider.notifier).set(newRunning);
              if (newRunning) {
                ref.read(audioControllerProvider.notifier).startTuner();
              } else {
                ref.read(audioControllerProvider.notifier).stopTuner();
              }
            },
            child: Icon(isTuning ? Icons.mic : Icons.mic_off),
          ),
        ],
      ),
    );
  }
}

class _CentsIndicator extends StatelessWidget {
  final double cents;

  const _CentsIndicator({required this.cents});

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 40),
          child: CustomPaint(
            size: const Size(double.infinity, 20),
            painter: _CentsPainter(
              cents: cents,
              color: Theme.of(context).colorScheme.primary,
              onColor: Theme.of(context).colorScheme.tertiary,
            ),
          ),
        ),
        const SizedBox(height: 8),
        Text(
          '${cents > 0 ? "+" : ""}${cents.toStringAsFixed(0)} cents',
          style: TextStyle(
            color: cents.abs() < 5 ? Colors.green : Colors.orange,
            fontWeight: FontWeight.bold,
          ),
        ),
      ],
    );
  }
}

class _CentsPainter extends CustomPainter {
  final double cents;
  final Color color;
  final Color onColor;

  _CentsPainter({required this.cents, required this.color, required this.onColor});

  @override
  void paint(Canvas canvas, Size size) {
    final paint = Paint()
      ..color = color.withValues(alpha: 0.3)
      ..strokeWidth = 2;

    // Draw scale
    canvas.drawLine(Offset(0, size.height / 2), Offset(size.width, size.height / 2), paint);
    canvas.drawLine(Offset(size.width / 2, 0), Offset(size.width / 2, size.height), paint..strokeWidth = 4);

    // Draw indicator
    final indicatorPaint = Paint()
      ..color = cents.abs() < 5 ? Colors.green : onColor
      ..strokeWidth = 6
      ..strokeCap = StrokeCap.round;

    double x = (size.width / 2) + (cents / 50) * (size.width / 2);
    x = x.clamp(0, size.width);
    
    canvas.drawLine(Offset(x, 0), Offset(x, size.height), indicatorPaint);
  }

  @override
  bool shouldRepaint(covariant _CentsPainter oldDelegate) => oldDelegate.cents != cents;
}

@riverpod
class TunerRunning extends _$TunerRunning {
  @override
  bool build() => false;
  
  void set(bool value) => state = value;
}
