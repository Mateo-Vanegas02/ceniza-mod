"""Sintetiza sonidos originales para cada división (mono, 44.1 kHz) y los codifica a OGG."""
import numpy as np, subprocess, os, sys, wave
SR = 44100
OUT = sys.argv[1]; os.makedirs(OUT, exist_ok=True)
rng = np.random.default_rng(7)

def t(d): return np.arange(int(SR * d)) / SR
def env(n, a=0.02, r=0.3):
    e = np.ones(n); A = int(SR * a); R = int(SR * r)
    if A: e[:A] = np.linspace(0, 1, A)
    if R: e[-R:] *= np.linspace(1, 0, R)
    return e
def noise(n): return rng.standard_normal(n)
def lowpass(x, k):
    k = max(1, int(k)); return np.convolve(x, np.ones(k) / k, mode="same")
def bandnoise(n, lo_k, hi_k):  # ruido de banda aproximado
    x = noise(n); return lowpass(x, lo_k) - lowpass(x, hi_k)
def saw(phase): return 2 * (phase % 1.0) - 1
def fm_voice(dur, f0_curve, rough=0.3, breath=0.2, formant_k=6):
    n = int(SR * dur); f = f0_curve(np.linspace(0, 1, n))
    f = f * (1 + rough * 0.08 * lowpass(noise(n), 400))     # inestabilidad de tono
    ph = np.cumsum(f) / SR
    v = saw(ph) * (1 + rough * lowpass(noise(n), 30))         # voz rasposa
    v = lowpass(v, formant_k) + breath * lowpass(noise(n), 3)
    return v
def distort(x, g): return np.tanh(x * g) / np.tanh(g)
def norm(x, peak=0.85): return x / (np.max(np.abs(x)) + 1e-9) * peak
def save(name, x):
    x = norm(x); pcm = (x * 32767).astype(np.int16)
    w = f"/tmp/{name}.wav"
    with wave.open(w, "wb") as f:
        f.setnchannels(1); f.setsampwidth(2); f.setframerate(SR); f.writeframes(pcm.tobytes())
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", w, "-ac", "1", "-c:a", "libvorbis", "-q:a", "4", f"{OUT}/{name}.ogg"], check=True)

# ---------- Corredor: jadeos rápidos y chillidos agudos y rotos
def runner_ambient(seed):
    parts = []
    for i in range(5 + seed):  # jadeos
        n = int(SR * 0.11); b = bandnoise(n, 2, 12) * env(n, 0.01, 0.07) * (0.6 + 0.4 * rng.random())
        parts += [b, np.zeros(int(SR * 0.05))]
    scr = fm_voice(0.55, lambda u: 900 + 700 * np.sin(u * np.pi) + 250 * np.sin(u * 40), rough=1.2, breath=0.5, formant_k=3)
    scr *= env(len(scr), 0.02, 0.25)
    return np.concatenate(parts + [distort(scr, 3)])
def runner_hurt():
    x = fm_voice(0.3, lambda u: 1400 - 600 * u, rough=1.5, breath=0.6, formant_k=2); return distort(x * env(len(x), 0.005, 0.15), 4)
def runner_death():
    x = fm_voice(1.1, lambda u: 1200 * (1 - u) ** 1.5 + 150, rough=1.6, breath=0.7, formant_k=3)
    return distort(x * env(len(x), 0.01, 0.6), 3)

# ---------- Bruto: rugido grave y gutural con golpes de pecho
def brute_ambient(seed):
    x = fm_voice(1.3 + 0.2 * seed, lambda u: 55 + 25 * np.sin(u * np.pi) + 8 * np.sin(u * 23), rough=1.0, breath=0.25, formant_k=14)
    x = distort(x * env(len(x), 0.15, 0.5), 5)
    thump = np.zeros(len(x))
    for k in range(2):
        s = int(SR * (0.2 + 0.45 * k)); n = int(SR * 0.18); tt = np.arange(n) / SR
        thump[s:s+n] += np.sin(2 * np.pi * 45 * tt) * np.exp(-tt * 22) * 1.5
    return x + thump
def brute_hurt():
    x = fm_voice(0.45, lambda u: 90 - 30 * u, rough=1.2, breath=0.3, formant_k=10); return distort(x * env(len(x), 0.01, 0.25), 6)
def brute_death():
    x = fm_voice(2.0, lambda u: 70 * (1 - 0.6 * u), rough=1.4, breath=0.35, formant_k=16)
    return distort(x * env(len(x), 0.05, 1.2), 4)

# ---------- Hinchado: gorgoteos líquidos, burbujas y eructos
def bubbles(dur, rate):
    n = int(SR * dur); x = np.zeros(n)
    for _ in range(int(dur * rate)):
        s = rng.integers(0, n - 4000); f0 = rng.uniform(150, 600); m = int(SR * rng.uniform(0.03, 0.09)); tt = np.arange(m) / SR
        x[s:s+m] += np.sin(2 * np.pi * (f0 + f0 * 6 * tt) * tt) * np.exp(-tt * 40)
    return x
