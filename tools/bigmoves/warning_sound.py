# Makes the warning sound's WAVs, its Ogg pieces and measures, the spectrogram and the circle video with sound,
# for big_moves.md 7.4. Run: python3 -I warning_sound.py OUT_DIR WORK_DIR (after magic_circle.py, same WORK)
# Warning sound sketch for big moves (big_moves.md L5): a rising drone, one pulse a second that grows louder, higher
# and one layer richer each time, a swell and the strike; and an interrupted ending that falls away.
#
# Original synthesis only (sines, noise, simple filters; no samples). 22050 Hz mono, as the mod's generated sounds
# (SOUND.md 4, tools/sfxgen). It is assembled from the pieces a build would ship and schedule on the client:
# drone_loop   2 s seamless loop, played by a tickable sound whose pitch rises 1.0 -> 1.5 and volume 0.3 -> 0.9
# pulse_1..8   one file per pulse, each with one more layer; the client plays pulse k at second k-1
# swell        the last second's riser, ending on the hit
# strike       a PLACEHOLDER impact (in the game, the move's own hit sound: thunder for E1, a downburst for E2)
# break        the interrupted ending: a falling note and glass-like grains
import math
import os
import subprocess
import sys
import wave

# numbers.py beside this script would shadow the standard library's numbers module, which numpy imports
sys.path[:] = [p for p in sys.path if os.path.abspath(p or ".") != os.path.dirname(os.path.abspath(__file__))]

import numpy as np  # noqa: E402

OUT = WORK = None    # set by main() from the arguments
SR = 22050
FFMPEG = "/usr/bin/ffmpeg"
rng = np.random.default_rng(20261210)


def t_axis(sec):
    return np.arange(int(round(sec * SR))) / SR


def env(t, attack, tau):
    a = np.clip(t / max(attack, 1e-4), 0, 1)
    return a * np.exp(-np.maximum(t - attack, 0) / tau)


def onepole_lp(x, fc):
    a = math.exp(-2 * math.pi * fc / SR)
    y = np.empty_like(x)
    s = 0.0
    for i in range(len(x)):  # short pieces only
        s = (1 - a) * x[i] + a * s
        y[i] = s
    return y


