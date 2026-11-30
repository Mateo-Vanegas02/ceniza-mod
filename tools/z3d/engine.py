"""Motor de modelos de zombi: geometría con rotaciones, empaquetado UV automático,
texturas HD pintadas proceduralmente en 3D (oclusión ambiental horneada) y vista previa 3D.

Convenciones de Minecraft (ModelPart): unidades = 1/16 de bloque, Y hacia abajo,
suelo en y=24, la cara frontal mira a -Z. Rotación de pieza = Rz*Ry*Rx (JOML rotationZYX).
"""
import math
import numpy as np
from PIL import Image

S = 4  # texels por unidad (textura HD 4x)

# ------------------------------------------------------------------ geometría
def rot_matrix(rx, ry, rz):
    cx, sx = math.cos(rx), math.sin(rx)
    cy, sy = math.cos(ry), math.sin(ry)
    cz, sz = math.cos(rz), math.sin(rz)
    Rx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
    Ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    Rz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return Rz @ Ry @ Rx


class Cube:
    def __init__(self, part, x, y, z, w, h, d, mat, tag, **kw):
        q = lambda a: round(a * 4) / 4  # tamaños múltiplos de 1 texel HD para que la UV cuadre exacta
        self.part, self.x, self.y, self.z, self.w, self.h, self.d = part, x, y, z, q(w), q(h), q(d)
        self.mat, self.tag, self.kw = mat, tag, kw
        self.u = self.v = None

    @property
    def uv_size(self):  # en unidades, redondeado hacia arriba a 0.25 (1 texel)
        return (2 * self.d + 2 * self.w, self.d + self.h)

    def faces(self):
        """(nombre, origen local, eje x de textura, eje y de textura, normal local, rect en unidades (u,v,w,h))."""
        x0, y0, z0 = self.x, self.y, self.z
        x1, y1, z1 = x0 + self.w, y0 + self.h, z0 + self.d
        u, v, w, h, d = self.u, self.v, self.w, self.h, self.d
        return [
            ("top", (x0, y0, z1), (w, 0, 0), (0, 0, -d), (0, -1, 0), (u + d, v, w, d)),
            ("bottom", (x0, y1, z1), (w, 0, 0), (0, 0, -d), (0, 1, 0), (u + d + w, v, w, d)),
            ("right", (x0, y0, z1), (0, 0, -d), (0, h, 0), (-1, 0, 0), (u, v + d, d, h)),
            ("front", (x0, y0, z0), (w, 0, 0), (0, h, 0), (0, 0, -1), (u + d, v + d, w, h)),
            ("left", (x1, y0, z0), (0, 0, d), (0, h, 0), (1, 0, 0), (u + d + w, v + d, d, h)),
            ("back", (x1, y0, z1), (-w, 0, 0), (0, h, 0), (0, 0, 1), (u + 2 * d + w, v + d, w, h)),
        ]


class Part:
    def __init__(self, model, name, parent, pivot, rot):
        self.model, self.name, self.parent = model, name, parent
        self.pivot = tuple(float(a) for a in pivot)
        self.rot = tuple(float(a) for a in rot)  # grados
        self.cubes = []

    def box(self, x, y, z, w, h, d, mat, tag=None, **kw):
        c = Cube(self, x, y, z, w, h, d, mat, tag or self.name, **kw)
        self.cubes.append(c)
        self.model.cubes.append(c)
        return c

    def matrix(self):
        """Transformación 4x4 de la pieza en reposo (local -> espacio del modelo)."""
        R = rot_matrix(*[math.radians(a) for a in self.rot])
        M = np.eye(4)
        M[:3, :3] = R
        M[:3, 3] = self.pivot
        if self.parent and self.parent != "root":
            M = self.model.parts[self.parent].matrix() @ M
        return M


