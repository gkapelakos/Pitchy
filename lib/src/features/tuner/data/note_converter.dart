import 'dart:math' as math;

class NoteInfo {
  final String name;
  final double centsOff;
  final int octave;

  NoteInfo({required this.name, required this.centsOff, required this.octave});
}

class NoteConverter {
  static const List<String> _noteNames = [
    'C', 'C#', 'D', 'D#', 'E', 'F', 'F#', 'G', 'G#', 'A', 'A#', 'B'
  ];

  static NoteInfo? fromFrequency(double frequency) {
    if (frequency <= 0) return null;

    // A4 = 440Hz
    // n = 12 * log2(f / 440) + 69
    double n = 12 * (math.log(frequency / 440.0) / math.log(2)) + 69;
    int midiNote = n.round();
    
    double centsOff = (n - midiNote) * 100;
    int noteIndex = midiNote % 12;
    int octave = (midiNote ~/ 12) - 1;

    return NoteInfo(
      name: _noteNames[noteIndex],
      centsOff: centsOff,
      octave: octave,
    );
  }
}
