"""Voces nuevas: Errante, Escupidor, Chillón y Acechador (+ escupitajo y chillido). Mismo sintetizador que sounds.py."""
import sys
src = open(__file__.replace("sounds2.py", "sounds.py")).read()
exec(src[:src.index("# ---------- Corredor")])
rng = np.random.default_rng(23)

def reverb(x, wet=0.35):
    """Cola de eco de cueva: suena lejano y da escalofríos."""
    out = np.concatenate([x, np.zeros(int(SR * 1.2))])
    for d, g in ((0.047, 0.5), (0.083, 0.42), (0.131, 0.33), (0.197, 0.25), (0.29, 0.18), (0.41, 0.12)):
        k = int(SR * d)
        out[k:k + len(x)] += lowpass(x, 3) * g * wet * 2
    return out

# ---------- Errante: gemido grave y húmedo con chasquidos de mandíbula
def walker_ambient(seed):
    d = 1.6 + 0.3 * seed
    x = fm_voice(d, lambda u: 85 + 30 * np.sin(u * np.pi) + 10 * np.sin(u * 17), rough=1.1, breath=0.35, formant_k=11)
    x = distort(x * env(len(x), 0.2, 0.6), 3)
    x[:len(x)] += 0.5 * clicks_(d, 5)
    return reverb(x, 0.3)
def clicks_(dur, rate):
    n = int(SR * dur); x = np.zeros(n)
    for _ in range(int(dur * rate)):
        s = rng.integers(0, n - 900); m = 800; tt = np.arange(m) / SR
        x[s:s+m] += bandnoise(m, 1, 4) * np.exp(-tt * 250)
    return x
def walker_hurt():
    x = fm_voice(0.4, lambda u: 140 - 50 * u, rough=1.4, breath=0.4, formant_k=8); return distort(x * env(len(x), 0.01, 0.2), 4)
def walker_death():
    x = fm_voice(1.6, lambda u: 110 * (1 - 0.6 * u), rough=1.5, breath=0.5, formant_k=12) * env(int(SR * 1.6), 0.02, 0.9)
    return reverb(distort(x, 3), 0.25)

# ---------- Escupidor: gorgoteo de bilis, arcadas y escupitajo
def gurgle(dur, rate):
    n = int(SR * dur); x = np.zeros(n)
    for _ in range(int(dur * rate)):
        s = rng.integers(0, n - 5000); f0 = rng.uniform(90, 300); m = int(SR * rng.uniform(0.04, 0.1)); tt = np.arange(m) / SR
        x[s:s+m] += np.sin(2 * np.pi * (f0 + f0 * 4 * tt) * tt) * np.exp(-tt * 30)
    return x
def spitter_ambient(seed):
    d = 1.5
    retch = fm_voice(0.6, lambda u: 160 + 120 * np.sin(u * 3 * np.pi), rough=2.0, breath=0.8, formant_k=6) * env(int(SR * 0.6), 0.02, 0.2)
    x = gurgle(d, 30 + 8 * seed)
    s = int(SR * (0.3 + 0.3 * seed)); x[s:s + len(retch)] += distort(retch, 4) * 0.9
    return reverb(x, 0.25)
def spitter_hurt():
    return gurgle(0.4, 50) + 0.7 * distort(fm_voice(0.4, lambda u: 260 - 90 * u, rough=1.8, breath=0.6, formant_k=5), 3) * env(int(SR * 0.4), 0.01, 0.2)
def spitter_death():
    n = int(SR * 1.4)
    return gurgle(1.4, 45) + 0.8 * distort(fm_voice(1.4, lambda u: 220 * (1 - 0.6 * u), rough=2, breath=0.8, formant_k=6), 3) * env(n, 0.02, 0.8)
