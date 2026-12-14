pub const BLOCK: usize = 1536;
const STEP: usize = BLOCK / 4;
const WINDOW: usize = STEP * 4;
const MAX_LAG: usize = 402; // 48 kHz / 4 / 30 Hz, with interpolation neighbours

pub struct Analyzer {
    signal: [f32; WINDOW],
    recent: [f32; 3],
    blocks: usize,
}

impl Default for Analyzer {
    fn default() -> Self {
        Self {
            signal: [0.0; WINDOW],
            recent: [0.0; 3],
            blocks: 0,
        }
    }
}

impl Analyzer {
    /// Mono 16-bit PCM at 44.1 or 48 kHz. No allocation on the audio path.
    pub fn push(&mut self, pcm: &[i16; BLOCK], rate: u32) -> Option<f32> {
        if !matches!(rate, 44100 | 48000) {
            return None;
        }
        self.signal.copy_within(STEP.., 0);
        let tail = &mut self.signal[WINDOW - STEP..];
        let mut sum = 0.0;
        let mut energy = 0.0;
        for (out, chunk) in tail.iter_mut().zip(pcm.chunks_exact(4)) {
            *out = chunk.iter().map(|&s| s as f32).sum::<f32>() * 0.25;
            sum += *out;
            energy += *out * *out;
        }
        self.blocks = (self.blocks + 1).min(4);
        let variance = energy / STEP as f32 - (sum / STEP as f32).powi(2);
        if self.blocks < 4 || variance < 32.0 * 32.0 {
            self.recent.fill(0.0);
            return None;
        }

        let Some(hz) = yin(&self.signal, rate as f32 / 4.0) else {
            self.recent.fill(0.0);
            return None;
        };
        self.recent.rotate_left(1);
        self.recent[2] = hz;
        if self.recent[1] == 0.0 {
            return None;
        }
        let mut estimates = self.recent;
        estimates.sort_unstable_by(f32::total_cmp);
        Some(estimates[1])
    }
}

/// YIN cumulative mean normalized difference. Compare equal-length slices for
/// every lag so longer periods do not win simply by having fewer samples.
fn yin(signal: &[f32; WINDOW], rate: f32) -> Option<f32> {
    const LENGTH: usize = WINDOW - MAX_LAG;
    let mut diff = [0.0; MAX_LAG + 1];
    let mut total = 0.0;
    let mut refine = None;
    for lag in 1..=MAX_LAG {
        let shifted = &signal[lag..lag + LENGTH];
        let mut sum = 0.0;
        for (&a, &b) in signal[..LENGTH].iter().zip(shifted) {
            let d = a - b;
            sum += d * d;
        }
        diff[lag] = sum;
        total += sum;
        if refine.is_none()
            && lag >= 6
            && sum >= diff[lag - 1]
            && diff[lag - 1] * ((lag - 1) as f32) < 0.15 * (total - sum)
        {
            // Interpolate the first valley before projecting it over several
            // cycles. Rounding first can select a neighbouring cycle at high Hz.
            let first = interpolate(&diff, lag - 1);
            let cycles = (48.0 / first).floor().max(1.0);
            let center = (first * cycles).round() as usize;
            refine = Some((center, cycles));
        }
        if let Some((center, cycles)) = refine
            && lag >= center + 2
        {
            let peak = (center - 1..=center + 1).min_by(|&a, &b| diff[a].total_cmp(&diff[b]))?;
            let hz = rate * cycles / interpolate(&diff, peak);
            return (30.0..=2100.0).contains(&hz).then_some(hz);
        }
    }
    None
}

fn interpolate(diff: &[f32], peak: usize) -> f32 {
    let (left, mid, right) = (diff[peak - 1], diff[peak], diff[peak + 1]);
    let offset = 0.5 * (left - right) / (left + right - 2.0 * mid).max(1e-8);
    peak as f32 + offset.clamp(-0.5, 0.5)
}
