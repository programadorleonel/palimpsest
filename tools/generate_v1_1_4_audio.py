#!/usr/bin/env python3
"""
PALIMPSEST v1.1.4 Procedural Cyber-Brutalist Audio Synthesis Suite!
Synthesizes 25 clean, non-clipping Vorbis .ogg audio assets using numpy + scipy + ffmpeg:
  - Stereo seamless-loop soundscapes (megastructure drone, high-energy, urban ruins, silicon, safe zone)
  - Stereo seamless-loop reactive Safeguard Threat Pulse (68 BPM industrial dark-ambient)
  - Mono 3D-positional SFX with tailored attenuation distances for OpenAL + Sound Physics Remastered:
    distant structural groans, metallic thunder, heavy/light armor foley, weapon equip & GBE charge loop,
    GBE thermal cooldown vent, 3-phase hydraulic blast doors, colossal robot seismic steps & sonar ping,
    Safeguard digital teleport/scanner/vocalizations, diegetic UI clicks & filtered radio Audio Logs!
"""

import json
import subprocess
import tempfile
from pathlib import Path
import numpy as np
from scipy import signal
from scipy.io import wavfile

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src" / "main" / "resources" / "assets" / "palimpsest"
SND_DIR = ASSETS / "sounds"
SOUNDS_JSON = ASSETS / "sounds.json"
SR = 44100

def normalize(x: np.ndarray, peak=0.82) -> np.ndarray:
    mx = float(np.max(np.abs(x))) + 1e-9
    return np.clip(x * (peak / mx), -0.98, 0.98)

def lowpass(x, cutoff, order=3):
    sos = signal.butter(order, min(cutoff, SR * 0.45), btype="low", fs=SR, output="sos")
    return signal.sosfiltfilt(sos, x, axis=0)

def highpass(x, cutoff, order=3):
    sos = signal.butter(order, max(20.0, cutoff), btype="high", fs=SR, output="sos")
    return signal.sosfiltfilt(sos, x, axis=0)

def bandpass(x, lo, hi, order=3):
    sos = signal.butter(order, [max(20.0, lo), min(hi, SR * 0.45)], btype="band", fs=SR, output="sos")
    return signal.sosfiltfilt(sos, x, axis=0)

def make_seamless_loop(buf: np.ndarray, xfade_sec=0.45) -> np.ndarray:
    """Overlap-add crossfade tail onto head for 100% clickless seamless looping!"""
    xf = int(xfade_sec * SR)
    if buf.shape[0] <= xf * 2:
        return buf
    body = buf[:-xf].copy()
    tail = buf[-xf:]
    ramp = np.linspace(0.0, 1.0, xf)
    fade_in = 0.5 - 0.5 * np.cos(np.pi * ramp)
    fade_out = 1.0 - fade_in
    if buf.ndim == 2:
        fade_in = fade_in[:, None]
        fade_out = fade_out[:, None]
    body[:xf] = body[:xf] * fade_in + tail * fade_out
    return body

def add_reverb_tail(x: np.ndarray, decay=0.42, delays_ms=(37, 73, 131, 211)):
    out = x.copy()
    for i, ms in enumerate(delays_ms):
        d = int(SR * ms / 1000.0)
        g = decay * (0.72 ** i)
        if d < out.shape[0]:
            out[d:] += x[:-d] * g
    return out

def encode_ogg(name: str, audio: np.ndarray, stereo: bool):
    SND_DIR.mkdir(parents=True, exist_ok=True)
    audio = normalize(audio, 0.84)
    if stereo and audio.ndim == 1:
        audio = np.stack([audio, audio], axis=1)
    elif not stereo and audio.ndim == 2:
        audio = np.mean(audio, axis=1)
    pcm16 = (np.clip(audio, -1.0, 1.0) * 32767.0).astype(np.int16)
    ogg_path = SND_DIR / f"{name}.ogg"
    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as tf:
        wav_path = Path(tf.name)
    try:
        wavfile.write(str(wav_path), SR, pcm16)
        ch = "2" if stereo else "1"
        cmd = ["ffmpeg", "-y", "-loglevel", "error", "-i", str(wav_path),
               "-ac", ch, "-ar", str(SR), "-c:a", "libvorbis", "-q:a", "4", str(ogg_path)]
        subprocess.run(cmd, check=True)
    finally:
        wav_path.unlink(missing_ok=True)

