"""Materiales procedurales en 3D: piel, carne, hueso, ropa, moho... y calcomanías de cara."""
import numpy as np
from engine import fbm, ridge, vnoise


def C(h):
    h = h.lstrip('#')
    return np.array([int(h[i:i + 2], 16) / 255 for i in (0, 2, 4)])


def sstep(a, b, x):
    t = np.clip((x - a) / (b - a), 0, 1)
    return t * t * (3 - 2 * t)


def mix(a, b, t):
    t = np.asarray(t)
    if t.ndim == 1:
        t = t[:, None]
    return a * (1 - t) + b * t


def ones(P):
    return np.ones(len(P))


def zeros(P):
    return np.zeros(len(P))


def grime(P, col, seed=0, ground=24.0):
    """Suciedad y sangre seca hacia los pies."""
    g = sstep(ground - 7, ground, P[:, 1]) * (0.6 + 0.4 * fbm(P, 0.5, 2, seed + 101))
    return mix(col, C('#2a2119'), np.clip(g, 0, 0.75))


def skin(base, blot1, blot2, vein, seed=0, veins=0.55, rough=1.0):
    base, blot1, blot2, vein = C(base), C(blot1), C(blot2), C(vein)

    def f(P, N, ctx):
        n1 = fbm(P, 0.16, 4, seed)
        n2 = fbm(P, 0.7, 2, seed + 5)
        col = base[None] * (1 + 0.12 * n1 + 0.05 * n2 * rough)[:, None]
        col = mix(col, blot1[None], 0.75 * sstep(0.18, 0.5, fbm(P, 0.11, 3, seed + 11)))
        col = mix(col, blot2[None], 0.6 * sstep(0.25, 0.55, fbm(P, 0.14, 3, seed + 23)))
        v = 1 - sstep(0.0, 0.05, ridge(P, 0.28, seed + 31))
        v *= sstep(-0.1, 0.3, fbm(P, 0.09, 2, seed + 41))
        col = mix(col, vein[None], veins * v)
        col = grime(P, col, seed)
        return col, ones(P), zeros(P)
    return f


def cloth(base, dark, seed=0, tear=0.35, under=None, stains=0.6):
    base, dark = C(base), C(dark)

    def f(P, N, ctx):
        n = fbm(P, 0.25, 3, seed)
        weave = 0.04 * np.sin(P[:, 0] * 9 + P[:, 2] * 9) * np.sin(P[:, 1] * 9)
        col = base[None] * (1 + 0.15 * n + weave)[:, None]
        st = sstep(0.15, 0.5, fbm(P, 0.18, 3, seed + 7)) * stains
        col = mix(col, dark[None], st)
        blood = sstep(0.35, 0.6, fbm(P, 0.22, 3, seed + 13))
        col = mix(col, C('#3d0b0a')[None], 0.8 * blood)
        col = grime(P, col, seed)
        alpha = ones(P)
        if under is not None:
            hole = fbm(P, 0.2, 3, seed + 19) > (1 - tear)
            if hole.any():
                ucol, _, _ = under(P[hole], N[hole], ctx)
                col[hole] = ucol
            edge = (fbm(P, 0.2, 3, seed + 19) > (1 - tear - 0.06)) & ~hole
            col[edge] = col[edge] * 0.55
        return col, alpha, zeros(P)
    return f


def flesh(seed=0, base='#7a1c1a'):
    b = C(base)

    def f(P, N, ctx):
        fib = 0.5 + 0.5 * np.sin(P[:, 1] * 5 + fbm(P, 0.8, 2, seed) * 4)
        col = b[None] * (0.7 + 0.45 * fib)[:, None]
        col = mix(col, C('#c0605a')[None], 0.35 * sstep(0.3, 0.6, fbm(P, 0.6, 2, seed + 3)))
        col = mix(col, C('#2a0505')[None], 0.5 * sstep(0.2, 0.6, fbm(P, 0.3, 2, seed + 9)))
        return col, ones(P), zeros(P)
    return f


