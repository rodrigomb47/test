# The magic circle's gathering sound for big_moves.md 7.4: one continuous sound per hero, drawn in from the cast's
# start to the first hit, growing all the time, with a final surge; an interrupt collapses it. Renders the four
# example heroes' previews and two fire heroes side by side, measures every target of 7.4, the distance between
# signatures with its calibration, the lint and a crowded element, the Ogg cost of baking the sound per hero, and with
# --video the circle video with each example's sound.
# Run: python3 -I gather_sound.py OUT_DIR WORK_DIR [--old OLD_WAV] [--video]
#   OLD_WAV: the earlier pulse sketch (warning_full.wav from git history), measured beside the new sound.
#
# Original synthesis only (shaped noise, gliding partials, grains; no samples, nothing copied). numpy only for the
# sound; Pillow for the spectrogram and the video frames. 22050 Hz mono, as the mod's generated sounds (SOUND.md 4).
# Deterministic: every random number comes from SplitMix64 (counter-based, simple to port to Java) seeded by SHA-256
# of the hero id, so a render is the same on every machine. Every layer is counted from the cast's start and its level
# is a constant of the signature (constants(): from the reference countdown, T = 8 s), so a stream may start at any
# time of the countdown; only the slow leveller looks 1 s ahead, and the brightness split is zero-phase here (a port
# uses a short linear-phase filter). The interrupt check in gather_measure.txt compares the two renders.
import hashlib
import math
import os
import subprocess
import sys
import wave

# numbers.py beside this script would shadow the standard library's numbers module, which numpy imports
sys.path[:] = [p for p in sys.path if os.path.abspath(p or ".") != os.path.dirname(os.path.abspath(__file__))]

import numpy as np  # noqa: E402

SR = 22050
N, HOP = 1024, 256            # synthesis frames of the shaped-noise layers (46 ms, hop 11.6 ms)
CUT = 0.040                   # the gathering ends this long before the first hit (the hit's own sound lands clean)
FADE_IN = 0.30                # the gathering appears over this long at the cast's start
BREAK_GAP = 0.05              # one tick between the gathering's stop and the break's start (7.4)
TARGET_LM = -14.0             # loudest 400 ms window (K-weighted), sfxgen's ultimate telegraph target (SOUND.md 8)
LEVEL_SHORT, LEVEL_LONG, LEVEL_AMOUNT = 0.15, 2.0, 0.85   # the slow leveller (PROPOSED; see level_gain)
GRAIN_FALL = 0.0              # a grain's level goes as rate ** -GRAIN_FALL: at 0 it keeps its level as the rate rises
FFMPEG = "/usr/bin/ffmpeg"
FREQ = np.fft.rfftfreq(N, 1 / SR)
FREQ[0] = 1.0
WIN = np.hanning(N + 1)[:N]

# The eight elements of the hero format (HERO_FORMAT.md 6.1; HEROES_V2.md 12.3). Per family: the range of the
# resonance the gathering starts from (Hz), the band its grains start in (Hz), its grain kind and the level rise of
# the envelope (dB; the high band's own rise adds 0-3 dB of K-weighted loudness by family, so darker families get
# more, and the heard rise lands near 12 dB). PROPOSED.
FAMILIES = {
    "physical": dict(base=(85, 190), grain=(300, 800), kind="knock", rise=12.0),     # grinding rumble, scrape, pebbles
    "fire": dict(base=(130, 300), grain=(1800, 4200), kind="crackle", rise=11.0),    # roar and crackling
    "frost": dict(base=(320, 700), grain=(2600, 6000), kind="ping", rise=9.2),      # icy wind, glassy shimmer
    "shock": dict(base=(220, 480), grain=(1300, 3200), kind="arc", rise=8.7),       # sizzle, buzzing arcs, snaps
    "venom": dict(base=(150, 340), grain=(260, 650), kind="bubble", rise=12.0),      # gurgle, bubbles
    "blight": dict(base=(100, 230), grain=(500, 1500), kind="rustle", rise=11.0),    # dark whisper, dry rustle
    "arcane": dict(base=(200, 460), grain=(1600, 4400), kind="fm", rise=10.2),       # phasing swirl, sparkles
    "radiant": dict(base=(280, 620), grain=(1500, 3800), kind="chime", rise=8.2),   # airy shine, soft chimes
}
ELEMENTS = list(FAMILIES)


# ---------------------------------------------------------------- deterministic randomness
def splitmix(seed, idx):
    with np.errstate(over="ignore"):
        z = np.uint64(seed) + (np.asarray(idx, np.uint64) + np.uint64(1)) * np.uint64(0x9E3779B97F4A7C15)
        z = (z ^ (z >> np.uint64(30))) * np.uint64(0xBF58476D1CE4E5B9)
        z = (z ^ (z >> np.uint64(27))) * np.uint64(0x94D049BB133111EB)
        return z ^ (z >> np.uint64(31))


def uniform_at(seed, idx):
    """Uniform numbers in [0, 1) at counter positions idx (any shape)."""
    return (splitmix(seed, idx) >> np.uint64(11)).astype(np.float64) * 2.0 ** -53


def uniform(seed, n, off=0):
    return uniform_at(seed, np.arange(off, off + n, dtype=np.uint64))


def gauss_at(seed, idx):
    idx = np.asarray(idx, np.uint64)
    u1 = uniform_at(seed, idx * np.uint64(2))
    u2 = uniform_at(seed, idx * np.uint64(2) + np.uint64(1))
    return np.sqrt(-2 * np.log(1 - u1)) * np.cos(2 * math.pi * u2)


def sub(seed, name):
    """A layer's own seed."""
    return int.from_bytes(hashlib.sha256(f"{seed}/{name}".encode()).digest()[:8], "little")


def smooth_noise(seed, t, rate):
    """A smooth random signal in about [-1, 1] at absolute times t, with features at about `rate` per second."""
    x = t * rate + 8.0
    k = np.floor(x).astype(np.int64)
    fr = x - k
    a = uniform_at(seed, k.astype(np.uint64)) * 2 - 1
    b = uniform_at(seed, (k + 1).astype(np.uint64)) * 2 - 1
    s = fr * fr * (3 - 2 * fr)
    return a + (b - a) * s


# ---------------------------------------------------------------- the signature
def signature(hero_id, element, salt=0, override=None):
    """A hero's gathering signature: its family and numbers drawn from SHA-256 of its id (PROPOSED ranges), with an
    optional authored override (a dict of the same keys)."""
    seed = int.from_bytes(hashlib.sha256(f"gather/v1/{hero_id}/{salt}".encode()).digest()[:8], "little")
    u = uniform(seed, 64)
    fam = FAMILIES[element]

    def logr(lo, hi, v):
        return lo * (hi / lo) ** v

    def inharm(r):  # keep a resonance ratio away from the simple ones a listener hears as a chord
        for s in (1.5, 2.0, 2.5, 3.0, 4.0 / 3.0, 5.0 / 3.0):
            if abs(r - s) < 0.05:
                r = s + (0.05 if r >= s else -0.05)
        return r
    sig = dict(
        id=hero_id, element=element, salt=salt, seed=seed,
        base=logr(*fam["base"], u[0]),
        ratios=[1.0, inharm(1.22 + 0.55 * u[1]), inharm(1.95 + 1.0 * u[2])],
        n_res=2 + int(u[3] > 0.4),
        glide=1.0 + 1.2 * u[4],                      # octaves the resonances rise through the countdown
        lin=0.40 + 0.25 * u[5], accel=1.6 + 1.0 * u[6],
        q0=2.5 + 2.0 * u[7], q1=7.0 + 7.0 * u[8],    # the resonances narrow as the energy focuses
        swirl0=0.35 + 0.55 * u[9], swirl1=4.0 + 3.0 * u[10], swirl_curve=0.8 + 0.5 * u[11],
        swirl_depth=250 + 250 * u[12], swirl_ratio=1.31 + 0.48 * u[13],
        body_n=3 + int(2.99 * u[14]), body_oct=0.6 + 1.0 * u[15],
        body_ratios=sorted(1.0 + 2.6 * u[16:21]), body_gain=0.10 + 0.14 * u[21],
        grain0=5.0 + 7.0 * u[22], grain1=0.0, grain_curve=1.1 + 0.6 * u[24],
        grain_lo=logr(*fam["grain"], u[25]), grain_gain=0.55 + 0.30 * u[26],
        texture=0.40 + 0.35 * u[27], tilt=-1.5 + 3.0 * u[28], low=0.25 + 0.30 * u[29], lowf=70 + 80 * u[30],
        am=0.14 + 0.10 * u[31], swirl_tilt=0.30 + 0.20 * u[37], rise_curve=0.9 + 0.25 * u[32],
        surge_len=0.6 + 0.5 * u[33], surge_shape=1.5 + 1.5 * u[34], inhale=float(u[35]), surge_db=3.0 + 2.0 * u[36],
        tex_shift=float(2 ** (0.8 * u[40] - 0.4)), tex_rate=float(0.7 + 0.7 * u[41]),
        tex_q=float(0.8 + 0.5 * u[42]), drop=1.5 + 0.7 * u[43], bright_db=8.0 + 4.0 * u[44],
    )
    sig["grain1"] = sig["grain0"] * (16.0 + 8.0 * u[23])
    if override:
        sig.update(override)
    return sig


# ---------------------------------------------------------------- time functions of a signature
def glide_shape(sig, p):
    return sig["lin"] * p + (1 - sig["lin"]) * p ** sig["accel"]


def swirl_rate(sig, p, q):
    return sig["swirl0"] * (sig["swirl1"] / sig["swirl0"]) ** (p ** sig["swirl_curve"]) * (1 + 2.0 * q * q)


def swirl_grow(p):
    """The swirl's depth (its swing and its level motion) as a share of the signature's, growing with the progress."""
    return 0.3 + 0.7 * np.clip(p, 0, 1)


def swirl_tilt(sig, p, ph, f, off):
    """The swirl turns the spectral balance: the highs swell while the lows ebb, then back, once a turn (about 1.8-3 dB
    an octave either way at the hit, growing from nothing at the cast), so the turning is heard in the mix, not only
    in the bed."""
    k = sig["swirl_tilt"] * np.clip(p, 0, 1) ** 1.5 * np.sin(ph + off)
    return 2.0 ** (k[:, None] * np.log2(f / 1000.0))