def bloater_ambient(seed):
    belch = fm_voice(0.7, lambda u: 75 + 20 * np.sin(u * 9), rough=1.8, breath=0.4, formant_k=18) * env(int(SR * 0.7), 0.05, 0.3)
    b = bubbles(1.4, 28 + 6 * seed)
    out = b.copy(); out[int(SR * 0.4):int(SR * 0.4) + len(belch)] += distort(belch, 3) * 0.8
    return out
def bloater_hurt():
    return bubbles(0.4, 50) + 0.6 * distort(fm_voice(0.4, lambda u: 120 - 40 * u, rough=1.5, formant_k=12), 3) * env(int(SR * 0.4), 0.01, 0.2)
def bloater_death():
    n = int(SR * 1.5); splat = lowpass(noise(n), 6) * np.exp(-np.arange(n) / SR * 5)
    return splat + 0.7 * bubbles(1.5, 40) + 0.5 * distort(fm_voice(1.5, lambda u: 90 * (1 - 0.5 * u), rough=2, formant_k=16), 3) * env(n, 0.02, 0.8)

# ---------- Reptante: chasquidos de hueso, rascado de uñas y siseo
def clicks(dur, rate, sharp=2):
    n = int(SR * dur); x = np.zeros(n)
    for _ in range(int(dur * rate)):
        s = rng.integers(0, n - 800); m = 600; tt = np.arange(m) / SR
        x[s:s+m] += bandnoise(m, 1, sharp * 2) * np.exp(-tt * 300) * rng.uniform(0.5, 1.2)
    return x
def crawler_ambient(seed):
    n = int(SR * 1.4); scrape = bandnoise(n, 2, 6) * (0.4 + 0.6 * (np.sin(np.arange(n) / SR * 2 * np.pi * (3 + seed)) > 0.2)) * 0.35
    hiss = bandnoise(n, 1, 3) * env(n, 0.3, 0.4) * 0.25
    return clicks(1.4, 18) + scrape + hiss
def crawler_hurt():
    return clicks(0.35, 40) + 0.8 * distort(fm_voice(0.35, lambda u: 300 - 100 * u, rough=1.6, breath=0.8, formant_k=4), 3) * env(int(SR * 0.35), 0.005, 0.2)
def crawler_death():
    n = int(SR * 1.2); crack = clicks(1.2, 25)
    gasp = fm_voice(1.2, lambda u: 260 * (1 - 0.7 * u), rough=1.8, breath=1.0, formant_k=4) * env(n, 0.02, 0.8)
    return crack + 0.7 * gasp

# ---------- Alado: aullido espectral agudo con aleteo de membranas
def flutter(dur, rate):
    n = int(SR * dur); am = (np.sin(2 * np.pi * rate * np.arange(n) / SR) > 0).astype(float)
    return lowpass(noise(n), 5) * lowpass(am, 200) * 0.5
def winged_ambient(seed):
    d = 1.4; n = int(SR * d)
    wail = fm_voice(d, lambda u: 650 + 300 * np.sin(u * np.pi) + 60 * np.sin(u * 2 * np.pi * (6 + seed)), rough=0.5, breath=0.3, formant_k=2)
    wail = wail + 0.5 * fm_voice(d, lambda u: 655 * 1.06 + 300 * np.sin(u * np.pi), rough=0.5, formant_k=2)  # disonancia
    return wail * env(n, 0.2, 0.5) * 0.8 + flutter(d, 7)
def winged_hurt():
    x = fm_voice(0.35, lambda u: 1800 - 900 * u, rough=0.8, breath=0.4, formant_k=2); return distort(x * env(len(x), 0.005, 0.2), 3) + flutter(0.35, 14)
def winged_death():
    d = 1.8; n = int(SR * d)
    x = fm_voice(d, lambda u: 1400 * (1 - u) ** 2 + 200, rough=1.0, breath=0.5, formant_k=2) * env(n, 0.01, 1.0)
    return distort(x, 2) + flutter(d, 10) * np.linspace(1, 0, n)

for name, fns in {
    "runner": (runner_ambient, runner_hurt, runner_death),
    "brute": (brute_ambient, brute_hurt, brute_death),
    "bloater": (bloater_ambient, bloater_hurt, bloater_death),
    "crawler": (crawler_ambient, crawler_hurt, crawler_death),
    "winged": (winged_ambient, winged_hurt, winged_death),
}.items():
    a, h, d = fns
    save(f"{name}_ambient1", a(0)); save(f"{name}_ambient2", a(1))
    save(f"{name}_hurt", h()); save(f"{name}_death", d())
print("ok")