def bone(seed=0, base='#d8cfb2'):
    b = C(base)

    def f(P, N, ctx):
        n = fbm(P, 0.9, 3, seed)
        col = b[None] * (0.9 + 0.12 * n)[:, None]
        col = mix(col, C('#8a7a55')[None], 0.5 * sstep(0.2, 0.6, fbm(P, 0.5, 2, seed + 4)))
        col = mix(col, C('#5a1410')[None], 0.6 * sstep(0.35, 0.7, fbm(P, 0.4, 2, seed + 8)))
        return col, ones(P), zeros(P)
    return f


def mold(seed=0, base='#a59f8e'):
    b = C(base)

    def f(P, N, ctx):
        r = ridge(P, 0.6, seed)
        plates = sstep(0.02, 0.15, r)
        col = b[None] * (0.55 + 0.5 * plates)[:, None]
        col = mix(col, C('#e2dccb')[None], 0.5 * sstep(0.35, 0.6, fbm(P, 1.2, 2, seed + 2)))
        col = mix(col, C('#3a3530')[None], 0.7 * (1 - sstep(0.0, 0.04, r)))
        return col, ones(P), zeros(P)
    return f


def solid(hexcol, var=0.08, seed=0, emis=0.0):
    b = C(hexcol)

    def f(P, N, ctx):
        col = b[None] * (1 + var * fbm(P, 0.8, 2, seed))[:, None]
        return col, ones(P), np.full(len(P), emis)
    return f


def guts(seed=0):
    def f(P, N, ctx):
        seg = 0.5 + 0.5 * np.sin((P[:, 0] + P[:, 1] + P[:, 2]) * 2.2)
        col = mix(C('#7b2a3a')[None], C('#c86a78')[None], 0.5 * seg)
        col = mix(col, C('#3a0a14')[None], 0.5 * sstep(0.2, 0.6, fbm(P, 0.7, 2, seed)))
        return col, ones(P), zeros(P)
    return f


def membrane(seed=0, base='#3f2f47'):
    b = C(base)

    def f(P, N, ctx):
        col = b[None] * (0.85 + 0.25 * fbm(P, 0.2, 3, seed))[:, None]
        v = 1 - sstep(0.0, 0.05, ridge(P, 0.25, seed + 4))
        col = mix(col, C('#8a2f55')[None], 0.8 * v)
        alpha = ones(P)
        holes = fbm(P, 0.3, 3, seed + 9) > 0.42
        alpha[holes] = 0
        return col, alpha, zeros(P)
    return f


def pus(seed=0):
    def f(P, N, ctx):
        n = fbm(P, 1.0, 2, seed)
        col = mix(C('#b39a2a')[None], C('#f0e07a')[None], 0.5 + 0.5 * n)
        return col, ones(P), np.where(n > 0.35, 0.0, 0.0)
    return f


# ------------------------------------------------------------------ calcomanías (en coordenadas de cara s,t ∈ [0,1])
def ellipse(s, t, cs, ct, rs, rt):
    return ((s - cs) / rs) ** 2 + ((t - ct) / rt) ** 2


def eyes(spec, socket='#0d0707', lid='#3a1a1a'):
    """spec: lista de (cs, ct, rs, rt, color_iris o None, brillo)."""
    sock, lidc = C(socket), C(lid)

    def f(s, t, rgb, alpha, emis, ctx):
        rgb = rgb.copy(); emis = emis.copy()
        for (cs, ct, rs, rt, iris, glow) in spec:
            e = ellipse(s, t, cs, ct, rs * 1.45, rt * 1.6)
            rgb[e < 1] = mix(rgb[e < 1], lidc[None], 0.6)
            e2 = ellipse(s, t, cs, ct, rs, rt)
            rgb[e2 < 1] = sock
            if iris is not None:
                e3 = ellipse(s, t, cs, ct + rt * 0.1, rs * 0.55, rt * 0.6)
                m = e3 < 1
                rgb[m] = C(iris)
                emis[m] = glow
                core = ellipse(s, t, cs, ct + rt * 0.1, rs * 0.22, rt * 0.3) < 1
                rgb[core] = np.minimum(1, C(iris) * 0.4 + 0.7)
        return rgb, alpha, emis
    return f


