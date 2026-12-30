#!/usr/bin/env python3
"""
Kurukshetra war-audio synthesizer.

Generates EVERY sound in the game from pure math (numpy oscillators and
noise, no samples) into android/app/src/main/res/raw/. Because every byte
is synthesized by this script, the audio is original work with no copyright,
no license, and no attribution requirement.

Assets
  snd_conch     conch-shell battle call (day start)
  snd_bow       bowstring twang + arrow whoosh          (Category.BOW)
  snd_fire      Agneyastra roar + crackle               (Category.FIRE)
  snd_water     Varunastra flood + bubbles              (Category.WATER)
  snd_wind      Vayavastra gust                         (Category.WIND)
  snd_serpent   Nagastra hiss + rattle                  (Category.SERPENT)
  snd_thunder   Vajra crack + clang + rumble            (Category.THUNDER)
  snd_certain   spear whoosh + impact                   (Category.CERTAIN)
  snd_supreme   divine astra shimmer + boom             (Category.SUPREME)
  snd_correct   victory bell (right weapon)
  snd_wrong     dull thud (wrong weapon)
  snd_death     fall of a commander
  snd_victory   18-day victory fanfare
  snd_horn      day-won / fate horn
  amb_*         seamless day ambience loops (dawn/noon/dusk/twilight/night)
"""
import numpy as np
import wave
import os

SR = 22050
OUT = os.path.join(os.path.dirname(__file__), "..",
                   "android/app/src/main/res/raw")
rng = np.random.default_rng(180)


def t_axis(dur):
    return np.arange(int(SR * dur)) / SR