def build_all_sounds():
    rng = np.random.default_rng(2089114)

    # -------------------------------------------------------------------------
    # 1. STEREO SEAMLESS-LOOP SOUNDSCAPES (5) + REACTIVE THREAT PULSE (1)
    # -------------------------------------------------------------------------
    # 1a. soundscape_megastructure_drone (6.5s seamless stereo)
    dur = 6.5
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    sub = 0.55 * np.sin(2 * np.pi * 40.0 * t) + 0.30 * np.sin(2 * np.pi * 60.0 * t) + 0.16 * np.sin(2 * np.pi * 80.5 * t)
    wind_l = bandpass(rng.standard_normal(t.size), 140, 520) * (0.28 + 0.14 * np.sin(2 * np.pi * 0.32 * t))
    wind_r = bandpass(rng.standard_normal(t.size), 160, 560) * (0.28 + 0.14 * np.cos(2 * np.pi * 0.32 * t))
    metal_res = 0.08 * np.sin(2 * np.pi * 196.0 * t + 1.5 * np.sin(2 * np.pi * 0.4 * t))
    encode_ogg("soundscape_megastructure_drone", make_seamless_loop(np.stack([sub + wind_l + metal_res, sub + wind_r - metal_res * 0.8], axis=1), 0.6), True)

    # 1b. soundscape_high_energy (6.0s stereo transformer hum + static crackle)
    dur = 6.0
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    hum = 0.42 * np.sin(2 * np.pi * 60.0 * t) + 0.28 * np.sin(2 * np.pi * 120.0 * t) + 0.14 * np.sin(2 * np.pi * 180.0 * t)
    air_l = bandpass(rng.standard_normal(t.size), 800, 4800) * 0.14
    air_r = bandpass(rng.standard_normal(t.size), 900, 5200) * 0.14
    # Sparse electrostatic crackle ticks
    for _ in range(18):
        idx = int(rng.integers(2000, t.size - 2000))
        sp = highpass(rng.standard_normal(400), 2200) * np.exp(-np.linspace(0, 8, 400)) * 0.35
        if rng.random() > 0.5: air_l[idx:idx+400] += sp
        else: air_r[idx:idx+400] += sp
    encode_ogg("soundscape_high_energy", make_seamless_loop(np.stack([hum + air_l, hum + air_r], axis=1), 0.5), True)

    # 1c. soundscape_urban_ruins (6.5s stereo ventilation + drips + dim fluorescent hum)
    dur = 6.5
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    vent = bandpass(rng.standard_normal(t.size), 95, 340) * 0.36
    fluor = 0.09 * np.sin(2 * np.pi * 100.0 * t) + 0.04 * np.sin(2 * np.pi * 200.0 * t)
    l_ch = vent + fluor
    r_ch = bandpass(rng.standard_normal(t.size), 95, 340) * 0.36 + fluor
    # Metallic water drips inside rusted pipes
    for pos in (0.9, 2.4, 3.8, 5.1):
        i0 = int(pos * SR)
        dt = np.linspace(0, 0.22, int(0.22 * SR))
        drip = np.sin(2 * np.pi * (820 + 680 * dt) * dt) * np.exp(-dt * 24.0) * 0.32
        drip = add_reverb_tail(drip, 0.38, (45, 95))
        if int(pos * 10) % 2 == 0: l_ch[i0:i0+drip.size] += drip
        else: r_ch[i0:i0+drip.size] += drip
    encode_ogg("soundscape_urban_ruins", make_seamless_loop(np.stack([l_ch, r_ch], axis=1), 0.5), True)

    # 1d. soundscape_silicon (6.0s eerie organic-synthetic pulses + digital warble)
    dur = 6.0
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    pulse = np.sin(2 * np.pi * 52.0 * t) * (0.45 + 0.35 * np.sin(2 * np.pi * 0.85 * t))
    warble_l = 0.14 * np.sin(2 * np.pi * (240 + 48 * np.sin(2 * np.pi * 1.4 * t)) * t)
    warble_r = 0.14 * np.sin(2 * np.pi * (247 + 44 * np.cos(2 * np.pi * 1.1 * t)) * t)
    chitin = bandpass(rng.standard_normal(t.size), 1400, 3800) * 0.08 * (np.sin(2 * np.pi * 3.5 * t) > 0.85)
    encode_ogg("soundscape_silicon", make_seamless_loop(np.stack([pulse + warble_l + chitin, pulse + warble_r + chitin * 0.7], axis=1), 0.5), True)

    # 1e. soundscape_safe_zone (6.0s muffled warm allied generator + soft enclave radio)
    dur = 6.0
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    gen = 0.42 * np.sin(2 * np.pi * 55.0 * t) + 0.20 * np.sin(2 * np.pi * 110.0 * t) + 0.08 * np.sin(2 * np.pi * 165.0 * t)
    warm = lowpass(rng.standard_normal(t.size), 260) * 0.25
    radio = 0.06 * np.sin(2 * np.pi * 520.0 * t) * np.exp(-((t % 2.0 - 0.6) ** 2) * 35.0)
    encode_ogg("soundscape_safe_zone", make_seamless_loop(np.stack([gen + warm + radio, gen + warm * 0.92 + radio * 0.7], axis=1), 0.5), True)

    # 1f. threat_pulse_loop (7.0588s = exact 8 beats @ 68 BPM industrial dark-ambient Safeguard pulse!)
    beat = 60.0 / 68.0
    dur = beat * 8.0
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    env = np.zeros_like(t)
    for b in range(8):
        bt = t - b * beat
        mask = (bt >= 0) & (bt < 0.45)
        w = 1.0 if b % 2 == 0 else 0.62
        env[mask] += w * np.exp(-bt[mask] * 7.5)
    bass = np.tanh(2.1 * np.sin(2 * np.pi * 46.0 * t) * env) * 0.68
    sub_pad = 0.24 * np.sin(2 * np.pi * 92.0 * t) + 0.14 * np.sin(2 * np.pi * 138.0 * t) * (0.5 + 0.5 * np.sin(2 * np.pi * (t / dur)))
    tick = bandpass(rng.standard_normal(t.size), 2200, 5200) * 0.14 * np.exp(-((t % (beat * 0.5)) * 45.0))
    encode_ogg("threat_pulse_loop", np.stack([bass + sub_pad + tick, bass + sub_pad + tick * 0.85], axis=1), True)

    # -------------------------------------------------------------------------
    # 2. DISTANT SCALE & ENVIRONMENTAL MONO 3D SFX (2)
    # -------------------------------------------------------------------------
    # 2a. distant_structure_groan (3.8s colossal bending metal groan)
    dur = 3.8
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    env = np.sin(np.pi * t / dur) ** 1.3
    f = 78.0 - 26.0 * (t / dur) + 4.0 * np.sin(2 * np.pi * 1.1 * t)
    phase = 2 * np.pi * np.cumsum(f) / SR
    groan = (0.55 * np.sin(phase) + 0.30 * np.sin(phase * 1.51) + 0.18 * np.sin(phase * 2.97)) * env
    groan += bandpass(rng.standard_normal(t.size), 120, 420) * 0.18 * env
    encode_ogg("distant_structure_groan", add_reverb_tail(groan, 0.55, (65, 140, 240)), False)

    # 2b. distant_thunder_metal (3.0s dry electric discharge reverberating on steel)
    dur = 3.0
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    crack = highpass(rng.standard_normal(t.size), 700) * np.exp(-t * 14.0) * 0.75
    boom = lowpass(rng.standard_normal(t.size), 220) * np.exp(-t * 1.5) * 0.90
    ring = np.sin(2 * np.pi * 112.0 * t) * np.exp(-t * 2.2) * 0.25
    encode_ogg("distant_thunder_metal", add_reverb_tail(crack + boom + ring, 0.48, (55, 130, 220)), False)

    # -------------------------------------------------------------------------
    # 3. ARMOR FOLEY & WEAPON MECHANICS (5)
    # -------------------------------------------------------------------------
    # 3a. armor_heavy_step (0.34s steel plate clank + low hydraulic servo)
    dur = 0.34
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    thud = np.sin(2 * np.pi * (88 - 40 * t) * t) * np.exp(-t * 24.0) * 0.70
    clank = bandpass(rng.standard_normal(t.size), 900, 3100) * np.exp(-t * 32.0) * 0.42
    servo = np.sin(2 * np.pi * (420 + 240 * t) * t) * np.exp(-((t - 0.12) ** 2) * 280.0) * 0.18
    encode_ogg("armor_heavy_step", thud + clank + servo, False)

    # 3b. armor_light_step (0.20s synthetic cloth swish + crisp dry tap)
    dur = 0.20
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    swish = bandpass(rng.standard_normal(t.size), 1400, 4600) * np.sin(np.pi * t / dur) * 0.30
    tap = lowpass(rng.standard_normal(t.size), 600) * np.exp(-t * 42.0) * 0.50
    encode_ogg("armor_light_step", swish + tap, False)

    # 3c. weapon_equip_click (0.36s mechanical latch + magnetic lock + cap prime)
    dur = 0.36
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    c1 = bandpass(rng.standard_normal(t.size), 1800, 5600) * np.exp(-t * 65.0) * 0.70
    t2 = np.maximum(0.0, t - 0.11)
    c2 = (bandpass(rng.standard_normal(t.size), 1100, 3600) * np.exp(-t2 * 50.0) * (t >= 0.11)) * 0.65
    prime = np.sin(2 * np.pi * (380 + 520 * t2) * t2) * np.exp(-t2 * 14.0) * (t >= 0.11) * 0.28
    encode_ogg("weapon_equip_click", c1 + c2 + prime, False)

    # 3d. gbe_charge_loop (2.4s seamless rising plasma-gravity harmonic hum)
    dur = 2.4
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    base = (0.45 * np.sin(2 * np.pi * 110.0 * t)
            + 0.30 * np.sin(2 * np.pi * 220.0 * t + 0.4 * np.sin(2 * np.pi * 4.0 * t))
            + 0.18 * np.sin(2 * np.pi * 440.0 * t)
            + 0.12 * bandpass(rng.standard_normal(t.size), 1200, 3600))
    encode_ogg("gbe_charge_loop", make_seamless_loop(base, 0.25), False)

    # 3e. gbe_cooldown_vent (1.1s pressurized thermal hiss + metallic barrel ping)
    dur = 1.1
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    hiss = bandpass(rng.standard_normal(t.size), 2200, 8200) * np.exp(-t * 3.4) * 0.65
    ping = np.sin(2 * np.pi * 1640.0 * t) * np.exp(-t * 9.0) * 0.26 + np.sin(2 * np.pi * 820.0 * t) * np.exp(-t * 6.0) * 0.22
    encode_ogg("gbe_cooldown_vent", add_reverb_tail(hiss + ping, 0.32, (42, 88)), False)

    # -------------------------------------------------------------------------
    # 4. MULTI-PHASE MEGA-STRUCTURAL BLAST DOORS (3)
    # -------------------------------------------------------------------------
    # 4a. door_hydraulic_unlock (0.42s pneumatic hiss + bolt pop)
    dur = 0.42
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    bolt = np.sin(2 * np.pi * 145.0 * t) * np.exp(-t * 28.0) * 0.72
    air = bandpass(rng.standard_normal(t.size), 1600, 6200) * np.exp(-np.maximum(0.0, t - 0.06) * 10.0) * (t >= 0.06) * 0.55
    encode_ogg("door_hydraulic_unlock", bolt + air, False)

    # 4b. door_heavy_slide (0.85s heavy steel scraping rail)
    dur = 0.85
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    env = np.sin(np.pi * t / dur) ** 0.7
    scrape = (bandpass(rng.standard_normal(t.size), 140, 920) * 0.65
              + 0.28 * np.sin(2 * np.pi * 92.0 * t)
              + 0.16 * np.sin(2 * np.pi * 238.0 * t)) * env
    encode_ogg("door_heavy_slide", add_reverb_tail(scrape, 0.35, (38, 82)), False)

    # 4c. door_impact_seal (0.75s seismic locking slam + magnetic lock tone)
    dur = 0.75
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    slam = np.sin(2 * np.pi * (68 - 32 * t) * t) * np.exp(-t * 10.0) * 0.88
    clang = bandpass(rng.standard_normal(t.size), 320, 1800) * np.exp(-t * 16.0) * 0.52
    lock = np.sin(2 * np.pi * 520.0 * t) * np.exp(-np.maximum(0.0, t - 0.14) * 20.0) * (t >= 0.14) * 0.20
    encode_ogg("door_impact_seal", add_reverb_tail(slam + clang + lock, 0.42, (48, 110)), False)

    # -------------------------------------------------------------------------
    # 5. COLOSSAL ROBOTS & SAFEGUARD SIGNATURES (5)
    # -------------------------------------------------------------------------
    # 5a. colossus_seismic_step (0.95s 38Hz seismic sub-thud + massive gear clank)
    dur = 0.95
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    sub = np.sin(2 * np.pi * (46 - 18 * t) * t) * np.exp(-t * 6.5) * 0.92
    grit = lowpass(rng.standard_normal(t.size), 420) * np.exp(-t * 11.0) * 0.60
    gear = np.sin(2 * np.pi * 265.0 * t) * np.exp(-t * 18.0) * 0.22
    encode_ogg("colossus_seismic_step", add_reverb_tail(sub + grit + gear, 0.48, (60, 145)), False)

    # 5b. colossus_sonar_ping (2.6s deep resonant industrial telemetry ping)
    dur = 2.6
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    ping = (0.65 * np.sin(2 * np.pi * 294.0 * t) + 0.30 * np.sin(2 * np.pi * 588.0 * t) + 0.14 * np.sin(2 * np.pi * 147.0 * t)) * np.exp(-t * 1.45)
    encode_ogg("colossus_sonar_ping", add_reverb_tail(ping, 0.52, (95, 210, 340)), False)

    # 5c. safeguard_teleport (0.72s razor digital crack + alien quantum drop)
    dur = 0.72
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    f = 2400.0 * np.exp(-t * 5.2) + 180.0
    sweep = np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 4.5) * 0.62
    crack = highpass(rng.standard_normal(t.size), 2800) * np.exp(-t * 34.0) * 0.78
    bitcrush = np.round(sweep * 6.0) / 6.0
    encode_ogg("safeguard_teleport", add_reverb_tail(0.55 * sweep + 0.35 * bitcrush + crack, 0.35, (40, 88)), False)

    # 5d. safeguard_scanner (0.58s cold biometric triple target-lock sweep)
    dur = 0.58
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    gate = ((t < 0.14) | ((t >= 0.20) & (t < 0.34)) | (t >= 0.40)).astype(float)
    tone = np.sin(2 * np.pi * (1180 + 420 * t) * t) * gate * np.exp(-t * 2.2) * 0.55
    encode_ogg("safeguard_scanner", tone, False)

    # 5e. safeguard_vocal (0.95s eerie distorted non-human metallic synth warning)
    dur = 0.95
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    env = np.sin(np.pi * t / dur)
    mod = np.sin(2 * np.pi * 34.0 * t)
    car = np.sin(2 * np.pi * (290 - 110 * t) * t + 3.2 * mod) * env
    encode_ogg("safeguard_vocal", add_reverb_tail(np.tanh(car * 1.8) * 0.65, 0.40, (44, 102)), False)

    # -------------------------------------------------------------------------
    # 6. DIEGETIC UI FEEDBACK & RADIO AUDIO LOGS (4)
    # -------------------------------------------------------------------------
    # 6a. ui_terminal_click (0.07s crisp minimalist vintage terminal click)
    dur = 0.07
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    click = (np.sin(2 * np.pi * 1450.0 * t) * np.exp(-t * 95.0) * 0.65
             + highpass(rng.standard_normal(t.size), 3000) * np.exp(-t * 140.0) * 0.35)
    encode_ogg("ui_terminal_click", click, True)

    # 6b. ui_data_confirm (0.24s crisp 2-tone cybernetic Netsphere confirm beep)
    dur = 0.24
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    b1 = np.sin(2 * np.pi * 880.0 * t) * np.exp(-t * 28.0) * (t < 0.11)
    t2 = np.maximum(0.0, t - 0.10)
    b2 = np.sin(2 * np.pi * 1320.0 * t2) * np.exp(-t2 * 22.0) * (t >= 0.10)
    encode_ogg("ui_data_confirm", (b1 + b2) * 0.55, True)

    # 6c. ui_hologram_static (0.45s airy holographic shimmer + light static flutter)
    dur = 0.45
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    env = np.sin(np.pi * t / dur)
    shimmer = (0.35 * np.sin(2 * np.pi * 660.0 * t) + 0.22 * np.sin(2 * np.pi * 992.0 * t)
               + 0.28 * bandpass(rng.standard_normal(t.size), 2200, 6800)) * env
    encode_ogg("ui_hologram_static", np.stack([shimmer, shimmer * 0.92], axis=1), True)

    # 6d. audio_log_transmission (2.4s bandpass magnetic tape hiss + corrupted carrier + SOS pulse)
    dur = 2.4
    t = np.linspace(0, dur, int(SR * dur), endpoint=False)
    env = np.minimum(1.0, t * 8.0) * np.minimum(1.0, (dur - t) * 4.0)
    tape = bandpass(rng.standard_normal(t.size), 450, 2600) * 0.28 * env
    carrier = 0.18 * np.sin(2 * np.pi * 1020.0 * t) * (np.sin(2 * np.pi * 4.5 * t) > 0.65) * env
    sos = 0.26 * np.sin(2 * np.pi * 680.0 * t) * np.exp(-((t - 1.15) ** 2) * 28.0)
    encode_ogg("audio_log_transmission", np.stack([tape + carrier + sos, tape * 0.9 + carrier + sos * 0.85], axis=1), True)

    print("Generated all 25 Vorbis .ogg audio assets cleanly!")