def mouth(s0, s1, t0, t1, teeth='#d9cfae', gap='#120606', seed=0, gums='#5a1515', lower=True):
    def f(s, t, rgb, alpha, emis, ctx):
        rgb = rgb.copy()
        m = (s >= s0) & (s <= s1) & (t >= t0) & (t <= t1)
        rgb[m] = C(gap)
        # dientes irregulares arriba (y abajo)
        n = max(3, int((s1 - s0) * ctx['pw'] / 2.2))
        rng = np.random.default_rng(seed)
        lens = rng.uniform(0.25, 0.6, n)
        miss = rng.random(n) < 0.2
        for i in range(n):
            a = s0 + (s1 - s0) * i / n
            b = s0 + (s1 - s0) * (i + 0.8) / n
            if miss[i]:
                continue
            col = C(teeth) * rng.uniform(0.7, 1.05)
            mt = (s >= a) & (s < b) & (t >= t0) & (t < t0 + (t1 - t0) * lens[i])
            rgb[mt] = col
            if lower:
                mb = (s >= a) & (s < b) & (t > t1 - (t1 - t0) * lens[(i + 2) % n] * 0.8) & (t <= t1)
                rgb[mb] = col * 0.9
        g = (s >= s0) & (s <= s1) & (np.abs(t - t0) < 0.03)
        rgb[g] = C(gums)
        return rgb, alpha, emis
    return f


def nose_hole(cs, ct, r=0.06):
    def f(s, t, rgb, alpha, emis, ctx):
        rgb = rgb.copy()
        for dx in (-r * 0.8, r * 0.8):
            m = ellipse(s, t, cs + dx, ct, r * 0.6, r * 1.1) < 1
            rgb[m] = C('#140808')
        return rgb, alpha, emis
    return f


def paint_rect(s0, s1, t0, t1, hexcol, emis_v=0.0):
    def f(s, t, rgb, alpha, emis, ctx):
        rgb = rgb.copy(); emis = emis.copy()
        m = (s >= s0) & (s <= s1) & (t >= t0) & (t <= t1)
        rgb[m] = C(hexcol)
        emis[m] = emis_v
        return rgb, alpha, emis
    return f


def nails(frac=0.25, col='#2a2420'):
    """Uñas/garras oscuras en el extremo de los dedos (t alto en caras laterales, todo en 'bottom')."""
    def f(s, t, rgb, alpha, emis, ctx):
        rgb = rgb.copy()
        if ctx['face'] == 'bottom':
            rgb[:] = C(col)
        elif ctx['face'] != 'top':
            m = t > 1 - frac
            rgb[m] = C(col) * (0.8 + 0.4 * (1 - t[m]))[:, None]
        return rgb, alpha, emis
    return f


def pustule(seed=0):
    """Pústula tensa y brillante: centro amarillo que brilla débilmente de noche, borde rojizo."""
    def f(P, N, ctx):
        s, t = ctx['s'], ctx['t']
        r = np.sqrt((s - 0.5) ** 2 + (t - 0.5) ** 2) * 2
        col = mix(C('#f2e06a')[None], C('#9a7a2a')[None], np.clip(r, 0, 1))
        col = mix(col, C('#7a2a22')[None], sstep(0.75, 1.0, r))
        hl = ((s - 0.35) ** 2 + (t - 0.32) ** 2) < 0.012
        col[hl] = C('#fffbe0')
        emis = np.where(r < 0.6, 0.55, 0.0)
        return col, ones(P), emis
    return f
