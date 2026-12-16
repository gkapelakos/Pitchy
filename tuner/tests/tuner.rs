use pitchy::{Analyzer, BLOCK, PRESETS, tune};
use std::f32::consts::TAU;

fn note(midi: i32) -> f32 {
    440.0 * 2.0_f32.powf((midi - 69) as f32 / 12.0)
}

fn play(analyzer: &mut Analyzer, rate: u32, hz: f32, harmonics: bool) -> Option<f32> {
    let mut reading = None;
    for block in 0..7 {
        let samples = std::array::from_fn(|i| {
            let time = (block * BLOCK + i) as f32 / rate as f32;
            let phase = time * hz * TAU;
            let mut wave = phase.sin();
            if harmonics {
                wave += 1.2 * (2.0 * phase).sin() + 0.4 * (3.0 * phase).cos();
                wave *= (-3.0 * time).exp();
            }
            (wave * 9000.0) as i16
        });
        reading = analyzer.push(&samples, rate);
    }
    reading
}

#[test]
fn full_manual_range_both_sample_rates() {
    for rate in [44100, 48000] {
        for midi in 24..=95 {
            let expected = note(midi);
            let result = play(&mut Analyzer::default(), rate, expected, false)
                .unwrap_or_else(|| panic!("missing MIDI {midi} at {rate}"));
            let reading = tune(result, 440, 0, -1).unwrap();
            assert_eq!(reading.target, midi, "{rate} Hz, {reading:?}");
            assert!(reading.cents.abs() < 2.0, "{rate} Hz, {reading:?}");
        }
    }
}

#[test]
fn plucked_strings_with_stronger_second_harmonic() {
    for (preset, strings) in PRESETS.iter().enumerate() {
        for &midi in *strings {
            let hz = play(&mut Analyzer::default(), 48000, note(midi), true).unwrap();
            let r = tune(hz, 440, preset, -1).unwrap();
            assert_eq!(r.target, midi);
            assert!(r.cents.abs() < 2.0, "{r:?}");
        }
    }
}

#[test]
fn stops_on_silence_dc_and_noise() {
    let mut a = Analyzer::default();
    assert!(play(&mut a, 44100, 110.0, false).is_some());
    assert!(a.push(&[0; BLOCK], 44100).is_none());
    assert!(a.push(&[500; BLOCK], 44100).is_none());
    let mut seed = 41_u32;
    for _ in 0..10 {
        let noise = std::array::from_fn(|_| {
            seed = seed.wrapping_mul(1664525).wrapping_add(1013904223);
            (seed >> 16) as i16
        });
        assert!(a.push(&noise, 44100).is_none());
    }
}

#[test]
fn lock_reference_and_direction() {
    assert_eq!(tune(432.0, 432, 0, -1).unwrap().cents, 0.0);
    assert_eq!(tune(note(46), 440, 1, -1).unwrap().target, 45);
    for cents in [-160.0, -17.5, 5.0, 110.0] {
        let hz = 110.0 * 2.0_f32.powf(cents / 1200.0);
        let r = tune(hz, 440, 1, 45).unwrap();
        assert!((r.cents - cents).abs() < 0.01);
    }
    assert_eq!(tune(440.0, 440, 0, 57).unwrap().cents, 1200.0);
}

#[test]
fn invalid_inputs() {
    for hz in [f32::NAN, -5.0, 0.0, f32::INFINITY] {
        assert!(tune(hz, 440, 0, -1).is_none());
    }
    assert!(tune(440.0, 440, 1, 69).is_none());
    assert!(tune(440.0, 440, 100, -1).is_none());
    assert!(tune(440.0, 0, 0, -1).is_none());
}

#[test]
fn drop_d_tracks_both_d_strings_and_rejects_old_low_e_lock() {
    assert_eq!(PRESETS[7], &[38, 45, 50, 55, 59, 64]);
    for target in [38, 50] {
        assert_eq!(tune(note(target), 440, 7, -1).unwrap().target, target);
    }
    assert!(tune(note(40), 440, 7, 40).is_none());
}