def band_noise(n, lo, hi, periodic=False):
    """Noise with energy between lo and hi Hz, made in the frequency domain (periodic over its length)."""
    spec = np.zeros(n // 2 + 1, complex)
    f = np.fft.rfftfreq(n, 1 / SR)
    m = (f >= lo) & (f <= hi)
    spec[m] = np.exp(2j * math.pi * rng.random(m.sum()))
    x = np.fft.irfft(spec, n)
    return x / (np.abs(x).max() + 1e-9)


def norm_peak(x, dbfs):
    return x / (np.abs(x).max() + 1e-9) * 10 ** (dbfs / 20)


# ---------------------------------------------------------------- pieces
def drone_loop():
    """2 s seamless: every partial completes whole cycles in 2 s (whole multiples of 0.5 Hz)."""
    t = t_axis(2.0)
    x = np.zeros_like(t)
    for n, amp in ((1, 1.0), (2, 0.55), (3, 0.35), (4, 0.22), (5, 0.12), (6, 0.08)):
        x += amp * np.sin(2 * math.pi * 55.0 * n * t + n)
        x += 0.4 * amp * np.sin(2 * math.pi * (55.0 + 1.0) * n * t + 2 * n)   # beats once a second, with the pulses
    x += 0.25 * band_noise(len(t), 180, 900, periodic=True)
    return norm_peak(x, -3)


def pulse(k):
    """Pulse k (1-8): base pitch rises a whole tone each second (330 Hz -> 740 Hz); layers 1..k."""
    f = 330.0 * 2 ** ((k - 1) * 2 / 12)
    t = t_axis(1.0)
    x = np.zeros_like(t)
    layers = []
    # 1 a glassy bell: fundamental, octave and an inharmonic partial
    layers.append(env(t, 0.004, 0.45) * (np.sin(2 * math.pi * f * t) + 0.3 * np.sin(2 * math.pi * 2 * f * t)
                                         + 0.15 * np.sin(2 * math.pi * 2.76 * f * t)))
    # 2 a fifth above
    layers.append(0.6 * env(t, 0.006, 0.35) * np.sin(2 * math.pi * 1.5 * f * t))
    # 3 a low thump that drops in pitch
    ph = 2 * math.pi * np.cumsum(45 + 40 * np.exp(-t / 0.05)) / SR
    layers.append(0.9 * env(t, 0.003, 0.12) * np.sin(ph))
    # 4 an octave shimmer with vibrato
    layers.append(0.45 * env(t, 0.01, 0.5) * np.sin(2 * math.pi * 2 * f * t + 0.6 * np.sin(2 * math.pi * 6 * t)))
    # 5 a bright tick of noise
    layers.append(0.5 * env(t, 0.001, 0.025) * band_noise(len(t), 2500, 6000))
    # 6 a low pluck an octave under
    layers.append(0.5 * env(t, 0.005, 0.3) * sum(np.sin(2 * math.pi * 0.5 * f * n * t) / n for n in (1, 2, 3, 4)))
    # 7 a metallic ring
    layers.append(0.3 * env(t, 0.002, 0.2) * np.sin(2 * math.pi * 3.01 * f * t) * np.sin(2 * math.pi * 1.07 * f * t))
    # 8 a gong-like low partial, beating
    layers.append(0.5 * env(t, 0.02, 0.8) * (np.sin(2 * math.pi * 0.75 * f * t) + np.sin(2 * math.pi * 0.7535 * f * t)))
    for i in range(k):
        x += layers[i]
    # level rises 1.5 dB a pulse by RMS over the first 0.4 s: -27 dBFS for the first, -16.5 for the eighth
    rms = np.sqrt(np.mean(x[: int(0.4 * SR)] ** 2))
    x = x / rms * 10 ** ((-27 + 1.5 * (k - 1)) / 20)
    assert np.abs(x).max() < 0.9, k
    return x, f


def swell():
    """The last second: a noise riser sweeping up and a glide up an octave, cut 40 ms before the hit."""
    t = t_axis(1.0)
    n = len(t)
    x = np.zeros(n)
    # noise riser: several short bands that move up
    seg = 10
    for i in range(seg):
        lo = 400 * (12 ** (i / seg))
        nb = band_noise(n, lo, lo * 1.6)
        w = np.exp(-((t - (i + 0.5) / seg) / (0.6 / seg)) ** 2)
        x += nb * w
    x *= (t / 1.0) ** 2
    f = 740 * 2 ** (t / 0.96)
    x += 0.6 * (t ** 1.5) * np.sin(2 * math.pi * np.cumsum(f) / SR + 2 * np.sin(2 * math.pi * 9 * t))
    x[t > 0.96] = 0
    x[(t > 0.93) & (t <= 0.96)] *= np.linspace(1, 0, ((t > 0.93) & (t <= 0.96)).sum())
    return norm_peak(x, -4)


def strike():
    """PLACEHOLDER impact for the preview."""
    t = t_axis(1.0)
    ph = 2 * math.pi * np.cumsum(38 + 72 * np.exp(-t / 0.08)) / SR
    x = env(t, 0.002, 0.5) * np.sin(ph)
    x += 0.8 * env(t, 0.001, 0.22) * onepole_lp(band_noise(len(t), 30, 4000), 900) * 3
    x += 0.5 * env(t, 0.0005, 0.008) * band_noise(len(t), 3000, 10000)
    return norm_peak(x, -1)


def break_(f_from):
    """Interrupted: a note falling 1.5 octaves from the last pulse's pitch, glass-like grains, then quiet."""
    t = t_axis(2.0)
    f = f_from * 2 ** (-1.5 * np.clip(t / 1.2, 0, 1) ** 0.8)
    ph = 2 * math.pi * np.cumsum(f) / SR
    x = env(t, 0.005, 0.6) * (np.sin(ph) + 0.35 * np.sin(2 * ph) + 0.12 * np.sin(3.01 * ph))
    for _ in range(12):
        t0 = rng.uniform(0, 0.35)
        g = t_axis(0.02)
        grain = np.sin(np.pi * g / 0.02) * band_noise(len(g), 3000, 7000) * rng.uniform(0.3, 0.8)
        i0 = int(t0 * SR)
        x[i0:i0 + len(grain)] += grain
    x *= np.clip((2.0 - t) / 0.3, 0, 1)
    return norm_peak(x, -6)


# ---------------------------------------------------------------- the client's schedule, rendered offline
def play_loop(loop, dur, rate, vol):
    """A looping piece at a time-varying rate (pitch) and volume, as a tickable sound changes them each tick."""
    t = t_axis(dur)
    r = np.clip(rate(t), 0.5, 2.0)  # the game clamps pitch to 0.5-2.0 (SoundEngine.calculatePitch)
    pos = np.cumsum(r)  # in samples of the loop
    n = len(loop)
    i0 = np.floor(pos).astype(int) % n
    fr = pos - np.floor(pos)
    y = loop[i0] * (1 - fr) + loop[(i0 + 1) % n] * fr
    return y * vol(t)


def at_pitch(x, p):
    """Play a piece at pitch p (a playback rate, as the game's pitch: clamped 0.5-2.0)."""
    p = min(max(p, 0.5), 2.0)
    n = int(len(x) / p)
    src = np.arange(n) * p
    return np.interp(src, np.arange(len(x)), x)


def add(buf, x, t0):
    i0 = int(round(t0 * SR))
    if i0 >= len(buf):
        return
    n = min(len(x), len(buf) - i0)
    buf[i0:i0 + n] += x[:n]


def schedule(pieces, T=8.0, t_int=None, total=None):
    """Render what the client plays for a wind-up of T seconds to the first hit (pulse per whole second, counted back
    from the hit) and, if t_int is set, an interrupt at t_int."""
    N = int(math.ceil(T - 1e-9))
    total = total or (T + 1.0 if t_int is None else t_int + 2.0)
    buf = np.zeros(int(round(total * SR)))
    end = T if t_int is None else t_int
    drone = play_loop(pieces["drone"], end,
                      rate=lambda t: 1.0 + 0.5 * np.clip(t / T, 0, 1),
                      vol=lambda t: (0.3 + 0.6 * np.clip(t / T, 0, 1)) * 0.5)
    drone[-int(0.02 * SR):] *= np.linspace(1, 0, int(0.02 * SR))
    add(buf, drone, 0)
    last_f = None
    for k in range(1, N + 1):
        tk = max(0.0, T - (N - k + 1))
        if tk >= end:
            break
        j = 8 - (N - k)  # the last pulse is always pulse_8: a longer wind-up starts with quieter ones
        if j >= 1:
            x, f = pieces["pulse"][j]
            add(buf, x, tk)
        else:
            x, f = pieces["pulse"][1]
            p = 2 ** ((j - 1) * 2 / 12)
            add(buf, at_pitch(x, p) * 10 ** ((j - 1) * 1.7 / 20), tk)
            f = f * p
        last_f = f
    if t_int is None:
        add(buf, pieces["swell"], T - 1.0)
        add(buf, pieces["strike"], T)
    else:
        # the drone's pitch falls and it fades over 0.4 s (the tickable sound's own stop), then the break
        tail = play_loop(pieces["drone"], 0.4, rate=lambda t: 1.0 + 0.5 * t_int / T - 0.9 * (t / 0.4),
                         vol=lambda t: (0.3 + 0.6 * t_int / T) * 0.5 * (1 - t / 0.4))
        add(buf, tail, t_int)
        add(buf, break_(last_f or 330.0), t_int)
    peak = np.abs(buf).max()
    if peak > 0.98:
        buf *= 0.98 / peak
    return buf


def write_wav(path, x):
    x16 = (np.clip(x, -1, 1) * 32767).astype("<i2")
    with wave.open(path, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(x16.tobytes())


def encode_ogg(wav, ogg):
    """The flags of tools/sfxgen/codec.py encode_ogg (libvorbis q 2, bitexact)."""
    subprocess.run([FFMPEG, "-y", "-loglevel", "error", "-threads", "1", "-i", wav, "-map_metadata", "-1",
                    "-c:a", "libvorbis", "-q:a", "2", "-fflags", "+bitexact", "-flags:a", "+bitexact", ogg], check=True)


def measure(x, name, f=None):
    pk = 20 * math.log10(np.abs(x).max() + 1e-12)
    rms = 20 * math.log10(np.sqrt(np.mean(x[: int(0.4 * SR)] ** 2)) + 1e-12)
    spec = np.abs(np.fft.rfft(x[: int(0.25 * SR)] * np.hanning(int(0.25 * SR))))
    fr = np.fft.rfftfreq(int(0.25 * SR), 1 / SR)
    m = fr > 250
    fpk = fr[m][np.argmax(spec[m])]
    return f"{name:10s} peak {pk:6.1f} dBFS  rms(first 0.4 s) {rms:6.1f} dBFS  strongest partial above 250 Hz {fpk:6.0f} Hz" \
        + (f"  base {f:5.0f} Hz" if f else "")


def spectrogram(path, clips):
    """Log-frequency spectrogram sheet (60 Hz - 8 kHz) of the given clips, labelled as a sketch. Optional: needs Pillow
    (the sound itself needs only numpy and wave)."""
    try:
        from PIL import Image, ImageDraw, ImageFont
    except ImportError:
        return
    f = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 13)
    rows = []
    for name, x in clips:
        n, hop = 1024, 256
        w = np.hanning(n)
        frames = [np.abs(np.fft.rfft(x[i:i + n] * w)) for i in range(0, len(x) - n, hop)]
        S = 20 * np.log10(np.array(frames).T + 1e-6)
        fr = np.fft.rfftfreq(n, 1 / SR)
        H = 180
        logf = np.geomspace(60, 8000, H)
        idx = np.searchsorted(fr, logf).clip(0, len(fr) - 1)
        img = S[idx][::-1]
        img = np.clip((img - img.max() + 70) / 70, 0, 1)
        px_per_s = 90
        im = Image.fromarray((img * 255).astype(np.uint8)).resize((int(len(x) / SR * px_per_s), H))
        rows.append((name, im))
    W = max(im.width for _, im in rows) + 70
    out = Image.new("RGB", (W, sum(im.height + 34 for _, im in rows) + 40), (22, 22, 28))
    d = ImageDraw.Draw(out)
    y = 6
    for name, im in rows:
        d.text((70, y), name, fill=(240, 240, 240), font=f)
        out.paste(Image.merge("RGB", (im, im.point(lambda v: int(v * 0.8)), im.point(lambda v: int(v * 0.5)))), (70, y + 18))
        for s in range(int(im.width / 90) + 1):
            d.line([(70 + s * 90, y + 18 + im.height), (70 + s * 90, y + 22 + im.height)], fill=(200, 200, 200))
            d.text((66 + s * 90, y + 20 + im.height), f"{s}", fill=(200, 200, 200), font=f)
        for hz in (100, 1000, 8000):
            yy = y + 18 + int((1 - math.log(hz / 60) / math.log(8000 / 60)) * (im.height - 1))
            d.text((4, yy - 7), f"{hz} Hz", fill=(200, 200, 200), font=f)
        y += im.height + 34
    d.rectangle([2, out.height - 24, 240, out.height - 4], fill=(0, 0, 0))
    d.text((6, out.height - 22), "sketch, not the in-game effect", fill=(255, 255, 255), font=f)
    out.save(path)


def main():
    global OUT, WORK
    if len(sys.argv) < 3:
        sys.exit("usage: python3 -I warning_sound.py OUT_DIR WORK_DIR")
    OUT, WORK = os.path.abspath(sys.argv[1]), os.path.abspath(sys.argv[2])
    os.makedirs(OUT, exist_ok=True)
    os.makedirs(WORK, exist_ok=True)
    pieces = {"drone": drone_loop(), "pulse": {k: pulse(k) for k in range(1, 9)}, "swell": swell(),
              "strike": strike()}
    pieces["break"] = break_(pieces["pulse"][5][1])
    lines = []
    sd = os.path.join(WORK, "sound_pieces")
    os.makedirs(sd, exist_ok=True)
    sizes = {}
    for name, x in [("drone_loop", pieces["drone"])] + [(f"pulse_{k}", pieces["pulse"][k][0]) for k in range(1, 9)] + \
            [("swell", pieces["swell"]), ("strike", pieces["strike"]), ("break", pieces["break"])]:
        w = os.path.join(sd, name + ".wav")
        write_wav(w, x)
        o = os.path.join(sd, name + ".ogg")
        encode_ogg(w, o)
        sizes[name] = os.path.getsize(o)
        f = pieces["pulse"][int(name[-1])][1] if name.startswith("pulse") else None
        lines.append(measure(x, name, f) + f"  ogg {sizes[name]} bytes")
    full = schedule(pieces, T=8.0)
    inter = schedule(pieces, T=8.0, t_int=5.0)
    longer = schedule(pieces, T=10.0)
    write_wav(os.path.join(OUT, "warning_full.wav"), full)
    write_wav(os.path.join(OUT, "warning_interrupted.wav"), inter)
    write_wav(os.path.join(WORK, "warning_break_2s.wav"), pieces["break"])
    write_wav(os.path.join(WORK, "warning_T10.wav"), longer)
    spectrogram(os.path.join(OUT, "warning_spectrogram.png"),
                [("full: drone + pulses 1-8 at 0-7 s, swell, strike (placeholder) at 8 s; seconds below", full),
                 ("interrupted at 5 s: pulses 1-5, then the drone falls and the break plays", inter)])
    # per-second level of the full sound
    sec = []
    for s in range(9):
        seg = full[s * SR:(s + 1) * SR]
        sec.append(20 * math.log10(np.sqrt(np.mean(seg ** 2)) + 1e-12))
    with open(os.path.join(OUT, "sound_measure.txt"), "w") as fo:
        fo.write("pieces (22050 Hz mono; ogg = libvorbis q 2 with sfxgen's flags)\n")
        fo.write("\n".join(lines) + "\n")
        fo.write(f"total ogg for the set: {sum(sizes.values())} bytes in {len(sizes)} files "
                 f"(strike excluded: {sum(v for k, v in sizes.items() if k != 'strike')} bytes in {len(sizes) - 1})\n")
        fo.write("warning_full.wav per-second RMS (dBFS), seconds 1-9: " + ", ".join(f"{v:.1f}" for v in sec) + "\n")
    print(open(os.path.join(OUT, "sound_measure.txt")).read())
    # MP4: the GIF's frames (full 100 + interrupted 70 at 10 fps) with full + 1 s silence + interrupted
    frames = os.path.join(WORK, "frames")
    if os.path.isdir(frames) and len(os.listdir(frames)) >= 170:
        audio = np.concatenate([full, np.zeros(int((10.0 - len(full) / SR) * SR)), inter])
        aw = os.path.join(WORK, "mp4_audio.wav")
        write_wav(aw, audio)
        mp4 = os.path.join(OUT, "circle_preview.mp4")
        subprocess.run([FFMPEG, "-y", "-loglevel", "error", "-threads", "1", "-framerate", "10", "-i",
                        os.path.join(frames, "f%03d.png"), "-i", aw, "-c:v", "libx264", "-preset", "medium",
                        "-crf", "26", "-pix_fmt", "yuv420p", "-c:a", "aac", "-b:a", "64k", "-shortest",
                        "-movflags", "+faststart", mp4], check=True)
        print(f"{mp4}: {os.path.getsize(mp4)} bytes")


if __name__ == "__main__":
    main()