def save(name, x, gain=0.85):
    peak = np.max(np.abs(x)) or 1.0
    x = x / peak * gain
    pcm = (x * 32767).astype(np.int16)
    path = os.path.join(OUT, name + ".wav")
    with wave.open(path, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(pcm.tobytes())
    print(f"{name}.wav  {len(x)/SR:.2f}s  {os.path.getsize(path)//1024}KB")


def env_asr(n, a, s, r):
    """attack-sustain-release envelope over n samples (a, r in seconds)."""
    e = np.ones(n)
    na, nr = int(a * SR), int(r * SR)
    na, nr = min(na, n), min(nr, n)
    e[:na] = np.linspace(0, 1, na)
    if nr > 0:
        e[-nr:] *= np.linspace(1, 0, nr)
    return e


def lp(x, cutoff):
    """FIR lowpass via exponential kernel (scipy-free)."""
    k = min(int(SR * 0.02), len(x))
    a = 1.0 - np.exp(-2 * np.pi * cutoff / SR)
    kern = a * np.exp(-a * np.arange(k))
    kern /= kern.sum()
    return np.convolve(x, kern, mode="same")


def hp(x, cutoff):
    return x - lp(x, cutoff)


def bp(x, lo, hi):
    return hp(lp(x, hi), lo)


def sine(freq, dur, bend_to=None, vib=0.0, vib_hz=5.0):
    t = t_axis(dur)
    f = np.full_like(t, freq)
    if bend_to is not None:
        f = np.linspace(freq, bend_to, len(t))
    if vib:
        f = f * (1 + vib * np.sin(2 * np.pi * vib_hz * t))
    ph = 2 * np.pi * np.cumsum(f) / SR
    return np.sin(ph)


def harm(f0, dur, n=8, tilt=1.3, bend_to=None, vib=0.0):
    t = t_axis(dur)
    out = np.zeros(len(t))
    for k in range(1, n + 1):
        f = f0 * k
        if bend_to is not None:
            f = np.linspace(f0 * k, bend_to * k, len(t))
        if vib:
            f = f * (1 + vib * np.sin(2 * np.pi * 5.0 * t))
        out += np.sin(2 * np.pi * np.cumsum(f) / SR) / k ** tilt
    return out


def periodic_noise(dur, lo, hi, tilt=1.0):
    """Band-limited noise that loops perfectly (FFT bins on sr/dur grid)."""
    N = int(SR * dur)
    freqs = np.fft.rfftfreq(N, 1 / SR)
    mag = np.where((freqs >= lo) & (freqs <= hi), 1 / (freqs / 100 + 1) ** tilt, 0)
    ph = np.exp(2j * np.pi * rng.random(len(freqs)))
    x = np.fft.irfft(mag * ph, N)
    return x / (np.max(np.abs(x)) or 1)


def place(base, snd, at):
    """Mix `snd` into `base` starting at `at` seconds (clipped)."""
    i = int(at * SR)
    j = min(i + len(snd), len(base))
    if i < len(base):
        base[i:j] += snd[: j - i]


# ------------------------------------------------------------------ conch
def gen_conch():
    dur = 3.2
    t = t_axis(dur)
    n = len(t)
    n1, n2 = n * 3 // 16, n * 13 // 16                   # 0.6s / 2.6s / rest
    f0 = np.concatenate([
        np.linspace(175, 205, n1),                       # wind-up
        np.full(n2 - n1, 205),                           # full call
        np.linspace(205, 170, n - n2),                   # dying fall
    ])
    vib = 1 + 0.007 * np.sin(2 * np.pi * 5.5 * t + 1.3)
    ph = 2 * np.pi * np.cumsum(f0 * vib) / SR
    x = np.zeros(len(t))
    for k, amp in [(1, 1.0), (2, 0.55), (3, 0.34), (4, 0.22), (5, 0.13), (6, 0.08)]:
        x += amp * np.sin(ph * k * (1 + 0.001 * k * k))
    x *= env_asr(len(t), 0.30, 0, 0.55)
    breath = bp(rng.standard_normal(len(t)), 500, 2500) * env_asr(len(t), 0.02, 0, 0.4) * 0.35
    save("snd_conch", x + breath, 0.9)


# ---------------------------------------------------------------- strikes
def gen_bow():
    dur = 2.0
    t = t_axis(dur)
    twang = np.zeros(len(t))
    for f, a in [(175, 1.0), (278, 0.6), (392, 0.45), (540, 0.3)]:
        twang += a * np.sin(2 * np.pi * f * t) * np.exp(-t * 9)
    twang *= env_asr(len(t), 0.004, 0, 1.6)
    whoosh = bp(rng.standard_normal(len(t)), 900, 3600)
    wenv = np.exp(-((t - 0.22) ** 2) / (2 * 0.07 ** 2))          # arrow flies at 0.22s
    impact = bp(rng.standard_normal(len(t)), 150, 700) * np.exp(-((t - 0.55) ** 2) / (2 * 0.03 ** 2)) * 2.2
    save("snd_bow", twang * 0.9 + whoosh * wenv * 1.1 + impact)


def gen_fire():
    dur = 2.4
    t = t_axis(dur)
    roar = lp(rng.standard_normal(len(t)), 900) * env_asr(len(t), 0.15, 0, 1.1)
    roar *= 1 + 0.4 * np.sin(2 * np.pi * 7 * t)
    x = roar.copy()
    for _ in range(90):                                            # crackles
        at = rng.uniform(0.1, dur - 0.15)
        n = int(rng.uniform(0.004, 0.02) * SR)
        f = rng.uniform(1200, 4200)
        pop = rng.standard_normal(n) * np.exp(-np.arange(n) / (n / 4))
        place(x, hp(pop, f), at)
    save("snd_fire", x)


def gen_water():
    dur = 2.4
    t = t_axis(dur)
    flood = bp(rng.standard_normal(len(t)), 300, 1400)
    flood *= env_asr(len(t), 0.12, 0, 1.2) * (1 + 0.35 * np.sin(2 * np.pi * 4.3 * t))
    x = flood.copy()
    for _ in range(30):                                            # bubbles
        at = rng.uniform(0.15, dur - 0.2)
        d = rng.uniform(0.04, 0.1)
        f0, f1 = rng.uniform(250, 500), rng.uniform(700, 1400)
        b = sine(f0, d, bend_to=f1) * np.exp(-np.arange(int(d * SR)) / (d * SR / 3))
        place(x, b, at)
    save("snd_water", x)


def gen_wind():
    dur = 2.6
    t = t_axis(dur)
    gust = bp(rng.standard_normal(len(t)), 180, 1000)
    gust *= 1 + 0.6 * np.sin(2 * np.pi * 1.4 * t + 1) + 0.3 * np.sin(2 * np.pi * 0.4 * t)
    save("snd_wind", gust * env_asr(len(t), 0.3, 0, 0.5))


def gen_serpent():
    dur = 2.2
    t = t_axis(dur)
    hiss = hp(rng.standard_normal(len(t)), 3200)
    hiss *= env_asr(len(t), 0.1, 0, 0.9)
    rattle = np.zeros(len(t))
    seg = hp(rng.standard_normal(int(0.5 * SR)), 2500)
    pulse = (np.sin(2 * np.pi * 27 * t_axis(0.5)) > 0).astype(float)
    rattle[: len(seg)] = seg * pulse[: len(seg)] * 0.9
    save("snd_serpent", hiss + rattle)


def gen_thunder():
    dur = 2.6
    t = t_axis(dur)
    crack = bp(rng.standard_normal(len(t)), 1000, 6000) * np.exp(-t * 22)
    rumble = lp(np.cumsum(rng.standard_normal(len(t))), 160)
    rumble = rumble / (np.max(np.abs(rumble)) or 1) * np.exp(-t * 1.6)
    clang = np.zeros(len(t))
    for f, a in [(520, 1.0), (1230, 0.6), (1970, 0.4), (2870, 0.25)]:
        clang += a * np.sin(2 * np.pi * f * t) * np.exp(-t * 5)
    save("snd_thunder", crack * 1.3 + clang * 0.8 + rumble * 1.4)


def gen_certain():
    dur = 2.2
    t = t_axis(dur)
    whoosh = bp(rng.standard_normal(len(t)), 500, 2800)
    whoosh *= np.exp(-((t - 0.18) ** 2) / (2 * 0.09 ** 2)) * 1.2
    hit = sine(95, 0.5, bend_to=42) * np.exp(-t_axis(0.5) * 7)
    thud = lp(rng.standard_normal(int(0.5 * SR)), 300) * np.exp(-t_axis(0.5) * 10) * 1.6
    x = whoosh.copy()
    place(x, hit, 0.45)
    place(x, thud, 0.45)
    save("snd_certain", x)


def gen_supreme():
    dur = 3.6
    t = t_axis(dur)
    shimmer = np.zeros(len(t))
    for det in (1.0, 1.5, 2.02, 2.99, 4.01):
        f = np.linspace(240 * det, 950 * det, len(t))
        shimmer += np.sin(2 * np.pi * np.cumsum(f) / SR) / det ** 0.7
    shimmer *= env_asr(len(t), 1.1, 0, 2.2)
    boom_t = t_axis(dur)
    boom = lp(np.cumsum(rng.standard_normal(len(boom_t))), 140)
    boom = boom / (np.max(np.abs(boom)) or 1)
    benv = np.exp(-np.clip(boom_t - 1.35, 0, None) * 2.2) * (boom_t > 1.35)
    x = shimmer + boom * benv * 1.5
    save("snd_supreme", x)


# -------------------------------------------------------------- feedback
def gen_correct():
    dur = 1.4
    t = t_axis(dur)
    x = np.zeros(len(t))
    for mult, a, dec in [(1, 1.0, 6), (2.76, 0.55, 8), (5.4, 0.3, 11), (8.9, 0.15, 14)]:
        x += a * np.sin(2 * np.pi * 880 * mult * t) * np.exp(-t * dec)
    save("snd_correct", x * env_asr(len(t), 0.003, 0, 0.3), 0.7)


def gen_wrong():
    dur = 1.2
    t = t_axis(dur)
    thud = sine(110, dur, bend_to=48) * np.exp(-t * 5)
    wobble = (np.sin(2 * np.pi * 138 * t) + np.sin(2 * np.pi * 146 * t)) * np.exp(-t * 3) * 0.5
    save("snd_wrong", thud + wobble, 0.75)


def gen_death():
    dur = 2.8
    t = t_axis(dur)
    drone = harm(220, dur, n=6, bend_to=70, vib=0.01) * env_asr(len(t), 0.05, 0, 1.0)
    boom = lp(rng.standard_normal(len(t)), 200) * np.exp(-t * 4)
    save("snd_death", drone * 0.9 + boom, 0.8)


def gen_victory():
    dur = 3.4
    notes = [(293.66, 0.0), (440.0, 0.35), (587.33, 0.7), (739.99, 1.05), (880.0, 1.55)]
    x = np.zeros(int(SR * dur))
    for f, at in notes:
        d = 1.6 if f > 600 else 1.0
        seg_t = t_axis(d)
        seg = np.zeros(len(seg_t))
        for k in range(1, 10, 2):                       # brassy odd harmonics
            seg += np.sin(2 * np.pi * f * k * seg_t) / k
        place(x, seg * env_asr(len(seg_t), 0.04, 0, 0.8), at)
    save("snd_victory", x, 0.8)


def gen_horn():
    dur = 2.4
    x = harm(233, dur, n=10, tilt=1.1, vib=0.004) * env_asr(len(t_axis(dur)), 0.25, 0, 0.8)
    save("snd_horn", x, 0.75)


# -------------------------------------------------------------- ambience
def bird(f0=2800.0):
    d = rng.uniform(0.10, 0.20)
    seg = sine(f0, d, bend_to=f0 * rng.uniform(1.2, 1.7))
    return seg * np.exp(-np.arange(len(seg)) / (len(seg) / 3)) * rng.uniform(0.3, 0.7)


def drum(f0=68.0, d=0.7):
    seg = sine(f0, d, bend_to=f0 * 0.6) * np.exp(-t_axis(d) * 6)
    return seg


def muffled_clash():
    d = 0.5
    seg = lp(rng.standard_normal(int(d * SR)), 500) * np.exp(-t_axis(d) * 9)
    return seg


def loopify_events(base, events):
    """Place short events away from the loop seam."""
    dur = len(base) / SR
    for snd in events:
        at = rng.uniform(0.4, max(0.5, dur - len(snd) / SR - 0.3))
        place(base, snd, at)
    return base


def gen_ambiences():
    dur = 6.0
    # dawn — light breeze, birdsong
    x = periodic_noise(dur, 150, 900, tilt=0.5) * 0.4
    x += periodic_noise(dur, 900, 2500, tilt=1.2) * 0.06
    loopify_events(x, [bird() for _ in range(7)])
    save("amb_dawn", x, 0.5)
    # noon — battle din, distant clashes
    x = periodic_noise(dur, 60, 350, tilt=0.6) * 0.5
    x += periodic_noise(dur, 400, 1200, tilt=1.0) * 0.12
    loopify_events(x, [muffled_clash() * rng.uniform(0.4, 0.9) for _ in range(5)])
    save("amb_noon", x, 0.5)
    # dusk — deeper wind, far war drums
    x = periodic_noise(dur, 80, 500, tilt=0.7) * 0.55
    loopify_events(x, [drum() * rng.uniform(0.35, 0.6) for _ in range(4)])
    save("amb_dusk", x, 0.5)
    # twilight — low drone, sparse drums
    x = periodic_noise(dur, 40, 260, tilt=0.8) * 0.6
    x += sine(55, dur) * 0.12 + sine(82.5, dur) * 0.07
    loopify_events(x, [drum(58) * rng.uniform(0.3, 0.55) for _ in range(3)])
    save("amb_twilight", x, 0.5)
    # night — campfire crackle, night wind
    x = periodic_noise(dur, 100, 600, tilt=0.7) * 0.45
    x += periodic_noise(dur, 1200, 3000, tilt=1.1) * 0.04
    for _ in range(40):
        n = int(rng.uniform(0.003, 0.012) * SR)
        place(x, rng.standard_normal(n) * np.exp(-np.arange(n) / (n / 3)) * rng.uniform(0.2, 0.6),
              rng.uniform(0.3, dur - 0.3))
    save("amb_night", x, 0.5)


if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    gen_conch()
    gen_bow(); gen_fire(); gen_water(); gen_wind()
    gen_serpent(); gen_thunder(); gen_certain(); gen_supreme()
    gen_correct(); gen_wrong(); gen_death(); gen_victory(); gen_horn()
    gen_ambiences()
    print("done ->", os.path.abspath(OUT))