def grain_rate(sig, p):
    return sig["grain0"] * (sig["grain1"] / sig["grain0"]) ** (p ** sig["grain_curve"])


class Timeline:
    """Progress p (0 at the cast, 1 at the first hit), surge progress q, swirl phase and level, on a fine grid of
    absolute time from the cast's start; an interrupt at t_int turns it into the collapse."""

    def __init__(self, sig, T, t_int=None, tail=1.6):
        self.sig, self.T, self.t_int = sig, T, t_int
        end = (T if t_int is None else t_int + tail) + 0.2
        self.dt = 1 / 2000
        g = np.arange(-0.1, end + 0.1, self.dt)
        p = np.clip(g / T, 0, 1)
        S = sig["surge_len"]
        q = np.clip((g - (T - S)) / S, 0, 1)
        spread = np.ones_like(g)
        level = np.ones_like(g)
        if t_int is not None:
            tau = np.clip(g - t_int, 0, None)
            after = g > t_int
            pi = min(1.0, t_int / T)
            qi = float(np.clip((t_int - (T - S)) / S, 0, 1))
            # the collapse: progress runs back down, the resonances spread and fall, the level dies away
            p = np.where(after, pi * np.exp(-tau / 0.22), p)
            q = np.where(after, qi * np.exp(-tau / 0.15), q)
            spread = np.where(after, 0.35 + 0.65 * np.exp(-tau / 0.25), 1.0)
            level = np.where(after, np.exp(-np.clip(tau - 0.02, 0, None) / 0.26), 1.0)
        rate = swirl_rate(sig, p, q)
        if t_int is not None:
            rate = np.where(g > t_int, rate * np.exp(-np.clip(g - t_int, 0, None) / 0.4), rate)
        self.g, self.p, self.q, self.spread, self.level = g, p, q, spread, level
        self.phase = 2 * math.pi * np.cumsum(rate) * self.dt
        self.drop = np.where(g > (t_int if t_int is not None else 1e9),
                             sig["drop"] * (1 - np.exp(-np.clip(g - (t_int or 0), 0, None) / 0.30)), 0.0)

    def at(self, t, name):
        return np.interp(t, self.g, getattr(self, name))


