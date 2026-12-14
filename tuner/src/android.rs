use crate::{Analyzer, BLOCK, PRESETS, tune};
use jni::{
    JNIEnv,
    objects::{JFloatArray, JObject, JShortArray},
    sys::{JNI_FALSE, JNI_TRUE, jboolean, jint, jintArray},
};
use std::cell::RefCell;

// AudioRecord runs on a dedicated thread per session. Its thread-local analyzer
// drops with that thread, so Java never owns a native pointer or stale history.
thread_local! {
    static ANALYZER: RefCell<Analyzer> = RefCell::new(Analyzer::default());
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_antigravity_pitchy_Tuner_strings(
    env: JNIEnv,
    _: JObject,
    preset: jint,
) -> jintArray {
    let Some(notes) = PRESETS.get(preset as usize) else {
        return std::ptr::null_mut();
    };
    let Ok(result) = env.new_int_array(notes.len() as i32) else {
        return std::ptr::null_mut();
    };
    if env.set_int_array_region(&result, 0, notes).is_err() {
        return std::ptr::null_mut();
    }
    result.into_raw()
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_antigravity_pitchy_Tuner_process(
    env: JNIEnv,
    _: JObject,
    samples: JShortArray,
    rate: jint,
    preset: jint,
    lock: jint,
    reference: jint,
    out: JFloatArray,
) -> jboolean {
    let mut pcm = [0; BLOCK];
    if env.get_short_array_region(&samples, 0, &mut pcm).is_err() {
        return JNI_FALSE;
    }
    let hz = ANALYZER.with(|a| a.borrow_mut().push(&pcm, rate as u32));
    let Some(r) = hz.and_then(|hz| tune(hz, reference, preset as usize, lock)) else {
        return JNI_FALSE;
    };
    if env
        .set_float_array_region(&out, 0, &[r.target as f32, r.cents, r.hz])
        .is_ok()
    {
        JNI_TRUE
    } else {
        JNI_FALSE
    }
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_antigravity_pitchy_Tuner_frequency(
    _: JNIEnv,
    _: JObject,
    note: jint,
    reference: jint,
) -> f32 {
    reference as f32 * 2.0_f32.powf((note as f32 - 69.0) / 12.0)
}