class Model:
    def __init__(self, name, humanoid, scale=1.0, tex_w=128):
        self.name, self.humanoid, self.scale, self.tex_w = name, humanoid, scale, tex_w
        self.parts = {}
        self.order = []
        self.cubes = []
        self.wounds = []
        self.bloods = []
        self.drips = []
        self.decals = []     # (tag, cara, función)
        self.tex_h = None

    def part(self, name, parent="root", pivot=(0, 0, 0), rot=(0, 0, 0)):
        p = Part(self, name, parent, pivot, rot)
        self.parts[name] = p
        self.order.append(name)
        return p

    def world(self, part, local):
        M = self.parts[part].matrix()
        return tuple(float(a) for a in (M[:3, :3] @ np.array(local, float) + M[:3, 3]))

    def _loc(self, center, part):
        if part is None:
            return center
        M = self.parts[part].matrix()
        return tuple(M[:3, :3] @ np.array(center, float) + M[:3, 3])

    def wound(self, center, radius, kind="flesh", stretch=(1, 1, 1), drip=True, part=None):
        center = self._loc(center, part)
        self.wounds.append((np.array(center, float), float(radius), kind, np.array(stretch, float), drip, len(self.wounds) * 31 + 7))

    def blood(self, center, radius, amount=0.9, part=None):
        center = self._loc(center, part)
        self.bloods.append((np.array(center, float), float(radius), amount, len(self.bloods) * 17 + 3))

    def decal(self, tag, face, fn):
        self.decals.append((tag, face, fn))

    # -------------------------------------------------------------- UV
    def pack(self):
        items = sorted(self.cubes, key=lambda c: (-math.ceil(c.uv_size[1]), -c.uv_size[0]))
        x = y = 0
        shelf_h = 0
        W = self.tex_w
        for c in items:
            w, h = math.ceil(c.uv_size[0]), math.ceil(c.uv_size[1])
            if x + w > W:
                x, y = 0, y + shelf_h
                shelf_h = 0
            c.u, c.v = x, y
            x += w
            shelf_h = max(shelf_h, h)
        total = y + shelf_h
        th = 32
        while th < total:
            th *= 2
        self.tex_h = th
        return W, th

    # -------------------------------------------------------------- cajas en espacio del modelo
    def obbs(self):
        out = []
        for c in self.cubes:
            M = c.part.matrix()
            R = M[:3, :3]
            local_c = np.array([c.x + c.w / 2, c.y + c.h / 2, c.z + c.d / 2])
            center = R @ local_c + M[:3, 3]
            half = np.array([max(c.w, 0.02) / 2, max(c.h, 0.02) / 2, max(c.d, 0.02) / 2])
            out.append((center, R, half, c))
        return out

    def ground(self, target=24.0):
        """Desplaza todas las piezas raíz para que el punto más bajo quede justo en el suelo."""
        delta = target - self.lowest_point()
        for p in self.parts.values():
            if p.parent == "root" and p.name != "hat":
                p.pivot = (p.pivot[0], p.pivot[1] + delta, p.pivot[2])
        self.wounds = [(c + np.array([0, delta, 0]), r, k, st, dr, sd) for (c, r, k, st, dr, sd) in self.wounds]
        self.bloods = [(c + np.array([0, delta, 0]), r, a, sd) for (c, r, a, sd) in self.bloods]
        return delta

    def top_point(self):
        hi = 1e9
        for c in self.cubes:
            M = c.part.matrix()
            for dx in (0, c.w):
                for dy in (0, c.h):
                    for dz in (0, c.d):
                        p = M[:3, :3] @ np.array([c.x + dx, c.y + dy, c.z + dz]) + M[:3, 3]
                        hi = min(hi, p[1])
        return hi

    def lowest_point(self):
        lo = -1e9
        for c in self.cubes:
            M = c.part.matrix()
            for dx in (0, c.w):
                for dy in (0, c.h):
                    for dz in (0, c.d):
                        p = M[:3, :3] @ np.array([c.x + dx, c.y + dy, c.z + dz]) + M[:3, 3]
                        lo = max(lo, p[1])
        return lo


# ------------------------------------------------------------------ ruido
def _hash(ix, iy, iz, seed):
    h = (ix * 374761393 + iy * 668265263 + iz * 2147483647 + seed * 1274126177) & 0xFFFFFFFF
    h = ((h ^ (h >> 13)) * 1274126177) & 0xFFFFFFFF
    return ((h ^ (h >> 16)) & 0xFFFF) / 65535.0


def vnoise(P, freq=1.0, seed=0):
    p = P * freq
    i = np.floor(p).astype(np.int64)
    f = p - i
    f = f * f * (3 - 2 * f)
    out = 0
    for dx in (0, 1):
        for dy in (0, 1):
            for dz in (0, 1):
                w = (f[:, 0] if dx else 1 - f[:, 0]) * (f[:, 1] if dy else 1 - f[:, 1]) * (f[:, 2] if dz else 1 - f[:, 2])
                out = out + w * _hash(i[:, 0] + dx, i[:, 1] + dy, i[:, 2] + dz, seed)
    return out * 2 - 1