# ---------------------------------------------------------------- shaped-noise layers (frames of random spectra)
def stft_layer(seed, n, mag_fn, t0=0.0):
    """Noise shaped frame by frame: frame m is centred on absolute sample m * HOP, its spectrum mag_fn(frame times)
    (frames x bins) with random phases (counter-based, so any part of the countdown renders the same), overlap-added.
    Random phases with an exact magnitude keep the level steady from window to window."""
    s0 = int(round(t0 * SR))
    s1 = s0 + n
    m0 = (s0 - N // 2) // HOP
    m1 = (s1 + N // 2) // HOP + 1
    m1 += (4 - (m1 - m0) % 4) % 4
    ms = np.arange(m0, m1)
    tf = ms * HOP / SR
    mag = mag_fn(tf)
    B = mag.shape[1]
    idx = ((ms[:, None] + (1 << 22)) * B + np.arange(B)[None, :]).astype(np.uint64)
    z = np.exp(2j * math.pi * uniform_at(seed, idx))      # random phase, the shaped magnitude exactly
    fr = np.fft.irfft(z * mag, n=N, axis=1) * WIN
    out = np.zeros((len(ms) - 1) * HOP + N)
    for k in range(N // HOP):
        flat = fr[k::N // HOP].reshape(-1)
        out[k * HOP:k * HOP + flat.size] += flat
    off = s0 - (m0 * HOP - N // 2)
    return out[off:off + n]


def bandpass(f, fc, q):
    """A resonance's magnitude at frequencies f (1 x bins) for centres fc (frames x 1)."""
    return 1 / np.sqrt(1 + (q * (f / fc - fc / f)) ** 2)


def bed_mag(sig, tl):
    """The swirling bed: 2-3 inharmonic resonances that glide up and orbit at the swirl rate, narrowing as the energy
    focuses; an airy floor with the hero's tilt; a low swell of power that grows under it."""
    def fn(tf):
        p, ph, sp, dr = tl.at(tf, "p"), tl.at(tf, "phase"), tl.at(tf, "spread"), tl.at(tf, "drop")
        f = FREQ[None, :]
        fc0 = sig["base"] * 2 ** (sig["glide"] * glide_shape(sig, p) - dr)
        Q = (sig["q0"] + (sig["q1"] - sig["q0"]) * p) * sp
        M = np.zeros((len(tf), len(FREQ)))
        dep = sig["swirl_depth"] / 1200 * swirl_grow(p)
        for i in range(sig["n_res"]):
            dev = dep * np.sin(ph + 2 * math.pi * i / sig["n_res"]) + 0.4 * dep * np.sin(ph * sig["swirl_ratio"] + i)
            fc = (fc0 * sig["ratios"][i] * 2 ** dev)[:, None]
            M += (1.0, 0.7, 0.5)[i] * bandpass(f, fc, Q[:, None])
        M += 0.07 * (f / 1000.0) ** (sig["tilt"] / 6.02) * (f > 60)
        M += (sig["low"] * (0.2 + p ** 1.5))[:, None] / (1 + (f / sig["lowf"]) ** 4)
        M *= swirl_tilt(sig, p, ph, f, 0.0)
        M[:, 0] = 0
        return M / np.sqrt((M ** 2).sum(1, keepdims=True))
    return fn


def texture_mag(sig, tl, seed):
    """The element's continuous texture (its colour), as a magnitude per frame, and its fast amplitude motion."""
    el, sh, tq = sig["element"], sig["tex_shift"], sig["tex_q"]

    def fn(tf):
        p, ph, dr = tl.at(tf, "p"), tl.at(tf, "phase"), tl.at(tf, "drop")
        G = glide_shape(sig, p)[:, None]
        f = FREQ[None, :]
        phc = ph[:, None]
        drc = dr[:, None]
        if el == "physical":    # grinding low band and a wobbling scrape
            M = bandpass(f, 140 * sh * 2 ** (0.8 * G - drc), 0.7) + 0.5 * bandpass(
                f, 900 * sh * 2 ** (0.9 * G + 0.25 * np.sin(1.7 * phc) - drc), 3 * tq)
        elif el == "fire":      # a roar that rises, with a little hiss
            M = (bandpass(f, 380 * sh * 2 ** (0.9 * G + 0.5 * np.sin(phc + 1.3) - drc), 1.1)
                 + 0.25 * bandpass(f, 5000, 1.0))
        elif el == "frost":     # icy wind: two whistling resonances that wander, and a cold hiss
            w1 = 2000 * sh * 2 ** (0.7 * G + 0.30 * np.sin(0.73 * phc + 1) - drc)
            w2 = 3300 * sh * 2 ** (0.6 * G + 0.25 * np.sin(1.21 * phc + 2) - drc)
            M = bandpass(f, w1, 14 * tq) + 0.8 * bandpass(f, w2, 12 * tq) + 0.3 * bandpass(f, 6500, 1.2)
        elif el == "shock":     # a sizzling high band over a rising resonance
            M = (bandpass(f, 3600 * sh, 1.1)
                 + 0.6 * bandpass(f, 1200 * sh * 2 ** (G + 0.3 * np.sin(phc + 1.3) - drc), 2 * tq))
        elif el == "venom":     # a gurgling band
            M = (bandpass(f, 450 * sh * 2 ** (0.7 * G + 0.3 * np.sin(phc + 1.3) - drc), 1.8 * tq)
                 + 0.15 * bandpass(f, 3000, 1.0))
        elif el == "blight":    # a dark whisper: two formants that drift, and breath
            w1 = smooth_noise(sub(seed, "w1"), tf, 1.3 * sig["tex_rate"])[:, None]
            w2 = smooth_noise(sub(seed, "w2"), tf, 1.1 * sig["tex_rate"])[:, None]
            M = (bandpass(f, 420 * sh * 2 ** (0.5 * G + 0.25 * w1 + 0.25 * np.sin(phc + 1.3) - drc), 7 * tq)
                 + 0.8 * bandpass(f, 1300 * sh * 2 ** (0.5 * G + 0.3 * w2 + 0.25 * np.sin(phc + 2.9) - drc), 7 * tq)
                 + 0.4 * bandpass(f, 3200, 1.3))
        elif el == "arcane":    # a phasing swirl: comb teeth that move with the swirl
            tau = 1 / (300 * sh * 2 ** (1.2 * G + 0.35 * np.sin(phc) - drc))
            M = bandpass(f, 1800, 0.5) * (0.25 + 0.75 * np.cos(math.pi * f * tau) ** 2)
        else:                   # radiant: airy shine and two soft formants that rise
            M = (0.6 * bandpass(f, 6500, 1.3) + bandpass(f, 750 * sh * 2 ** (0.8 * G + 0.1 * np.sin(phc) - drc), 9 * tq)
                 + 0.8 * bandpass(f, 1900 * sh * 2 ** (0.8 * G + 0.1 * np.sin(1.3 * phc) - drc), 9 * tq))
        M *= swirl_tilt(sig, p, ph, f, 2.0)
        M[:, 0] = 0
        return M / np.sqrt((M ** 2).sum(1, keepdims=True))
    am = {"physical": (30, 0.55), "fire": (11, 0.35), "frost": (2, 0.12), "shock": (45, 0.6), "venom": (19, 0.55),
          "blight": (3.5, 0.12), "arcane": (5, 0.10), "radiant": (4, 0.08)}[el]
    return fn, (am[0] * sig["tex_rate"], am[1])


# ---------------------------------------------------------------- grains
def band_noise(seed, n, lo, hi):
    z = gauss_at(seed, np.arange(n, dtype=np.uint64))
    Z = np.fft.rfft(z)
    f = np.fft.rfftfreq(n, 1 / SR)
    Z[(f < lo) | (f > hi)] = 0
    x = np.fft.irfft(Z, n)
    return x / (np.sqrt(np.mean(x * x)) + 1e-12)


def grain(kind, f, u, seed):
    """One grain of the element's kind at band frequency f; u are its own uniforms (8)."""
    if kind == "ping":       # glassy: two inharmonic partials, a quick decay and a small fall
        d = 0.015 + 0.045 * u[0]
        t = np.arange(int((d * 4) * SR)) / SR
        fr = f * 2 ** (-0.15 * t / d)
        ph = 2 * math.pi * np.cumsum(fr) / SR
        return (np.sin(ph + 6.3 * u[1]) + 0.5 * np.sin(2.76 * ph + 6.3 * u[2])) \
            * (1 - np.exp(-t / 0.0015)) * np.exp(-t / d)
    if kind == "chime":      # soft: three inharmonic partials, a slower attack, a small rise
        d = 0.02 + 0.035 * u[0]
        t = np.arange(int((d * 4) * SR)) / SR
        ph = 2 * math.pi * np.cumsum(f * 2 ** (0.1 * t / d)) / SR
        x = np.sin(ph + 6.3 * u[1]) + 0.45 * np.sin(2.32 * ph + 6.3 * u[2]) + 0.25 * np.sin(4.07 * ph)
        return x * (1 - np.exp(-t / 0.004)) * np.exp(-t / d)
    if kind == "fm":         # a sparkle: FM with a falling index
        d = 0.02 + 0.04 * u[0]
        t = np.arange(int((d * 4) * SR)) / SR
        idx = (1.5 + 3 * u[2]) * np.exp(-t / 0.015)
        return np.sin(2 * math.pi * f * t + idx * np.sin(2 * math.pi * f * (1.4 + 2.3 * u[1]) * t)) \
            * (1 - np.exp(-t / 0.002)) * np.exp(-t / d)
    if kind == "bubble":     # a rising chirp
        d = 0.012 + 0.03 * u[0]
        t = np.arange(int(d * 3 * SR)) / SR
        fr = f * 2 ** ((0.6 + 0.6 * u[1]) * np.clip(t / d, 0, 1.5))
        return np.sin(2 * math.pi * np.cumsum(fr) / SR) * (1 - np.exp(-t / 0.002)) * np.exp(-t / (d * 0.6))
    if kind == "arc":        # a buzzing arc: band noise gated by a fast irregular buzz, or a dry snap
        if u[3] < 0.35:
            n = int((0.001 + 0.002 * u[0]) * SR) + 8
            return band_noise(seed, n, 2500, 9000) * np.exp(-np.arange(n) / (0.0008 * SR))
        d = 0.03 + 0.12 * u[0]
        n = int(d * SR)
        t = np.arange(n) / SR
        fb = 55 + 80 * u[1]
        buzz = np.abs(np.sin(math.pi * fb * t * (1 + 0.15 * np.sin(2 * math.pi * 7 * t + 6.3 * u[2])))) ** 6
        env = np.clip(t / 0.005, 0, 1) * np.clip((d - t) / 0.02, 0, 1)
        return band_noise(seed, n, f * 0.6, f * 2.2) * buzz * env
    if kind == "crackle":    # a sharp click and a small low pop
        n = int((0.004 + 0.008 * u[0]) * SR) + 8
        x = band_noise(seed, n, 1200, 9000) * np.exp(-np.arange(n) / ((0.0006 + 0.001 * u[1]) * SR))
        m = int(0.03 * SR)
        pop = band_noise(seed + 1, m, 150, 450 + 300 * u[2]) * np.exp(-np.arange(m) / (0.006 * SR)) * 0.5
        out = np.zeros(max(n, m))
        out[:n] += x
        out[:m] += pop
        return out
    if kind == "rustle":     # a dry, dark grain
        n = int((0.003 + 0.009 * u[0]) * SR) + 8
        return band_noise(seed, n, f * 0.5, f * 1.8) * np.bartlett(n)
    # knock: a pebble on stone
    n = int((0.006 + 0.012 * u[0]) * SR) + 8
    return band_noise(seed, n, f * 0.5, f * 1.6) * np.exp(-np.arange(n) / ((0.002 + 0.003 * u[1]) * SR))


def grains(sig, tl, n, seed):
    """Grains whose density grows through the countdown (thinning of a Poisson stream, counter-based), their band
    rising with the progress; scattered and falling after an interrupt."""
    kind = FAMILIES[sig["element"]]["kind"]
    end = n / SR
    rmax = sig["grain1"] * 1.05
    m = int(rmax * end * 1.3) + 32
    times = np.cumsum(-np.log(1 - uniform(sub(seed, "times"), m)) / rmax)   # grain j's time never depends on m
    times = times[times < end]
    p = tl.at(times, "p")
    ph = tl.at(times, "phase")
    grow = swirl_grow(p)
    rate = grain_rate(sig, p) * tl.at(times, "level")
    ok = uniform(sub(seed, "keep"), len(times)) < rate / rmax
    out = np.zeros(n + int(0.3 * SR))
    for j in np.nonzero(ok)[0]:
        t = times[j]
        gu = uniform(sub(seed, "g"), 8, off=8 * int(j))
        dr = tl.at(t, "drop")
        # the swirl carries the grains too: their band swings up and down with each turn
        f = sig["grain_lo"] * 2 ** (1.1 * glide_shape(sig, p[j]) + 1.1 * (gu[4] - 0.5)
                                    + 0.35 * grow[j] * np.sin(ph[j] + 0.8) - dr)
        x = grain(kind, f, gu, sub(seed, f"n{j}"))
        amp = (0.7 + 0.3 * gu[5]) / (max(rate[j], 1.0) / 10.0) ** GRAIN_FALL
        i0 = int(t * SR)
        out[i0:i0 + len(x)] += amp * x[:len(out) - i0]
    return out[:n]


# ---------------------------------------------------------------- the body: faint gliding partials with a shimmer
def body(sig, tl, n, seed):
    t = np.arange(n) / SR
    p, ph, lev = tl.at(t, "p"), tl.at(t, "phase"), tl.at(t, "level")
    out = np.zeros(n)
    fb = sig["base"] * 2 ** sig["body_oct"]
    gl = glide_shape(sig, p) * sig["glide"] * 0.9
    for k, r in enumerate(sig["body_ratios"][:sig["body_n"]]):
        jit = smooth_noise(sub(seed, f"j{k}"), t, 5.0 + k) * 30 / 1200
        fm = (0.5 * sig["swirl_depth"] / 1200) * swirl_grow(p) * np.sin(ph * (1 + 0.13 * k) + k)
        for det in (-1, 1):
            f = fb * r * 2 ** (gl + fm + jit + det * (4 + 2 * k) / 1200)
            out += np.sin(2 * math.pi * np.cumsum(f) / SR + k + det) / (1 + 0.5 * k)
    after = 0 if tl.t_int is None else np.clip(1 - (t - tl.t_int) / 0.06, 0, 1) * (t > tl.t_int) + (t <= tl.t_int)
    return out * np.clip(p, 0, 1) ** 0.8 * (1 if tl.t_int is None else after) * lev


# ---------------------------------------------------------------- the whole sound
def box(v, w):
    """Centred moving mean of v over w samples (cumulative sums, edges averaged over what exists)."""
    c = np.concatenate([[0.0], np.cumsum(v)])
    i = np.arange(len(v))
    a, b = np.maximum(0, i - w // 2), np.minimum(len(v), i + w // 2 + 1)
    return (c[b] - c[a]) / (b - a)


def level_gain(x, short=LEVEL_SHORT, long=LEVEL_LONG, amount=LEVEL_AMOUNT):
    """The slow leveller: clusters of grains and the texture's slow wobble move the short-term level by a dB or two;
    the leveller pulls the level over `short` seconds most of the way (amount) to the level over `long` seconds, so
    the designed rise is what a listener hears. Faster detail (grains, the swirl's ripple) passes untouched."""
    e = x * x
    ps = box(box(e, int(short * SR)), int(short * SR))
    pl = box(e, int(long * SR))
    return ((pl + 1e-12) / (ps + 1e-12)) ** (0.5 * amount)


def riser_mag(T, S):
    def fn(tf):
        qq = np.clip((tf - (T - S)) / S, 0, 1)
        fc = (900 * 2 ** (3.2 * qq ** 1.3))[:, None]
        M = bandpass(FREQ[None, :], fc, 2.5) + 0.3 * bandpass(FREQ[None, :], 7000, 1.0)
        M[:, 0] = 0
        return M / np.sqrt((M ** 2).sum(1, keepdims=True))
    return fn


def layers(sig, tl, n, seed, T):
    """The raw layers from the cast's start: each is counter-based, so any stretch of it renders the same."""
    t = np.arange(n) / SR
    bed = stft_layer(sub(seed, "bed"), n, bed_mag(sig, tl))
    ph, grow = tl.at(t, "phase"), swirl_grow(tl.at(t, "p"))
    bed *= 1 + sig["am"] * grow * np.sin(ph + 0.5)                # the swirl moves the level too, more as it speeds up
    tfn, (amr, amd) = texture_mag(sig, tl, seed)
    tex = stft_layer(sub(seed, "tex"), n, tfn)
    tex *= (1 + amd * smooth_noise(sub(seed, "am"), t, amr)) * (1 + sig["am"] * grow * np.sin(ph + 2.6))
    return dict(bed=bed, tex=tex, gr=grains(sig, tl, n, seed), bd=body(sig, tl, n, seed),
                rs=stft_layer(sub(seed, "riser"), n, riser_mag(T, sig["surge_len"])),
                inh=stft_layer(sub(seed, "inhale"), n, lambda tf: np.ones((len(tf), len(FREQ)))))


_CONSTANTS = {}


def constants(sig):
    """The signature's level constants: each layer's RMS over the gathering (cast to surge) of its reference countdown,
    T = 8 s, and the output gain that puts that countdown's loudest 400 ms at TARGET_LM. The game computes them once a
    hero, off the sound thread, so no buffer of the stream ever depends on a whole clip."""
    key = hashlib.sha256(repr(sorted(sig.items())).encode()).hexdigest()
    c = _CONSTANTS.get(key)
    if c is None:
        T = 8.0
        n = int(round(T * SR))
        L = layers(sig, Timeline(sig, T), n, sig["seed"], T)
        span = np.arange(n) / SR < T - sig["surge_len"]
        c = _CONSTANTS[key] = dict(levels={k: float(np.sqrt(np.mean(v[span] ** 2))) + 1e-12 for k, v in L.items()})
    if "gain" not in c:
        c["gain"] = norm_gain(render(sig, 8.0))
    return c


def render(sig, T=8.0, t_int=None, tail=1.6, noise=0, grains_out=None):
    """What a listener at the circle hears: the gathering from the cast to CUT before the first hit at T, or, with
    t_int, the gathering up to an interrupt and its collapse. noise reseeds the random parts only (a test anchor).
    Not normalised: normalise(x, constants(sig)["gain"]) gives the level the game plays. grains_out, a list, receives
    the grain layer as it sits in the result (the same leveller gain, brightness and envelope): the density measure."""
    key = hashlib.sha256(repr(sorted(sig.items())).encode()).hexdigest()
    tl = Timeline(sig, T, t_int, tail)
    n = int(round((T if t_int is None else t_int + tail) * SR))
    seed = sig["seed"] ^ (0x5DEECE66D * noise)
    t = np.arange(n) / SR
    L = layers(sig, tl, n, seed, T)
    if key in _CONSTANTS:
        lv = _CONSTANTS[key]["levels"]
    elif T == 8.0 and t_int is None and noise == 0:                # the reference countdown sets the constants
        span = t < T - sig["surge_len"]
        lv = {k: float(np.sqrt(np.mean(v[span] ** 2))) + 1e-12 for k, v in L.items()}
        _CONSTANTS[key] = dict(levels=lv)
    else:
        lv = constants(sig)["levels"]
    mix = L["bed"] / lv["bed"] + sig["texture"] * L["tex"] / lv["tex"] + sig["grain_gain"] * L["gr"] / lv["gr"] \
        + sig["body_gain"] * L["bd"] / lv["bd"]
    lg = level_gain(mix)
    mix = mix * lg
    gr = sig["grain_gain"] * L["gr"] / lv["gr"] * lg
    p, q, lev = tl.at(t, "p"), tl.at(t, "q"), tl.at(t, "level")
    # brighter as it gathers: the part above about 1.2 kHz rises by bright_db more than the rest (zero phase here; a
    # port uses a short linear-phase filter with the same response)
    X = np.fft.rfft(mix)
    fx = np.fft.rfftfreq(n, 1 / SR)
    hp = 1 / (1 + (1200 / np.maximum(fx, 1)) ** 2)
    hi = np.fft.irfft(X * hp, n)
    dim = 10 ** (-sig["bright_db"] * (1 - np.clip(p, 0, 1)) / 20)
    mix = (mix - hi) + hi * dim
    R = FAMILIES[sig["element"]]["rise"]
    db = R * (np.clip(p, 0, 1) ** sig["rise_curve"]) - R + sig["surge_db"] * q ** sig["surge_shape"]
    env = 10 ** (db / 20) * np.clip(t / FADE_IN, 0, 1) ** 2 * lev
    # the surge: a riser that sweeps up into the hit, and an optional inhale just before it
    rs = L["rs"] / lv["rs"] * 0.9 * q ** 2
    if sig["inhale"] > 0.3:
        rs += L["inh"] / lv["inh"] * 0.5 * sig["inhale"] * np.exp(np.clip(t - (T - CUT), None, 0) / 0.12) \
            * (t > T - 0.4)
    x = (mix + rs * (1 if t_int is None else lev)) * env
    if t_int is None:
        x *= np.clip((T - CUT - t) / 0.012, 0, 1)                 # ends 40 ms before the first hit
    else:
        # the game stops the gathering's stream at the stop's tick and plays the break the tick after, once vanilla has
        # released the channel (big_moves.md 7.4): a quiet tick, then the collapse as it stands by then
        x *= np.clip(np.maximum((t_int - t) / 0.005, (t - t_int - BREAK_GAP) / 0.005), 0, 1)
    if grains_out is not None:
        gh = np.fft.irfft(np.fft.rfft(gr) * hp, n)
        g = ((gr - gh) + gh * dim) * env * (np.clip((T - CUT - t) / 0.012, 0, 1) if t_int is None else 1)
        grains_out.append(g)
    # after an interrupt the same machinery runs down (Timeline): the collapse continues from where the gathering
    # was, as the game's break stream starts from the state at the interrupt while the gathering stream fades out
    return x


def hit_placeholder():
    """A PLACEHOLDER first hit for the previews (in the game, the move's own hit: thunder for E1, a downburst...)."""
    t = np.arange(int(1.2 * SR)) / SR
    ph = 2 * math.pi * np.cumsum(40 + 70 * np.exp(-t / 0.08)) / SR
    x = (1 - np.exp(-t / 0.002)) * np.exp(-t / 0.5) * np.sin(ph)
    x += 0.7 * np.exp(-t / 0.2) * band_noise(77, len(t), 40, 2500)
    x += 0.4 * np.exp(-t / 0.01) * band_noise(78, len(t), 3000, 10000)
    return x / np.abs(x).max()


# ---------------------------------------------------------------- loudness (sfxgen's meter: BS.1770 K-weighting)
def _shelf_hp():
    g, q, fc = 3.99984385397, 0.7071752369554193, 1681.9744509555319
    a = 10 ** (g / 40.0)
    w0 = 2 * math.pi * fc / SR
    al = math.sin(w0) / (2 * q)
    c = math.cos(w0)
    sa = 2 * math.sqrt(a) * al
    a0 = (a + 1) - (a - 1) * c + sa
    s = (a * ((a + 1) + (a - 1) * c + sa) / a0, -2 * a * ((a - 1) + (a + 1) * c) / a0,
         a * ((a + 1) + (a - 1) * c - sa) / a0, 2 * ((a - 1) - (a + 1) * c) / a0, ((a + 1) - (a - 1) * c - sa) / a0)
    q, fc = 0.5003270373253953, 38.13547087613982
    w0 = 2 * math.pi * fc / SR
    al = math.sin(w0) / (2 * q)
    c = math.cos(w0)
    a0 = 1 + al
    h = ((1 + c) / 2 / a0, -(1 + c) / a0, (1 + c) / 2 / a0, -2 * c / a0, (1 - al) / a0)
    return s, h


def k_weight(x):
    """K-weighting with the coefficients of tools/sfxgen/analyze.py k_weight, applied by its magnitude response."""
    X = np.fft.rfft(x)
    z = np.exp(-2j * math.pi * np.fft.rfftfreq(len(x), 1 / SR) / SR)
    H = np.ones(len(X))
    for b0, b1, b2, a1, a2 in _shelf_hp():
        H = H * np.abs((b0 + b1 * z + b2 * z * z) / (1 + a1 * z + a2 * z * z))
    return np.fft.irfft(X * H, len(x))


def windows_db(x, win, hop, t0=0.0, t1=None):
    """K-weighted loudness of windows of `win` s every `hop` s from t0 to t1 (start times, LUFS-like)."""
    y = k_weight(x) ** 2
    c = np.concatenate([[0.0], np.cumsum(y)])
    t1 = len(x) / SR - win if t1 is None else t1
    starts = np.arange(t0, t1 + 1e-9, hop)
    a = (starts * SR).astype(int)
    b = a + int(win * SR)
    m = (c[np.minimum(b, len(y))] - c[a]) / (b - a)
    return starts, -0.691 + 10 * np.log10(m + 1e-14)


def norm_gain(x, target=TARGET_LM):
    _, lm = windows_db(x, 0.4, 0.01)
    return 10 ** ((target - lm.max()) / 20)


def normalise(x, gain=None):
    """Loudest 400 ms window to TARGET_LM (or a given gain), then a soft limit at -1 dBFS."""
    x = x * (norm_gain(x) if gain is None else gain)
    lim = 10 ** (-1 / 20)
    a = np.abs(x)
    over = a > 0.7 * lim
    x[over] = np.sign(x[over]) * (0.7 * lim + 0.3 * lim * np.tanh((a[over] - 0.7 * lim) / (0.3 * lim)))
    return x


# ---------------------------------------------------------------- analysis
def stft(x, n=1024, hop=256, pad_to=None):
    xp = np.concatenate([np.zeros(n // 2), x, np.zeros(n)])
    fr = np.lib.stride_tricks.sliding_window_view(xp, n)[::hop][: len(x) // hop + 1] * np.hanning(n)
    return np.abs(np.fft.rfft(fr, n=pad_to or n, axis=1))


def onset_env(x, hop=256):
    S = stft(x, 1024, hop)
    f = np.fft.rfftfreq(1024, 1 / SR)
    L = np.log10(1 + 1000 * S / (S.max() + 1e-12))
    band = (f > 100) & (f < 8000)
    d = np.diff(L[:, band], axis=0)
    o = np.concatenate([[0.0], np.maximum(d, 0).sum(1)])
    return np.arange(len(o)) * hop / SR, o


def detrended(v):
    """v less its quadratic trend, so a rise through the countdown does not read as a correlation at every lag."""
    i = np.arange(len(v))
    return v - np.polyval(np.polyfit(i, v, 2), i)


def autocorr(v, lags):
    return max(float(np.sum(v[:-L] * v[L:]) / np.sum(v * v)) for L in lags)


def onset_measures(x, t0, t1):
    """(autocorrelation of the detrended onset envelope at a 1 s lag, the largest smoothed onset over the median)."""
    t, o = onset_env(x)
    s = (t >= t0) & (t < t1)
    v = detrended(o[s])
    lag = int(round(1.0 * SR / 256))
    ac = autocorr(v, (lag - 1, lag, lag + 1))
    sm = np.convolve(o, np.ones(4) / 4, mode="same")[s]
    return ac, float(sm.max() / np.median(sm))


def stable_share(x, t0, t1, cents=25.0, hold=0.150):
    """The share of energy in spectral peaks held within `cents` of one frequency for at least `hold` seconds (46 ms
    frames, hop 11.6 ms, zero-padded to 8192 for the frequency; peaks 10 dB over the local mean, within 40 dB of the
    frame's loudest): how much of the sound is stable partials, the "notes" the owner heard."""
    hop = 256
    S = stft(x, 1024, hop, pad_to=8192)
    tt = np.arange(len(S)) * hop / SR
    S = S[(tt >= t0) & (tt < t1)]
    P = S ** 2
    L = 10 * np.log10(P + 1e-20)
    # the local level: the mean power 24-64 bins either side (outside a partial's own main lobe of +-16 bins)
    c = np.concatenate([np.zeros((len(P), 65)), np.cumsum(P, 1), np.repeat(P.sum(1, keepdims=True), 64, 1)], 1)
    ring = (c[:, 129:] - c[:, 88:-41]) + (c[:, 41:-88] - c[:, :-129])
    loc = 10 * np.log10(ring / 82 + 1e-20)
    pk = (L[:, 1:-1] > L[:, :-2]) & (L[:, 1:-1] >= L[:, 2:]) & (L[:, 1:-1] > loc[:, 1:-1] + 10) & \
        (L[:, 1:-1] > L.max(1, keepdims=True) - 40)
    fbin = SR / 8192
    peaks = []
    for m in range(len(L)):
        j = np.nonzero(pk[m])[0] + 1
        j = j[j * fbin > 50]
        a, b, c = L[m, j - 1], L[m, j], L[m, j + 1]
        off = 0.5 * (a - c) / (a - 2 * b + c - 1e-12)
        peaks.append((np.log2((j + off) * fbin), j))
    H = int(round(hold * SR / hop))
    tol = cents / 1200
    stable = [np.zeros(len(pp[1]), bool) for pp in peaks]
    for m in range(len(peaks) - H):
        lf = peaks[m][0]
        if len(lf) == 0:
            continue
        held = np.ones(len(lf), bool)
        match = []
        for j in range(1, H + 1):
            other = peaks[m + j][0]
            if len(other) == 0:
                held[:] = False
                break
            i = np.clip(np.searchsorted(other, lf), 1, len(other) - 1)
            near = np.where(np.abs(other[i - 1] - lf) < np.abs(other[i] - lf), i - 1, i)
            held &= np.abs(other[near] - lf) <= tol
            match.append(near)
        if held.any():
            stable[m] |= held
            for j, near in enumerate(match):
                stable[m + j + 1][near[held]] = True
    tot = P.sum()
    e = 0.0
    for m, (lf, j) in enumerate(peaks):
        for jj in j[stable[m]]:
            e += P[m, max(0, jj - 16):jj + 17].sum()
    return float(e / tot)


def centroid_oct(x, t0, t1, win=0.25):
    S = stft(x, 1024, 256) ** 2
    f = np.fft.rfftfreq(1024, 1 / SR)
    band = (f > 60) & (f < 10000)
    tt = np.arange(len(S)) * 256 / SR
    starts = np.arange(t0, t1 - win + 1e-9, win)
    out = []
    for s in starts:
        m = (tt >= s) & (tt < s + win)
        p = S[m][:, band].sum(0)
        out.append(math.log2((p * f[band]).sum() / p.sum()))
    return starts, np.array(out)


def spearman(a, b):
    ra, rb = np.argsort(np.argsort(a)), np.argsort(np.argsort(b))
    return float(np.corrcoef(ra, rb)[0, 1])


# ---------------------------------------------------------------- the distance between two signatures' sounds
THIRDS = 1000 * 2 ** (np.arange(-10, 11) / 3)      # 1/3-octave centres, 99 Hz to 10 kHz


def features(x, T):
    """Measured on the audio, the same whatever the countdown's length (windows in progress, not seconds):
    S, the spectral shape in 1/3 octaves at three stages (dB, each minus its mean): the timbre and where its
    resonances sit; M, the motion: each of three bands' envelope fluctuation (its slow trend removed, averaged over
    1 s segments) in five octave bands of 1-32 Hz (dB re the band's level): swirl, crackle, buzz, bubbling."""
    Sx = stft(x, 2048, 512) ** 2
    f = np.fft.rfftfreq(2048, 1 / SR)
    tt = np.arange(len(Sx)) * 512 / SR
    spec = []
    for a, b in ((0.10, 0.30), (0.40, 0.60), (0.62, 0.82)):
        m = (tt >= a * T) & (tt < b * T)
        p = Sx[m].mean(0)
        lv = [10 * math.log10(p[(f >= c * 2 ** (-1 / 6)) & (f < c * 2 ** (1 / 6))].sum() + 1e-20) for c in THIRDS]
        lv = np.array(lv)
        spec.append(lv - lv.mean())
    hop = 64
    S2 = stft(x, 256, hop) ** 2
    f2 = np.fft.rfftfreq(256, 1 / SR)
    t2 = np.arange(len(S2)) * hop / SR
    m = (t2 >= 0.2 * T) & (t2 < 0.82 * T)
    seg = int(SR / hop)
    fm = np.fft.rfftfreq(seg, hop / SR)
    mod = []
    for lo, hi in ((60, 500), (500, 2500), (2500, 10000)):
        e = S2[m][:, (f2 >= lo) & (f2 < hi)].sum(1)
        sp = np.zeros(len(fm))
        k = 0
        for i0 in range(0, len(e) - seg + 1, seg // 2):
            v = e[i0:i0 + seg]
            v = v / v.mean() - 1
            i = np.arange(seg)
            v = v - np.polyval(np.polyfit(i, v, 1), i)
            sp += np.abs(np.fft.rfft(v * np.hanning(seg))) ** 2
            k += 1
        sp /= max(k, 1)
        for a in (1, 2, 4, 8, 16):
            mod.append(10 * math.log10(sp[(fm >= a) & (fm < 2 * a)].sum() + 1e-12))
    return np.concatenate(spec), np.array(mod)


K_SEEDS = 3        # the lint renders a hero this many times, with other random numbers, and averages the features


def hero_features(sig, T=8.0, seeds=range(K_SEEDS)):
    """A hero's measured features (78 numbers: the 63 of S, then the 15 of M), averaged over renders with other random
    numbers (noise seeds), so the random detail of one render (where each grain falls) does not count as identity."""
    return np.mean([np.concatenate(features(normalise(render(sig, T, noise=k)), T)) for k in seeds], 0)


def feature_spread(sigs, T=8.0):
    """Each feature's spread across re-renders of one hero: the root of the mean, over the heroes given, of its variance
    across K_SEEDS renders with other random numbers. Frozen with the reference renderer as the lint's table."""
    v = []
    for sig in sigs:
        a = np.array([np.concatenate(features(normalise(render(sig, T, noise=k)), T)) for k in range(K_SEEDS)])
        v.append(a.var(0, ddof=1))
    return np.sqrt(np.mean(v, 0))


def distance(fa, fb, spread):
    """The root mean square, over the 78 features, of each feature's difference in units of its own re-render spread:
    a noisy feature (the motion's low bands) counts for little, a steady one (the spectral shape) for much. Two
    averages of K_SEEDS renders of one hero differ by about sqrt(2 / K_SEEDS) = 0.82 in these units."""
    return float(np.sqrt(np.mean(((fa - fb) / spread) ** 2)))


# ---------------------------------------------------------------- files
def write_wav(path, x):
    x16 = (np.clip(x, -1, 1) * 32767).round().astype("<i2")
    with wave.open(path, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(x16.tobytes())


def read_wav(path):
    with wave.open(path, "rb") as w:
        sr = w.getframerate()
        x = np.frombuffer(w.readframes(w.getnframes()), "<i2").astype(np.float64) / 32767
    assert sr == SR, sr
    return x


def ogg_bytes(x):
    """Encoded with the flags of tools/sfxgen/codec.py encode_ogg (libvorbis q 2, bit-exact)."""
    pcm = (np.clip(x, -1, 1) * 32767).round().astype("<i2").tobytes()
    p = subprocess.run([FFMPEG, "-hide_banner", "-loglevel", "error", "-nostdin", "-threads", "1", "-f", "s16le",
                        "-ar", str(SR), "-ac", "1", "-i", "pipe:0", "-map_metadata", "-1", "-c:a", "libvorbis",
                        "-q:a", "2", "-fflags", "+bitexact", "-flags:a", "+bitexact", "-f", "ogg", "pipe:1"],
                       input=pcm, capture_output=True, check=True)
    return p.stdout


# ---------------------------------------------------------------- the measured targets of 7.4 (PROPOSED)
TARGETS = dict(ac1s=0.20, onset_ratio=3.0, rise=(10.0, 14.0), dip=1.5, gap=6.0, cent_rise=0.7, cent_rho=0.85,
               dens_rise=3.0, share_rise=2.0, stable=0.05, surge=2.0, fall=20.0, fall_cent=0.8)


def grain_index(g, t0, t1):
    """Texture density index of the grain layer: mean squared over variance of its 2 ms power envelope (the slow level
    removed), which for a Poisson stream of grains is the grains a second times a grain's length."""
    e = np.convolve(g * g, np.ones(44) / 44, mode="same")[::22]
    c = np.concatenate([[0.0], np.cumsum(e)])
    i = np.arange(len(e))
    a, b = np.maximum(0, i - 125), np.minimum(len(e), i + 125)
    e = e / ((c[b] - c[a]) / (b - a) + 1e-20)
    s = e[int(t0 * 1000):int(t1 * 1000)]
    return float(s.mean() ** 2 / (s.var() + 1e-20))


def grain_share(raw, graw, t0, t1):
    """The grains' share of the mix: the share of 5 ms windows from t0 to t1 in which the grain layer, as it sits in the
    mix, is louder than everything else in at least one octave band from 125 Hz to 8 kHz (a grain heard over the
    rest). raw is the render, graw its grain layer (render's grains_out), both before normalising."""
    n = int(0.005 * SR)
    m = len(raw) // n * n
    G = np.fft.rfft(graw)
    R = np.fft.rfft(raw) - G
    f = np.fft.rfftfreq(len(raw), 1 / SR)
    lead = np.zeros(m // n, bool)
    for lo in (125, 250, 500, 1000, 2000, 4000):
        band = (f >= lo) & (f < 2 * lo)
        pg = np.mean(np.fft.irfft(G * band, len(raw))[:m].reshape(-1, n) ** 2, 1)
        pr = np.mean(np.fft.irfft(R * band, len(raw))[:m].reshape(-1, n) ** 2, 1)
        lead |= pg > pr
    tt = np.arange(len(lead)) * 0.005
    return float(lead[(tt >= t0) & (tt + 0.005 <= t1)].mean())


def measure_countdown(x, T, S, g=None, parts=None):
    """Every countdown target on one render (x normalised, the gathering only), from 0.5 s to the surge's start;
    g is the grain layer alone (the stem's density index), parts the raw render and its grain layer as mixed."""
    a, b = 0.5, T - S
    m = {}
    m["ac1s"], m["onset_ratio"] = onset_measures(x, a, b)
    st, ldb = windows_db(x, 0.25, 0.25, 0.25, b - 0.25)
    e = (st >= 0.05 * T) & (st + 0.25 <= 0.15 * T)
    late = (st >= 0.75 * T) & (st + 0.25 <= 0.85 * T)
    m["rise"] = float(ldb[late].mean() - ldb[e].mean())
    m["dip"] = float((np.maximum.accumulate(ldb) - ldb).max())
    s5, l5 = windows_db(x, 0.05, 0.05, a, b - 0.05)
    med = np.array([np.median(l5[max(0, i - 10):i + 10]) for i in range(len(l5))])
    m["gap"] = float((med - l5).max())
    cs, co = centroid_oct(x, 0.25, b)
    e = (cs >= 0.05 * T) & (cs + 0.25 <= 0.15 * T)
    late = (cs >= 0.75 * T) & (cs + 0.25 <= 0.85 * T)
    m["cent_rise"] = float(co[late].mean() - co[e].mean())
    m["cent_rho"] = spearman(cs, co)
    m["stable"] = stable_share(x, a, b)
    if g is not None:
        # in progress, as the rise and the centroid: 65-85% of the countdown against 5-25%
        m["dens_rise"] = grain_index(g, 0.65 * T, min(0.85 * T, b)) / grain_index(g, 0.05 * T, 0.25 * T)
    if parts is not None:
        m["share_rise"] = grain_share(*parts, 0.65 * T, min(0.85 * T, b)) / max(grain_share(*parts, 0.05 * T, 0.25 * T),
                                                                                0.01)
        m["share_late"] = grain_share(*parts, 0.65 * T, min(0.85 * T, b))
    _, lf = windows_db(x, 0.4, 0.4, T - CUT - 0.4, T - CUT - 0.4)
    _, lb = windows_db(x, 1.0, 1.0, b - 1.0, b - 1.0)
    m["surge"] = float(lf[0] - lb[0])
    m["cut"] = float(20 * math.log10(np.abs(x[int((T - CUT + 0.013) * SR):int(T * SR)]).max() + 1e-9))
    return m


def measure_interrupt(x, t_int):
    m = {}
    _, l0 = windows_db(x, 0.25, 0.25, t_int - 0.25, t_int - 0.25)
    _, l1 = windows_db(x, 0.25, 0.25, t_int + 0.75, t_int + 0.75)
    m["fall"] = float(l0[0] - l1[0])
    _, co = centroid_oct(x, t_int - 0.25, t_int + 0.75, win=0.25)
    m["fall_cent"] = float(co[0] - co[-1])
    m["stable"] = stable_share(x, t_int, t_int + 1.2)
    return m


def passfail(name, v):
    tg = TARGETS[name]
    if name in ("rise",):
        return tg[0] <= v <= tg[1]
    if name in ("ac1s", "onset_ratio", "dip", "gap", "stable"):
        return v <= tg
    return v >= tg


def worse(name, a, b):
    """The value of a and b further from passing (for the rise band, further from its middle)."""
    if name == "rise":
        mid = sum(TARGETS["rise"]) / 2
        return a if abs(a - mid) > abs(b - mid) else b
    if name in ("ac1s", "onset_ratio", "dip", "gap", "stable"):
        return max(a, b)
    return min(a, b)


def fmt(m, keys):
    return "  ".join(f"{k} {m[k]:.3f}{'' if k not in TARGETS else (' ok' if passfail(k, m[k]) else ' FAIL')}"
                     for k in keys if k in m)


# ---------------------------------------------------------------- pictures
def spectrogram(path, clips, label):
    """Log-frequency spectrograms (60 Hz - 10 kHz) side by side, each with its K-weighted loudness (0.1 s steps of
    0.25 s windows) drawn over it in white."""
    from PIL import Image, ImageDraw, ImageFont
    fnt = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 12)
    H, pps, top, left = 220, 40, 34, 46
    panels = []
    for name, x in clips:
        S = 20 * np.log10(stft(x, 1024, 256) + 1e-6).T
        fr = np.fft.rfftfreq(1024, 1 / SR)
        logf = np.geomspace(60, 10000, H)
        img = S[np.searchsorted(fr, logf).clip(0, len(fr) - 1)][::-1]
        img = np.clip((img - img.max() + 75) / 75, 0, 1)
        w = int(len(x) / SR * pps)
        im = Image.fromarray((img * 255).astype(np.uint8)).resize((w, H))
        rgb = Image.merge("RGB", (im.point(lambda v: int(v * 0.55)), im.point(lambda v: int(v * 0.85)), im))
        st, ldb = windows_db(x, 0.25, 0.1, 0.0, len(x) / SR - 0.25)
        panels.append((name, rgb, st, ldb))
    W = sum(p[1].width + left + 10 for p in panels) + 10
    out = Image.new("RGB", (W, top + H + 56), (18, 18, 24))
    d = ImageDraw.Draw(out)
    x0 = 10
    for name, rgb, st, ldb in panels:
        ox = x0 + left
        out.paste(rgb, (ox, top))
        d.text((ox, 6), name, fill=(240, 240, 240), font=fnt)
        for hz in (100, 1000, 10000):
            yy = top + int((1 - math.log(hz / 60) / math.log(10000 / 60)) * (H - 1))
            d.text((x0, yy - 7), f"{hz // 1000}k" if hz >= 1000 else f"{hz}", fill=(190, 190, 190), font=fnt)
        for s in range(int(rgb.width / pps) + 1):
            d.line([(ox + s * pps, top + H), (ox + s * pps, top + H + 4)], fill=(190, 190, 190))
            d.text((ox + s * pps - 3, top + H + 5), f"{s}", fill=(190, 190, 190), font=fnt)
        lo, hi = -40.0, -8.0      # loudness axis, LUFS-like
        pts = [(ox + int((t + 0.125) * pps), top + int((hi - np.clip(v, lo, hi)) / (hi - lo) * (H - 1)))
               for t, v in zip(st, ldb)]
        d.line(pts, fill=(255, 255, 255), width=2)
        d.text((ox + rgb.width - 92, top + 4), "loudness -40..-8", fill=(255, 255, 255), font=fnt)
        x0 += rgb.width + left + 10
    d.text((10, top + H + 24),
           "seconds; white line: K-weighted loudness of 0.25 s windows; the hit at 8 s is a placeholder",
           fill=(200, 200, 200), font=fnt)
    d.rectangle([W - 222, top + H + 22, W - 8, top + H + 40], fill=(0, 0, 0))
    d.text((W - 216, top + H + 24), label, fill=(255, 255, 255), font=fnt)
    out.save(path)


def load_circle_module():
    import importlib.util
    path = os.path.join(os.path.dirname(os.path.abspath(__file__)), "magic_circle.py")
    spec = importlib.util.spec_from_file_location("magic_circle_sketch", path)
    mc = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mc)
    return mc


def video(out_dir, work, examples, audio, label):
    """The sky circle's countdown for each example in its element's colour with its sound, then example A
    interrupted at 5 s: magic_circle.py's renderer, its glyphs read back from the committed atlas."""
    from PIL import Image
    mc = load_circle_module()
    a = np.asarray(Image.open(os.path.join(out_dir, "circle_atlas.png")))[..., 3].astype(np.float32) / 255
    glyphs = [a[(i // 16) * 64 + 7:(i // 16) * 64 + 57, (i % 16) * 64 + 7:(i % 16) * 64 + 57] for i in range(224)]
    W = H = 320
    ss = 2
    ctx = mc.make_ctx((10.0, 14.0, 64.0), (0.0, 9.0, 0.0), 70, W * ss, H * ss)
    stars = [(9, 2), (7, 2), (10, 3), (8, 3)]
    fd = os.path.join(work, "gather_frames")
    os.makedirs(fd, exist_ok=True)
    n = 0
    seqs = [(k, el, None, 95) for k, el in examples] + [(examples[0][0], examples[0][1], 5.0, 70)]
    for i, (k, el, t_int, nf) in enumerate(seqs):
        c = mc.Circle(3 + 11 * (i % 4), glyphs, star=stars[i % 4], seal=mc.SEALS[i % 4])
        for j in range(nf):
            t = j / 10
            p = os.path.join(fd, f"f{n:03d}.png")
            if not os.path.exists(p):
                img = mc.to_img(mc.perspective_frame(c, ctx, t, "sky", el, t_int=t_int)).reduce(ss)
                tag = f"example {k} ({el})  {t:4.1f} s" + ("  hit" if t_int is None and 8.0 <= t < 8.5 else "")
                if t_int is not None:
                    tag = f"example {k} ({el}), interrupted at 5 s  {t:4.1f} s"
                mc.LABEL = label + " or effect"
                mc.label(img, tag)
                img.save(p)
            n += 1
    aw = os.path.join(work, "gather_video_audio.wav")
    write_wav(aw, audio)
    mp4 = os.path.join(out_dir, "circle_preview.mp4")
    subprocess.run([FFMPEG, "-y", "-loglevel", "error", "-threads", "1", "-framerate", "10", "-i",
                    os.path.join(fd, "f%03d.png"), "-i", aw, "-c:v", "libx264", "-preset", "medium", "-crf", "28",
                    "-pix_fmt", "yuv420p", "-c:a", "aac", "-b:a", "64k", "-shortest", "-movflags", "+faststart", mp4],
                   check=True)
    return n


# ---------------------------------------------------------------- main
EXAMPLES = [("A", "shock"), ("B", "fire"), ("C", "frost"), ("D", "venom")]
LABEL = "sketch, not the in-game sound"


def main():
    import time
    args = sys.argv[1:]
    if len(args) < 2:
        sys.exit("usage: python3 -I gather_sound.py OUT_DIR WORK_DIR [--old OLD_WAV] [--video]")
    out, work = os.path.abspath(args[0]), os.path.abspath(args[1])
    old = args[args.index("--old") + 1] if "--old" in args else None
    os.makedirs(out, exist_ok=True)
    os.makedirs(work, exist_ok=True)
    L = []
    T = 8.0
    L.append("Gathering sound for big moves (big_moves.md 7.4): measures of the prototype,"
             " tools/bigmoves/gather_sound.py.")
    L.append(f"Every preview it writes is a {LABEL}.")
    L.append("All renders 22050 Hz mono, normalised so the loudest 400 ms window (K-weighted) is"
             f" {TARGET_LM} LUFS-like.")
    L.append("Targets (PROPOSED): " + ", ".join(f"{k} {v}" for k, v in TARGETS.items()))
    L.append("")

    # the four examples: full previews, the interrupted one, every countdown target
    hit = hit_placeholder()
    full, sigs, gains = {}, {}, {}
    t_render = []
    keys = ["ac1s", "onset_ratio", "rise", "dip", "gap", "cent_rise", "cent_rho", "dens_rise", "share_rise", "stable",
            "surge"]
    L.append(f"1. The four examples, countdown T = {T} s (targets from 0.5 s to the surge's start):")
    for k, el in EXAMPLES:
        sig = signature(f"example_{k.lower()}", el)
        sigs[k] = sig
        t0 = time.time()
        go = []
        raw = render(sig, T, grains_out=go)
        t_render.append((time.time() - t0) / T)
        gains[k] = norm_gain(raw)
        x = normalise(raw, gains[k])
        tl = Timeline(sig, T)
        g = grains(sig, tl, len(x), sig["seed"])
        m = measure_countdown(x, T, sig["surge_len"], g, (raw, go[0]))
        L.append(f"  example {k} ({el}): " + fmt(m, keys)
                 + f"  peak in the last 27 ms before the hit {m['cut']:.0f} dBFS")
        prev = np.concatenate([x, np.zeros(int(1.5 * SR))])
        h = hit * 10 ** ((-11 - windows_db(hit, 0.4, 0.01)[1].max()) / 20)
        prev[int(T * SR):int(T * SR) + len(h)] += h
        full[k] = np.clip(prev, -0.98, 0.98)
        write_wav(os.path.join(out, f"gather_{k.lower()}.wav"), full[k])
    # any length: example A at longer countdowns
    sigA = sigs["A"]
    for TT in (11.0, 13.0, 16.0, 24.0):
        go = []
        raw = render(sigA, TT, grains_out=go)
        xx = normalise(raw)
        m = measure_countdown(xx, TT, sigA["surge_len"], grains(sigA, Timeline(sigA, TT), len(xx), sigA["seed"]),
                              (raw, go[0]))
        L.append(f"  example A at T = {TT} s: " + fmt(m, keys))
    # interrupts
    L.append("  interrupts of example A (fall: dB from the 0.25 s before the interrupt to 0.75-1.0 s after; fall_cent:"
             " octaves the centroid falls in 1 s; stable: in the 1.2 s after):")
    inter = None
    xa = normalise(render(sigA, T), gains["A"])
    for ti in (2.0, 5.0, 7.5):
        xi = normalise(render(sigA, T, t_int=ti), gains["A"])
        j0, j1 = int(0.3 * SR), int((ti - 1.2) * SR)
        same = 10 * math.log10(np.mean((xi[j0:j1] - xa[j0:j1]) ** 2) / np.mean(xa[j0:j1] ** 2) + 1e-30) \
            if j1 > j0 else float("nan")
        L.append(f"    at {ti} s: " + fmt(measure_interrupt(xi, ti), ["fall", "fall_cent", "stable"])
                 + f"  same as the uninterrupted render before {ti - 1.2:.1f} s: difference {same:.0f} dB")
        if ti == 5.0:
            inter = np.clip(xi, -0.98, 0.98)
            write_wav(os.path.join(out, "gather_a_interrupted.wav"), inter)
    for k, el in EXAMPLES[1:]:
        xi = normalise(render(sigs[k], T, t_int=5.0), gains[k])
        L.append(f"    example {k} ({el}) at 5.0 s: "
                 + fmt(measure_interrupt(xi, 5.0), ["fall", "fall_cent", "stable"]))
    if old:
        xo = read_wav(old)
        m = measure_countdown(xo, 8.0, 1.0)
        L.append("  the earlier pulse sketch (warning_full.wav, git history), the same span 0.5-7.0 s: "
                 + fmt(m, ["ac1s", "onset_ratio", "rise", "dip", "gap", "cent_rise", "cent_rho", "stable"]))
    # every target on more signatures and lengths than the examples
    runs, fails, worst = 0, [], {k: None for k in keys}
    for el in ELEMENTS:
        for i in range(1, 5):
            sp = signature(f"probe_{el}_{i}", el)
            for TT in (8.0, 11.0, 13.0):
                go = []
                raw = render(sp, TT, grains_out=go)
                xx = normalise(raw)
                m = measure_countdown(xx, TT, sp["surge_len"], grains(sp, Timeline(sp, TT), len(xx), sp["seed"]),
                                      (raw, go[0]))
                runs += 1
                for k in keys:
                    worst[k] = m[k] if worst[k] is None else worse(k, m[k], worst[k])
                bad = [f"{k} {m[k]:.2f}" for k in keys if not passfail(k, m[k])]
                if bad:
                    fails.append(f"probe_{el}_{i} at {TT:g} s: " + ", ".join(bad))
    L.append("  32 probe signatures (probe_<element>_1..4) at T = 8, 11 and 13 s:"
             f" {runs - len(fails)} of {runs} renders"
             " pass every target; the worst value of each: " + ", ".join(f"{k} {worst[k]:.2f}" for k in keys))
    for f_ in fails:
        L.append(f"    fails: {f_}")
    L.append(f"  render time of this numpy prototype: {np.mean(t_render) * 1000:.0f} ms a second of sound"
             " (an indication,"
             " not the Java cost)")
    L.append("")

    # the distance between signatures, its anchors, the threshold and the lint
    L.append("2. Distance between signatures (features measured on the audio at T = 8 s: the 1/3-octave shape at three"
             " stages, 63 numbers, and the envelope motion 1-32 Hz in three bands, 15; each the mean of"
             f" {K_SEEDS} renders with other random numbers; the distance is the RMS of the differences, each in"
             " units of that feature's re-render spread):")
    cal = [signature(f"calib_{el}_{i}", el) for el in ELEMENTS for i in range(1, 4)]
    spread = feature_spread(cal)
    L.append(f"  re-render spread of each feature, from {len(cal)} calibration heroes (calib_<element>_1..3) x"
             f" {K_SEEDS} renders: shape median {np.median(spread[:63]):.2f} dB, motion median"
             f" {np.median(spread[63:]):.2f} dB; the frozen table, S then M, in 0.01 dB:")
    L.append("    " + " ".join(f"{v * 100:.0f}" for v in spread))
    pop = [(f"probe_{el}_{i}", el) for el in ELEMENTS for i in range(1, 5)]
    heroes = [(f"example_{k.lower()}", el) for k, el in EXAMPLES] + pop
    hs = {hid: signature(hid, el) for hid, el in heroes}
    feat = {hid: hero_features(hs[hid]) for hid, _ in heroes}
    anc = []
    for hid, _ in heroes:
        again = hero_features(hs[hid], seeds=range(K_SEEDS, 2 * K_SEEDS))
        anc.append(("other random numbers", hid, distance(feat[hid], again, spread)))
    for k, _ in EXAMPLES:
        hid = f"example_{k.lower()}"
        anc.append(("countdown 11 s", hid, distance(feat[hid], hero_features(hs[hid], T=11.0), spread)))
    av = np.array([d for _, _, d in anc])
    worst_a = max(anc, key=lambda a: a[2])
    L.append(f"  same-signature anchors ({len(heroes)} heroes, seeds 0-{K_SEEDS - 1} against"
             f" {K_SEEDS}-{2 * K_SEEDS - 1};"
             f" the 4 examples also at T = 11 s against 8 s): median {np.median(av):.2f}, 95th percentile"
             f" {np.percentile(av, 95):.2f}, largest {av.max():.2f} ({worst_a[1]}, {worst_a[0]})")
    nu = math.ceil(av.max() * 10) / 10
    theta = math.ceil(1.25 * av.max() * 10) / 10
    L.append(f"  the noise ceiling (PROPOSED): {nu}, the largest anchor rounded up: what one hero re-rendered may"
             " measure")
    L.append(f"  threshold (PROPOSED): {theta}, a quarter above the largest anchor, rounded up: closer than that is not"
             " shown to be another sound, and the lint refuses it")
    sA = hs["example_a"]
    near = dict(sA)
    for key in ("base", "glide", "q0", "q1", "swirl0", "swirl1", "grain0", "grain1", "grain_lo", "lowf", "bright_db"):
        near[key] = sA[key] * 1.03
    near["ratios"] = [r * 1.03 for r in sA["ratios"]]
    near["body_ratios"] = [r * 1.03 for r in sA["body_ratios"]]
    dn = distance(feat["example_a"], hero_features(near), spread)
    L.append(f"  a near copy of example A (each number 3% off): {dn:.2f}, refused: {dn < theta}")

    def pairs(fs, kind):
        ids = list(fs)
        out_ = []
        for i in range(len(ids)):
            for j in range(i + 1, len(ids)):
                same_el = kind[ids[i]] == kind[ids[j]]
                out_.append((distance(fs[ids[i]], fs[ids[j]], spread), ids[i], ids[j], same_el))
        return sorted(out_)

    sw_cache = {}

    def swirl_gap(hid, el, salt, f0):
        """The swirl stopped (no turning; its renders on other random numbers) against the hero: over the noise
        ceiling when the swirl is heard in the mix."""
        if (hid, salt) not in sw_cache:
            st = dict(signature(hid, el, salt=salt))
            st["swirl0"] = st["swirl1"] = 1e-4
            sw_cache[(hid, salt)] = distance(f0, hero_features(st, seeds=range(K_SEEDS, 2 * K_SEEDS)), spread)
        return sw_cache[(hid, salt)]

    def lint(order, el_of, f0s, salts=8):
        """Heroes in order; one within theta of a kept hero, or whose swirl is not heard (its swirl stopped measures
        within the noise ceiling), takes its next salt; after `salts` it is reported, not kept silently. Returns the
        kept features, the re-rolls with their reason, the heroes that ran out of salts and each hero's salt."""
        kept, rer, out_of, salts_ = {}, [], [], {}
        for hid in order:
            f0, salt, why = f0s[hid], 0, []
            while True:
                near_ = min((distance(f0, kept[h], spread), h) for h in kept) if kept else (99.0, "")
                bad = "near " + near_[1] if near_[0] < theta else (
                    "swirl" if swirl_gap(hid, el_of[hid], salt, f0) < nu else "")
                if not bad or salt == salts:
                    break
                why.append(bad)
                salt += 1
                f0 = hero_features(signature(hid, el_of[hid], salt=salt))
            if salt:
                rer.append(f"{hid} (salt {salt}: {', '.join(why)})")
            if bad:
                out_of.append(f"{hid} ({bad})")
            kept[hid] = f0
            salts_[hid] = salt
        return kept, rer, out_of, salts_

    el_of = dict(heroes)
    pp = pairs(feat, el_of)
    same = [d for d, _, _, s_ in pp if s_]
    cross = [d for d, _, _, s_ in pp if not s_]
    L.append(f"  before the lint, {len(feat)} heroes (the 4 examples and 32 probes, 4 per element): same element"
             f" smallest {min(same):.2f}, median {np.median(same):.2f}; different elements smallest {min(cross):.2f},"
             f" median {np.median(cross):.2f}; pairs under the threshold {sum(d < theta for d, *_ in pp)}")
    # the swirl is heard: the swirl stopped (no turning) against the hero, on other random numbers
    sw = sorted((swirl_gap(hid, el, 0, feat[hid]), hid) for hid, el in pop)
    L.append(f"  the swirl stopped against the hero (32 probes, its renders on seeds {K_SEEDS}-{2 * K_SEEDS - 1}):"
             f" smallest {sw[0][0]:.2f} ({sw[0][1]}), median {np.median([d for d, _ in sw]):.2f}; over the noise"
             f" ceiling: {sum(d >= nu for d, _ in sw)} of {len(sw)}"
             + "".join(f"; under it: {h} {d:.2f}" for d, h in sw if d < nu) + " (the lint re-rolls those)")
    kept, rer, out_of, _ = lint([h for h, _ in heroes], el_of, feat)
    pk = pairs(kept, el_of)
    L.append(f"  after the lint (re-rolled: {'; '.join(rer) or 'none'}; out of salts: {', '.join(out_of) or 'none'}):"
             f" smallest of all {len(pk)} pairs {pk[0][0]:.2f} ({pk[0][1]} / {pk[0][2]})")
    # crowding: a roster's worth of one element (yard moves are open to any hero, about 25 an element of 200)
    crowd = {}
    for el in ("fire", "frost"):
        ids = [f"roster_{el}_{i}" for i in range(1, 26)]
        eo = {h: el for h in ids}
        f0s = {h: hero_features(signature(h, el)) for h in ids}
        p0 = pairs(f0s, eo)
        kept, rer, out_of, salts = lint(ids, eo, f0s)
        pk = pairs(kept, eo)
        crowd[el] = (pk, salts)
        L.append(f"  crowding, 25 {el} heroes (roster_{el}_1..25): before the lint smallest {p0[0][0]:.2f}, median"
                 f" {np.median([d for d, *_ in p0]):.2f}, pairs under the threshold {sum(d < theta for d, *_ in p0)};"
                 f" the lint re-rolls {len(rer)}, out of salts {len(out_of)}"
                 f"{' ' + ', '.join(out_of) if out_of else ''};"
                 f" after it smallest {pk[0][0]:.2f} ({pk[0][1]} / {pk[0][2]}), median"
                 f" {np.median([d for d, *_ in pk]):.2f}")
    # two heroes of one element, for the owner's ear: the closest pair the lint lets through among the 25 fire
    # heroes (then the first again with other random numbers: what "the same sound" means to the lint), and a pair
    # at the median distance
    pk, salts = crowd["fire"]
    med = pk[len(pk) // 2]

    def part(hid, noise=0):
        sg = signature(hid, "fire", salt=salts[hid])
        x = normalise(render(sg, T, noise=noise), norm_gain(render(sg, T)))
        h = hit[:int(0.6 * SR)] * 10 ** ((-11 - windows_db(hit, 0.4, 0.01)[1].max()) / 20)
        h *= np.clip((0.6 - np.arange(len(h)) / SR) / 0.2, 0, 1)
        return np.clip(np.concatenate([x, h, np.zeros(int(0.4 * SR))]), -0.98, 0.98)
    write_wav(os.path.join(out, "gather_pair_closest.wav"),
              np.concatenate([part(pk[0][1]), part(pk[0][2]), part(pk[0][1], noise=1)]))
    write_wav(os.path.join(out, "gather_pair_median.wav"), np.concatenate([part(med[1]), part(med[2])]))
    one = {h: hero_features(signature(h, "fire", salt=salts[h]), seeds=(0,)) for h in pk[0][1:3]}
    dsame = distance(one[pk[0][1]], hero_features(signature(pk[0][1], "fire", salt=salts[pk[0][1]]), seeds=(1,)),
                     spread)
    dpair = distance(one[pk[0][1]], one[pk[0][2]], spread)
    L.append(f"  previews of one element: gather_pair_closest.wav, {pk[0][1]} then {pk[0][2]} ({pk[0][0]:.2f}, the"
             f" closest pair the lint lets through among the 25 fire heroes), then {pk[0][1]} again with other random"
             f" numbers (one render against one, as heard: the pair {dpair:.2f}, the same hero {dsame:.2f});"
             f" gather_pair_median.wav, {med[1]} then {med[2]} ({med[0]:.2f}, the median pair)")
    L.append("")

    # what each engine option costs
    L.append("3. Engine options (Ogg: libvorbis q 2 with sfxgen's flags, tools/sfxgen/codec.py):")
    per = []
    for k, el in EXAMPLES:
        x = full[k][:int((T - CUT) * SR)]
        climb = len(ogg_bytes(x))
        loop = len(ogg_bytes(x[int(0.5 * SR):int(2.5 * SR)]))
        xi = normalise(render(sigs[k], T, t_int=5.0), gains[k])
        brk = len(ogg_bytes(xi[int(5.0 * SR):]))
        per.append(climb + loop + brk)
        L.append(f"  (a) example {k}: climb 8 s {climb} bytes, a 2 s loop {loop}, the break {brk}:"
                 f" {climb + loop + brk}")
    avg = float(np.mean(per))
    L.append(f"  (a) about {avg / 1024:.0f} KB a hero: 10 heroes {10 * avg / 1048576:.2f} MB,"
             f" 50 {50 * avg / 1048576:.1f} MB,"
             f" 200 {200 * avg / 1048576:.1f} MB (SOUND.md 11: about 24 KB of its own files a batch hero, about 7 MB"
             " of sound for the roster)")
    loopx = full["A"][int(2.0 * SR):int(4.0 * SR)]
    yb = np.tile(loopx, 4)
    lag2 = (int(2.0 * SR / 256) - 1, int(2.0 * SR / 256), int(2.0 * SR / 256) + 1)
    to, oo = onset_env(yb)
    acb = autocorr(detrended(oo[(to > 0.5) & (to < 7.5)]), lag2)
    to, oo = onset_env(full["A"])
    aca = autocorr(detrended(oo[(to > 0.5) & (to < T - sigs["A"]["surge_len"])]), lag2)
    L.append(f"  (b) a 2 s loop of example A repeated at one pitch: onset autocorrelation at the 2 s lag {acb:.2f},"
             f" against {aca:.2f} for the gathering (a rising pitch shortens the period to 1.33 s at 1.5; it still"
             " repeats)")
    L.append(f"  (c) jar: one shared silent placeholder Ogg for the stream's sounds.json entry: "
             f"{len(ogg_bytes(np.zeros(int(0.1 * SR))))} bytes; per hero nothing in the jar (its inputs come"
             " with the circle's payload, big_moves.md 7.1)")

    L.append("")

    clips = [(f"example {k} ({el})", full[k]) for k, el in EXAMPLES]
    spectrogram(os.path.join(out, "gather_spectrogram.png"), clips, LABEL)
    if "--video" in args:
        nine = int(9.5 * SR)
        audio = np.concatenate([np.concatenate([full[k], np.zeros(max(0, nine - len(full[k])))])[:nine]
                                for k, _ in EXAMPLES] + [inter[:int(7.0 * SR)]])
        n = video(out, work, EXAMPLES, audio, LABEL)
        size = os.path.getsize(os.path.join(out, "circle_preview.mp4"))
        L.append(f"video: {n} frames at 10 fps, circle_preview.mp4 {size} bytes")
    for fn in sorted(os.listdir(out)):
        if fn.startswith("gather_") and fn != "gather_measure.txt":
            L.append(f"file {fn}: {os.path.getsize(os.path.join(out, fn))} bytes")
    import textwrap
    W = []
    for line in L:
        ind = len(line) - len(line.lstrip(" "))
        W += textwrap.wrap(line, 120, subsequent_indent=" " * (ind + 4), break_long_words=False) or [""]
    L = W
    with open(os.path.join(out, "gather_measure.txt"), "w") as f:
        f.write("\n".join(L) + "\n")
    print("\n".join(L))


if __name__ == "__main__":
    main()