def spitter_spit():
    n = int(SR * 0.45); tt = np.arange(n) / SR
    hock = fm_voice(0.25, lambda u: 300 - 150 * u, rough=2.0, breath=1.0, formant_k=3) * env(int(SR * 0.25), 0.01, 0.1)
    splat = bandnoise(n, 1, 8) * np.exp(-tt * 14)
    out = splat * 0.9; out[:len(hock)] += distort(hock, 3) * 0.8
    return out

# ---------- Chillón: sollozo susurrado y chillido desgarrador
def screamer_ambient(seed):
    d = 1.8
    sob = np.concatenate([fm_voice(0.28, lambda u: 420 + 120 * np.sin(u * np.pi), rough=0.8, breath=1.2, formant_k=3) * env(int(SR * 0.28), 0.03, 0.15)
                          for _ in range(3 + seed)])
    whisper = bandnoise(len(sob), 1, 2) * 0.4 * env(len(sob), 0.2, 0.3)
    return reverb(sob * 0.8 + whisper, 0.45)
def screamer_hurt():
    x = fm_voice(0.3, lambda u: 1600 - 500 * u, rough=1.0, breath=0.5, formant_k=2); return distort(x * env(len(x), 0.005, 0.15), 3)
def screamer_death():
    d = 1.6; n = int(SR * d)
    x = fm_voice(d, lambda u: 1500 * (1 - u) ** 1.5 + 180, rough=1.2, breath=0.6, formant_k=2) * env(n, 0.01, 0.9)
    return reverb(distort(x, 2.5), 0.4)
def screamer_scream():
    d = 2.2; n = int(SR * d)
    a = fm_voice(d, lambda u: 1100 + 500 * np.sin(u * np.pi) + 90 * np.sin(u * 2 * np.pi * 9), rough=1.4, breath=0.6, formant_k=2)
    b = fm_voice(d, lambda u: 1100 * 1.07 + 480 * np.sin(u * np.pi), rough=1.4, breath=0.4, formant_k=2)
    c = fm_voice(d, lambda u: 2300 + 600 * np.sin(u * np.pi * 1.5), rough=1.0, breath=0.3, formant_k=1)
    x = (a + 0.8 * b + 0.4 * c) * env(n, 0.06, 0.8)
    return reverb(distort(x, 3.5), 0.5)

# ---------- Acechador: chasquidos rápidos de garganta, siseo y gruñido bajo
def stalker_ambient(seed):
    d = 1.4; n = int(SR * d)
    clk = clicks_(d, 30 + 10 * seed) * 1.3
    hiss = bandnoise(n, 1, 3) * env(n, 0.4, 0.4) * 0.3
    growl = distort(fm_voice(d, lambda u: 60 + 10 * np.sin(u * 13), rough=1.5, breath=0.3, formant_k=16), 3) * env(n, 0.3, 0.5) * 0.6
    return reverb(clk + hiss + growl, 0.25)
def stalker_hurt():
    return clicks_(0.3, 60) + 0.8 * distort(fm_voice(0.3, lambda u: 500 - 200 * u, rough=1.6, breath=0.8, formant_k=3), 4) * env(int(SR * 0.3), 0.005, 0.15)
def stalker_death():
    n = int(SR * 1.3)
    return clicks_(1.3, 35) + 0.8 * distort(fm_voice(1.3, lambda u: 400 * (1 - 0.7 * u), rough=1.8, breath=0.8, formant_k=4), 3) * env(n, 0.02, 0.8)

for name, fns in {
    "walker": (walker_ambient, walker_hurt, walker_death),
    "spitter": (spitter_ambient, spitter_hurt, spitter_death),
    "screamer": (screamer_ambient, screamer_hurt, screamer_death),
    "stalker": (stalker_ambient, stalker_hurt, stalker_death),
}.items():
    a, h, dd = fns
    save(f"{name}_ambient1", a(0)); save(f"{name}_ambient2", a(1))
    save(f"{name}_hurt", h()); save(f"{name}_death", dd())
save("spitter_spit", spitter_spit())
save("screamer_scream", screamer_scream())
print("ok")