def fbm(P, freq=0.3, oct=4, seed=0):
    t, a, s = 0, 1.0, 0
    for o in range(oct):
        t = t + a * vnoise(P, freq * (2 ** o), seed + o * 17)
        s += a
        a *= 0.5
    return t / s


def ridge(P, freq=0.3, seed=0):
    """0 en las 'venas' (cruces por cero del ruido), 1 lejos."""
    return np.abs(fbm(P, freq, 3, seed))


# ------------------------------------------------------------------ oclusión ambiental
def ambient_occlusion(points, normals, obbs, rays=28, max_d=5.0, seed=1):
    rng = np.random.default_rng(seed)
    n = len(points)
    occ = np.zeros(n)
    centers = np.array([o[0] for o in obbs])
    Rs = np.array([o[1] for o in obbs])
    halves = np.array([o[2] for o in obbs])
    # direcciones en hemisferio (coseno) alrededor de cada normal
    for r in range(rays):
        u1, u2 = rng.random(n), rng.random(n)
        rr = np.sqrt(u1)
        th = 2 * np.pi * u2
        lx, ly, lz = rr * np.cos(th), rr * np.sin(th), np.sqrt(1 - u1)
        # base ortonormal
        a = np.where(np.abs(normals[:, 0:1]) < 0.9, np.array([[1, 0, 0]]), np.array([[0, 1, 0]]))
        t1 = np.cross(normals, a)
        t1 /= np.linalg.norm(t1, axis=1, keepdims=True)
        t2 = np.cross(normals, t1)
        dirs = t1 * lx[:, None] + t2 * ly[:, None] + normals * lz[:, None]
        orig = points + normals * 0.03
        tmin_all = np.full(n, np.inf)
        for b in range(len(obbs)):
            R = Rs[b]
            o = (orig - centers[b]) @ R   # a coordenadas locales de la caja
            dd = dirs @ R
            with np.errstate(divide="ignore", invalid="ignore"):
                inv = 1.0 / np.where(np.abs(dd) < 1e-9, 1e-9, dd)
                t1s = (-halves[b] - o) * inv
                t2s = (halves[b] - o) * inv
            tn = np.max(np.minimum(t1s, t2s), axis=1)
            tf = np.min(np.maximum(t1s, t2s), axis=1)
            hit = (tf >= np.maximum(tn, 0)) & (tn < max_d)
            tn = np.where(tn < 0, 0, tn)
            tmin_all = np.where(hit & (tn < tmin_all), tn, tmin_all)
        hitd = tmin_all
        w = np.where(np.isfinite(hitd), 1.0 - np.clip(hitd / max_d, 0, 1) ** 0.7, 0.0)
        occ += w
    return occ / rays


# ------------------------------------------------------------------ pintado
def texel_samples(model):
    """Para cada cara de cada cubo: posiciones/normales en espacio del modelo de cada texel."""
    recs = []
    for c in model.cubes:
        M = c.part.matrix()
        R, T = M[:3, :3], M[:3, 3]
        for (fname, org, ex, ey, nl, rect) in c.faces():
            u, v, fw, fh = rect
            pw, ph = int(round(fw * S)), int(round(fh * S))
            if pw <= 0 or ph <= 0:
                continue
            ii, jj = np.meshgrid(np.arange(pw), np.arange(ph))
            s = (ii.ravel() + 0.5) / pw
            t = (jj.ravel() + 0.5) / ph
            local = np.array(org)[None] + s[:, None] * np.array(ex)[None] + t[:, None] * np.array(ey)[None]
            P = local @ R.T + T
            N = np.tile(R @ np.array(nl, float), (len(s), 1))
            px = (int(round(u * S)) + ii.ravel(), int(round(v * S)) + jj.ravel())
            Ts = R @ np.array(ex, float); Ts /= max(1e-9, np.linalg.norm(Ts))
            Tt = R @ np.array(ey, float); Tt /= max(1e-9, np.linalg.norm(Tt))
            recs.append(dict(cube=c, face=fname, s=s, t=t, P=P, N=N, local=local, px=px, pw=pw, ph=ph, Ts=Ts, Tt=Tt))
    return recs


