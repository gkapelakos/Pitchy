//! Single-note tuner. The audio thread owns one Analyzer per recording session.
mod android;
mod pitch;

pub use pitch::{Analyzer, BLOCK};

/// Open strings in playing order, expressed as MIDI notes. Index zero is chromatic.
pub const PRESETS: &[&[i32]] = &[
    &[],
    &[40, 45, 50, 55, 59, 64], // Guitar
    &[28, 33, 38, 43],         // Bass
    &[55, 62, 69, 76],         // Violin
    &[67, 60, 64, 69],         // Re-entrant ukulele
    &[50, 57, 62],             // Trichordo, lower note of each course
    &[48, 53, 57, 62],         // Tetrachordo
    // Append only: Android persists preset indices.
    &[38, 45, 50, 55, 59, 64], // Drop D
    &[39, 44, 49, 54, 58, 63], // Half step down
    &[38, 43, 48, 53, 57, 62], // Whole step down
    &[36, 43, 48, 53, 57, 62], // Drop C
    &[38, 45, 50, 55, 57, 62], // DADGAD
    &[38, 45, 50, 54, 57, 62], // Open D
    &[38, 43, 50, 55, 59, 62], // Open G
];

#[derive(Debug)]
pub struct Reading {
    pub target: i32,
    pub cents: f32,
    pub hz: f32,
}

/// Compare on a logarithmic scale. A locked target never follows the input,
/// even when a string is more than a semitone out of tune.
pub fn tune(hz: f32, reference: i32, preset: usize, lock: i32) -> Option<Reading> {
    let strings = *PRESETS.get(preset)?;
    if !(30.0..=2100.0).contains(&hz) || !(415..=466).contains(&reference) {
        return None;
    }
    let midi = 69.0 + 12.0 * (hz / reference as f32).log2();
    let target = if lock >= 0 {
        if strings.is_empty() && (24..=95).contains(&lock) || strings.contains(&lock) {
            lock
        } else {
            return None;
        }
    } else {
        strings
            .iter()
            .copied()
            .min_by(|a, b| {
                (midi - *a as f32)
                    .abs()
                    .total_cmp(&(midi - *b as f32).abs())
            })
            .unwrap_or_else(|| midi.round() as i32)
    };
    Some(Reading {
        target,
        cents: (midi - target as f32) * 100.0,
        hz,
    })
}
