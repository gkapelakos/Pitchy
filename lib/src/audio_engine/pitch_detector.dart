import 'dart:typed_data';

class PitchDetector {
  final int sampleRate;
  final int bufferSize;
  final double threshold = 0.10;

  PitchDetector({required this.sampleRate, required this.bufferSize});

  /// Detects pitch using the YIN algorithm.
  /// Returns frequency in Hz, or -1.0 if no pitch detected.
  double detectPitch(Float32List buffer) {
    // 1. Difference Function
    final yinBuffer = Float32List(bufferSize ~/ 2);
    for (int tau = 0; tau < yinBuffer.length; tau++) {
      for (int i = 0; i < yinBuffer.length; i++) {
        double delta = buffer[i] - buffer[i + tau];
        yinBuffer[tau] += delta * delta;
      }
    }

    // 2. Cumulative Mean Normalized Difference Function
    yinBuffer[0] = 1.0;
    double runningSum = 0.0;
    for (int tau = 1; tau < yinBuffer.length; tau++) {
      runningSum += yinBuffer[tau];
      yinBuffer[tau] *= tau / runningSum;
    }

    // 3. Absolute Threshold
    int tauEstimate = -1;
    for (int tau = 2; tau < yinBuffer.length; tau++) {
      if (yinBuffer[tau] < threshold) {
        while (tau + 1 < yinBuffer.length && yinBuffer[tau + 1] < yinBuffer[tau]) {
          tau++;
        }
        tauEstimate = tau;
        break;
      }
    }

    // If no dip below threshold found, find the absolute minimum
    if (tauEstimate == -1) {
      double minVal = 1.0;
      for (int tau = 2; tau < yinBuffer.length; tau++) {
        if (yinBuffer[tau] < minVal) {
          minVal = yinBuffer[tau];
          tauEstimate = tau;
        }
      }
      if (minVal > 0.5) return -1.0; // Too Much Error
    }

    // 4. Parabolic Interpolation
    double betterTau;
    if (tauEstimate > 0 && tauEstimate < yinBuffer.length - 1) {
      double s0 = yinBuffer[tauEstimate - 1];
      double s1 = yinBuffer[tauEstimate];
      double s2 = yinBuffer[tauEstimate + 1];
      betterTau = tauEstimate + (s2 - s0) / (2 * (2 * s1 - s2 - s0));
    } else {
      betterTau = tauEstimate.toDouble();
    }

    return sampleRate / betterTau;
  }
}