def relief_height(P, seed=0):
    """Altura del relieve de la superficie (arrugas, poros, verrugas, grietas). Unidades de modelo."""
    base = 0.30 * fbm(P, 0.55, 3, seed + 501)
    grain = 0.22 * vnoise(P, 2.7, seed + 503) + 0.10 * vnoise(P, 5.1, seed + 509)
    lumps = vnoise(P, 0.95, seed + 507)
    warts = 0.55 * np.clip((lumps - 0.35) / 0.35, 0, 1) ** 1.5
    crease = 1 - np.clip(ridge(P, 0.42, seed + 511) / 0.06, 0, 1)
    crack = 1 - np.clip(ridge(P, 0.9, seed + 513) / 0.035, 0, 1)
    crack *= np.clip(fbm(P, 0.2, 2, seed + 517) * 3, 0, 1)
    return base + grain + warts - 0.55 * crease - 0.7 * crack, crease, crack


def relief_light(P, Ts, Tt, N, strength, seed=0):
    """Sombreado de relieve horneado: gradiente de la altura con luz cenital ligeramente lateral."""
    e = 0.25
    h, crease, crack = relief_height(P, seed)
    hs, _, _ = relief_height(P + Ts[None] * e, seed)
    ht, _, _ = relief_height(P + Tt[None] * e, seed)
    gs, gt = (hs - h) / e, (ht - h) / e
    # dirección de luz en el plano de la cara: arriba (−Y modelo) y un poco a la izquierda
    L = np.array([-0.45, -1.0, -0.35])
    ls, lt = float(Ts @ L), float(Tt @ L)
    shade = 1.0 + 0.16 * (gs * ls + gt * lt)
    cav = 1.0 - 0.28 * crease - 0.42 * crack - 0.12 * np.clip(-h, 0, 1)
    speck = 1.0 + 0.06 * vnoise(P, 4.0, seed + 521)
    out = 1.0 + strength * (np.clip(shade, 0.6, 1.35) * cav * speck - 1.0)
    return out


def paint(model, materials, ao_strength=0.75, seed=0):
    W, H = model.tex_w * S, model.tex_h * S
    img = np.zeros((H, W, 4))
    glow = np.zeros((H, W, 4))
    recs = texel_samples(model)
    allP = np.concatenate([r["P"] for r in recs])
    allN = np.concatenate([r["N"] for r in recs])
    occ = ambient_occlusion(allP, allN, model.obbs(), seed=seed)
    k = 0
    for r in recs:
        n = len(r["s"])
        o = occ[k:k + n]
        k += n
        c = r["cube"]
        ctx = dict(cube=c, face=r["face"], s=r["s"], t=r["t"], local=r["local"], model=model, pw=r["pw"], ph=r["ph"])
        rgb, alpha, emis = materials[c.mat](r["P"], r["N"], ctx)
        rgb, alpha, emis = apply_wounds(model, r["P"], r["N"], rgb, alpha, emis, ctx)
        for (tag, face, fn) in model.decals:
            if tag == c.tag and (face == r["face"] or face == "*"):
                rgb, alpha, emis = fn(r["s"], r["t"], rgb, alpha, emis, ctx)
        # luz horneada: oclusión + ligera luz cenital + borde biselado
        light = 1.0 - ao_strength * o
        up = -r["N"][:, 1]
        light *= 1.0 + 0.10 * up
        edge = np.minimum(np.minimum(r["s"], 1 - r["s"]) * r["pw"], np.minimum(r["t"], 1 - r["t"]) * r["ph"])
        light *= np.where(edge < 1.0, 1.07, 1.0)
        rough = getattr(materials[c.mat], "rough", 1.0) * getattr(model, "rough", 1.0)
        if rough > 0:
            rl = relief_light(r["P"], r["Ts"], r["Tt"], r["N"], rough, seed=getattr(model, "relief_seed", 0))
            light = light * np.where(emis > 0, 1.0, rl)
        lit = np.clip(rgb * light[:, None], 0, 1)
        lit = np.where(emis[:, None] > 0, np.maximum(lit, rgb * emis[:, None]), lit)
        x, y = r["px"]
        img[y, x, :3] = lit
        img[y, x, 3] = alpha
        g = emis > 0
        glow[y[g], x[g], :3] = rgb[g] * np.minimum(1, emis[g])[:, None]
        glow[y[g], x[g], 3] = 1
    to8 = lambda a: Image.fromarray((np.clip(a, 0, 1) * 255 + 0.5).astype(np.uint8), "RGBA")
    return to8(img), to8(glow), occ