def update_sounds_json():
    data = json.loads(SOUNDS_JSON.read_text(encoding="utf-8"))

    # Upgrade GBE & Railgun spatial attenuation distances so blasts echo across 120+ blocks!
    if "gbe_fire" in data:
        data["gbe_fire"]["sounds"][0]["attenuation_distance"] = 144
    if "railgun_fire" in data:
        data["railgun_fire"]["sounds"][0]["attenuation_distance"] = 128
    if "boss_phase" in data:
        data["boss_phase"]["sounds"][0]["attenuation_distance"] = 112

    new_entries = {
        "soundscape_megastructure_drone": (True, None),
        "soundscape_high_energy":         (True, None),
        "soundscape_urban_ruins":         (True, None),
        "soundscape_silicon":             (True, None),
        "soundscape_safe_zone":           (True, None),
        "threat_pulse_loop":              (True, None),
        "distant_structure_groan":        (False, 96),
        "distant_thunder_metal":          (False, 128),
        "armor_heavy_step":               (False, 18),
        "armor_light_step":               (False, 14),
        "weapon_equip_click":             (False, 16),
        "gbe_charge_loop":                (False, 48),
        "gbe_cooldown_vent":              (False, 48),
        "door_hydraulic_unlock":          (False, 32),
        "door_heavy_slide":               (False, 40),
        "door_impact_seal":               (False, 48),
        "colossus_seismic_step":          (False, 96),
        "colossus_sonar_ping":            (False, 96),
        "safeguard_teleport":             (False, 64),
        "safeguard_scanner":              (False, 48),
        "safeguard_vocal":                (False, 48),
        "ui_terminal_click":              (False, None),
        "ui_data_confirm":                (False, None),
        "ui_hologram_static":             (False, None),
        "audio_log_transmission":         (False, None),
    }

    for k, (stream, atten) in new_entries.items():
        entry = {"name": f"palimpsest:{k}", "stream": stream}
        if atten is not None:
            entry["attenuation_distance"] = atten
        data[k] = {"sounds": [entry]}

    SOUNDS_JSON.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(f"Updated sounds.json -> {len(data)} total sound events configured!")

if __name__ == "__main__":
    build_all_sounds()
    update_sounds_json()