def apply_wounds(model, P, N, rgb, alpha, emis, ctx):
    rgb = rgb.copy()
    # manchas de sangre (salpicaduras alrededor de bocas, manos, pecho)
    for (cen, rad, amount, seed) in model.bloods:
        d = np.linalg.norm(P - cen, axis=1) / rad
        m = d < 1.3
        if not m.any():
            continue
        n = fbm(P[m], 0.55, 3, seed)
        k = np.clip((1 - d[m]) * 1.6 + n * 0.9 - 0.25, 0, 1) * amount
        wet = fbm(P[m], 1.4, 2, seed + 3) > 0.5
        bcol = np.where(wet[:, None], np.array([[0.42, 0.05, 0.05]]), np.array([[0.26, 0.03, 0.03]]))
        rgb[m] = rgb[m] * (1 - k[:, None]) + bcol * k[:, None]
    for (cen, rad, kind, stretch, drip, seed) in model.wounds:
        rel = (P - cen) / stretch
        d = np.linalg.norm(rel, axis=1)
        d = d + fbm(P, 0.7, 3, seed) * rad * 0.55
        # chorreones hacia abajo
        if drip:
            up = np.array([0.0, 1.0, 0.0])
            th = np.cross(N, up)
            nn = np.linalg.norm(th, axis=1)
            ok = nn > 0.5
            th = th / np.maximum(nn, 1e-6)[:, None]
            lat = np.einsum("ij,ij->i", P - cen, th)
            dy = P[:, 1] - cen[1]
            depth = np.abs(np.einsum("ij,ij->i", P - cen, N))
            key = np.stack([lat * 1.7, np.zeros_like(lat), np.full_like(lat, seed)], 1)
            strand = vnoise(key, 1.0, seed + 5)
            L = rad * (1.2 + 3.2 * (vnoise(np.stack([lat * 0.6, np.zeros_like(lat), np.zeros_like(lat)], 1), 1.0, seed + 9) + 1) / 2)
            dm = ok & (strand > 0.05) & (dy > 0) & (dy < L) & (np.abs(lat) < rad * 1.1 * stretch[0]) & (depth < rad * 1.6)
            if dm.any():
                fade = 1 - dy[dm] / L[dm]
                k = np.clip(0.35 + 0.65 * fade, 0, 1)[:, None] * 0.9
                rgb[dm] = rgb[dm] * (1 - k) + np.array([[0.30, 0.03, 0.03]]) * k
        m = d < rad * 1.25
        if not m.any():
            continue
        q = d[m] / rad
        col = rgb[m].copy()
        Pm = P[m]
        rim = (q >= 0.82) & (q < 1.25)
        tr = ((q[rim] - 0.82) / 0.43)[:, None]
        torn = np.array([0.55, 0.30, 0.27])
        col[rim] = col[rim] * tr + (torn * 0.5 + col[rim] * 0.5) * (1 - tr)
        outline = (q >= 0.78) & (q < 0.86) & (fbm(Pm, 1.8, 2, seed + 13) > -0.2)
        col[outline] = col[outline] * 0.35 + np.array([0.20, 0.05, 0.05]) * 0.65
        mid = (q >= 0.42) & (q < 0.78)
        fiber = 0.5 + 0.5 * np.sin(Pm[mid, 1] * 5.0 + fbm(Pm[mid], 1.5, 2, seed + 3) * 3)
        col[mid] = np.array([0.58, 0.13, 0.12])[None] * (0.7 + 0.45 * fiber[:, None])
        core = q < 0.42
        if kind == "bone":
            col[core] = np.array([0.86, 0.82, 0.70]) * (0.85 + 0.2 * fbm(Pm[core], 2, 2, seed + 5)[:, None])
        else:
            col[core] = np.array([0.13, 0.02, 0.02]) * (0.7 + 0.9 * q[core][:, None])
        wet = (fbm(Pm, 2.2, 2, seed + 9) > 0.5) & (q < 0.78)
        col[wet] = col[wet] * 0.5 + np.array([0.75, 0.35, 0.32]) * 0.5
        upk = (Pm[:, 1] - cen[1]) / rad
        col *= (0.78 + 0.22 * np.clip(upk + 0.6, 0, 1))[:, None]
        rgb[m] = np.clip(col, 0, 1)
    return rgb, alpha, emis


# ------------------------------------------------------------------ vista previa 3D
def render(model, tex, yaw=30, pitch=12, ppu=8, size=(360, 480), bg=(28, 33, 38), glow=None, night=False, pose=None, focus=7.0):
    saved = {}
    for name, d in (pose or {}).items():
        if name in model.parts:
            p = model.parts[name]
            saved[name] = p.rot
            p.rot = tuple(a + b for a, b in zip(p.rot, d))
    try:
        return _render(model, tex, yaw, pitch, ppu, size, bg, glow, night, focus)
    finally:
        for name, r in saved.items():
            model.parts[name].rot = r


def _render(model, tex, yaw, pitch, ppu, size, bg, glow, night, focus):
    texa = np.asarray(tex).astype(float) / 255
    glowa = np.asarray(glow).astype(float) / 255 if glow is not None else None
    TW, TH = tex.size
    Wd, Hd = size
    col = np.zeros((Hd, Wd, 3))
    col[:] = np.array(bg) / 255
    zb = np.full((Hd, Wd), np.inf)
    Ry = rot_matrix(0, math.radians(yaw), 0)
    Rx = rot_matrix(math.radians(-pitch), 0, 0)
    V = Rx @ Ry
    l0 = np.array([0.2, -1.0, -0.7]); l0 /= np.linalg.norm(l0)
    l1 = np.array([-0.2, -1.0, 0.7]); l1 /= np.linalg.norm(l1)
    cx, cy = Wd / 2, Hd / 2 - focus * ppu * model.scale
    for c in model.cubes:
        M = c.part.matrix()
        R, T = M[:3, :3], M[:3, 3]
        for (fname, org, ex, ey, nl, rect) in c.faces():
            u, v, fw, fh = rect
            if fw <= 0 or fh <= 0:
                continue
            o = V @ (R @ np.array(org, float) + T) * model.scale
            a = V @ (R @ np.array(ex, float)) * model.scale
            b = V @ (R @ np.array(ey, float)) * model.scale
            nrm = R @ np.array(nl, float)
            nv = V @ nrm
            two_sided = c.w == 0 or c.h == 0 or c.d == 0
            if nv[2] > 0 and not two_sided:
                continue
            shade = min(1.0, 0.4 + 0.6 * (max(0, nrm @ l0) + max(0, nrm @ l1))) if not two_sided else 0.85
            if night:
                shade *= 0.35
            sx = lambda p: (p[0] * ppu + cx, (p[1] - 0) * ppu + cy)
            pts = [o, o + a, o + a + b, o + b]
            xs = [p[0] * ppu + cx for p in pts]
            ys = [p[1] * ppu + cy for p in pts]
            x0, x1 = int(max(0, math.floor(min(xs)))), int(min(Wd - 1, math.ceil(max(xs))))
            y0, y1 = int(max(0, math.floor(min(ys)))), int(min(Hd - 1, math.ceil(max(ys))))
            if x1 < x0 or y1 < y0:
                continue
            A = np.array([[a[0] * ppu, b[0] * ppu], [a[1] * ppu, b[1] * ppu]])
            if abs(np.linalg.det(A)) < 1e-6:
                continue
            Ai = np.linalg.inv(A)
            gx, gy = np.meshgrid(np.arange(x0, x1 + 1) + 0.5, np.arange(y0, y1 + 1) + 0.5)
            dx = gx - (o[0] * ppu + cx)
            dy = gy - (o[1] * ppu + cy)
            s = Ai[0, 0] * dx + Ai[0, 1] * dy
            t = Ai[1, 0] * dx + Ai[1, 1] * dy
            inside = (s >= 0) & (s < 1) & (t >= 0) & (t < 1)
            if not inside.any():
                continue
            z = o[2] + s * a[2] + t * b[2]
            tx = np.clip(((u + s * fw) * TW / model.tex_w).astype(int), 0, TW - 1)
            ty = np.clip(((v + t * fh) * TH / model.tex_h).astype(int), 0, TH - 1)
            texel = texa[ty, tx]
            ok = inside & (texel[..., 3] > 0.1) & (z < zb[y0:y1 + 1, x0:x1 + 1])
            cc = texel[..., :3] * shade
            if glowa is not None:
                g = glowa[ty, tx]
                cc = np.where(g[..., 3:4] > 0, np.maximum(cc, g[..., :3]), cc)
            sub = col[y0:y1 + 1, x0:x1 + 1]
            sub[ok] = cc[ok]
            zb[y0:y1 + 1, x0:x1 + 1][ok] = z[ok]
    return Image.fromarray((np.clip(col, 0, 1) * 255).astype(np.uint8))
