"""Fuente única de verdad: geometría de los modelos (-> Java) y texturas pintadas (-> PNG)."""
import random, os, sys
from PIL import Image

OUT_JAVA = sys.argv[1]
OUT_TEX = sys.argv[2]
os.makedirs(OUT_TEX, exist_ok=True)

def hexc(h, a=255):
    h = h.lstrip('#'); return (int(h[0:2],16), int(h[2:4],16), int(h[4:6],16), a)

# ---------------------------------------------------------------- geometry
# part: (name, parent, pivot, [cube...], rot)   cube: dict(u,v,x,y,z,w,h,d,mirror,pal,tag)
def C(u, v, x, y, z, w, h, d, pal, tag=None, mirror=False):
    return dict(u=u, v=v, x=x, y=y, z=z, w=w, h=h, d=d, pal=pal, tag=tag, mirror=mirror)

SKIN_RUN = ["#8a8c6a", "#7f8160", "#959772", "#73755a"]
SKIN = ["#5c7356", "#566c50", "#62795a", "#4f6449"]
SKIN_PALE = ["#a3a682", "#999c77", "#adb08b", "#8e916d"]
SKIN_GREY = ["#5d625f", "#545955", "#666b67", "#4b4f4c"]
RAG = ["#6e6248", "#64583f", "#776b50", "#5a4f38"]
RAG_RED = ["#6a2b26", "#5e2420", "#74322c"]
DENIM = ["#3d4a5c", "#37435a", "#424f62"]
BOOT = ["#2b2019", "#33261c", "#241a14"]
MOLD = ["#c9c3b0", "#b8b29c", "#d8d2bf", "#a9a28c"]   # Moho Ceniza: costras grises
MEMB = ["#4a3a5a", "#433452", "#544263", "#3b2e48"]
BONE = ["#d9d2b8", "#c8bf9f", "#e6e0c8"]
PUS = ["#c9b443", "#b8a338", "#d8c552", "#a8932d"]
GUTS = ["#8a3a4a", "#7a2f3f", "#9c4656", "#6a2533"]

MODELS = {}

# Corredor: flaco, extremidades largas, cabeza adelantada
MODELS["runner"] = dict(tex=(64, 64), humanoid=True, parts=[
    ("head", "root", (0, 0, 0), [C(0, 0, -3.5, -7, -5.5, 7, 7, 7, SKIN_RUN, "head")]),
    ("hat", "root", (0, 0, 0), []),
    ("jaw", "head", (0, 0, 0), [C(12, 17, -2.5, -0.5, -5.5, 5, 2, 4, SKIN_RUN, "jaw")]),
    ("body", "root", (0, 0, 0), [C(28, 0, -3, 0, -1.5, 6, 11, 3, RAG, "body")]),
    ("right_arm", "root", (-4.5, 2, 0), [C(46, 0, -1.5, -1, -1, 2, 16, 2, SKIN_RUN, "arm")]),
    ("left_arm", "root", (4.5, 2, 0), [C(46, 0, -0.5, -1, -1, 2, 16, 2, SKIN_RUN, "arm", True)]),
    ("right_leg", "root", (-1.6, 12, 0), [C(0, 17, -1.5, 0, -1.5, 3, 12, 3, DENIM, "leg")]),
    ("left_leg", "root", (1.6, 12, 0), [C(0, 17, -1.5, 0, -1.5, 3, 12, 3, DENIM, "leg", True)]),
], scale=1.0)

# Bruto: torso enorme con joroba, brazos de gorila con puños, cabeza hundida
MODELS["brute"] = dict(tex=(128, 64), humanoid=True, parts=[
    ("head", "root", (0, 0, 0), [C(0, 0, -3, -5, -5, 6, 6, 6, SKIN_GREY, "head")]),
    ("hat", "root", (0, 0, 0), []),
    ("body", "root", (0, 0, 0), [C(24, 0, -7, -1, -4, 14, 13, 8, SKIN_GREY, "body")]),
    ("hump", "body", (0, 0, 0), [C(68, 0, -5, -3, 1, 10, 5, 5, MOLD, "hump")]),
    ("spike_a", "body", (0, 0, 0), [C(98, 0, -4.5, -7, 2, 2, 5, 2, BONE, "spike")]),
    ("spike_b", "body", (0, 0, 0), [C(98, 0, -1, -8, 3, 2, 6, 2, BONE, "spike")]),
    ("spike_c", "body", (0, 0, 0), [C(98, 0, 2.5, -6.5, 2, 2, 5, 2, BONE, "spike")]),
    ("right_arm", "root", (-8, 2, 0), [C(0, 24, -5, -2, -3, 6, 17, 6, SKIN_GREY, "arm")]),
    ("right_fist", "right_arm", (0, 0, 0), [C(48, 24, -5.5, 14, -3.5, 7, 6, 7, SKIN_GREY, "fist")]),
    ("left_arm", "root", (8, 2, 0), [C(0, 24, -1, -2, -3, 6, 17, 6, SKIN_GREY, "arm", True)]),
    ("left_fist", "left_arm", (0, 0, 0), [C(48, 24, -1.5, 14, -3.5, 7, 6, 7, SKIN_GREY, "fist", True)]),
    ("right_leg", "root", (-3.5, 12, 0), [C(24, 24, -3, 0, -3, 6, 12, 6, RAG_RED, "leg")]),
    ("left_leg", "root", (3.5, 12, 0), [C(24, 24, -3, 0, -3, 6, 12, 6, RAG_RED, "leg", True)]),
], scale=1.3)

# Hinchado: barriga gigante con pústulas, brazos cortos
MODELS["bloater"] = dict(tex=(128, 64), humanoid=True, parts=[
    ("head", "root", (0, 0, 0), [C(0, 0, -4, -8, -4, 8, 8, 8, SKIN_PALE, "head")]),
    ("hat", "root", (0, 0, 0), []),
    ("body", "root", (0, 0, 0), [C(32, 0, -4, 0, -2, 8, 12, 4, SKIN_PALE, "body")]),
    ("belly", "body", (0, 0, 0), [C(56, 0, -6, 2, -7, 12, 10, 10, SKIN_PALE, "belly")]),
    ("pustule_a", "body", (0, 0, 0), [C(100, 0, 1.5, 3.5, -9, 3, 3, 2, PUS, "pus")]),
    ("pustule_b", "body", (0, 0, 0), [C(100, 6, -5, 7, -8.5, 2, 2, 2, PUS, "pus")]),
    ("pustule_c", "body", (0, 0, 0), [C(100, 10, 5, 6, -4, 2, 3, 3, PUS, "pus")]),
    ("gut_a", "body", (0, 0, 0), [C(110, 0, -1.5, 9, -7.5, 2, 9, 2, GUTS, "gut")]),
    ("gut_b", "body", (0, 0, 0), [C(118, 0, 0.5, 11, -7, 2, 6, 2, GUTS, "gut2")]),
    ("right_arm", "root", (-5.5, 2, 0), [C(0, 16, -3, -2, -2, 4, 10, 4, SKIN_PALE, "arm")]),
    ("left_arm", "root", (5.5, 2, 0), [C(0, 16, -1, -2, -2, 4, 10, 4, SKIN_PALE, "arm", True)]),
    ("right_leg", "root", (-2.4, 12, 0), [C(16, 16, -2.5, 0, -2.5, 5, 12, 5, DENIM, "leg")]),
    ("left_leg", "root", (2.4, 12, 0), [C(16, 16, -2.5, 0, -2.5, 5, 12, 5, DENIM, "leg", True)]),
], scale=1.15)

# Reptante: medio cuerpo horizontal, se arrastra con dos brazos largos
MODELS["crawler"] = dict(tex=(64, 64), humanoid=False, parts=[
    ("body", "root", (0, 20, 0), [C(0, 0, -4, -2, -2, 8, 4, 12, RAG, "body")]),
    ("spine", "body", (0, 0, 0), [C(40, 0, -1, -3, 1, 2, 1, 8, BONE, "spine")]),
    ("guts", "body", (0, 0, 0), [C(0, 32, -2, -1, 10, 4, 2, 6, GUTS, "gut")]),
    ("guts_tail", "body", (0, 0, 0), [C(20, 32, 0, 0, 15, 2, 1, 6, GUTS, "gut2")]),
    ("head", "root", (0, 19, -2), [C(0, 16, -4, -5, -8, 8, 8, 8, SKIN, "head")]),
    ("right_arm", "root", (-5, 19, -1), [C(32, 16, -1.5, 0, -12, 3, 3, 12, SKIN, "arm")]),
    ("left_arm", "root", (5, 19, -1), [C(32, 16, -1.5, 0, -12, 3, 3, 12, SKIN, "arm", True)]),
], scale=1.0)

# Alado: cuerpo enjuto, piernas colgando, alas de membrana desde la espalda
MODELS["winged"] = dict(tex=(64, 64), humanoid=False, parts=[
    ("body", "root", (0, 0, 0), [C(0, 16, -3.5, 0, -2, 7, 11, 4, SKIN_GREY, "body")]),
    ("head", "root", (0, 0, 0), [C(0, 0, -4, -8, -4, 8, 8, 8, SKIN_GREY, "head")]),
    ("jaw", "head", (0, 0, 0), [C(32, 0, -3, -0.5, -4.5, 6, 2, 4, BONE, "jaw")]),
    ("right_arm", "root", (-4.5, 1.5, 0), [C(22, 16, -1, -1, -1, 2, 12, 2, SKIN_GREY, "arm")]),
    ("left_arm", "root", (4.5, 1.5, 0), [C(22, 16, -1, -1, -1, 2, 12, 2, SKIN_GREY, "arm", True)]),
    ("right_leg", "root", (-1.8, 11, 0), [C(30, 16, -1, 0, -1, 2, 13, 2, SKIN_GREY, "leg")]),
    ("left_leg", "root", (1.8, 11, 0), [C(30, 16, -1, 0, -1, 2, 13, 2, SKIN_GREY, "leg", True)]),
    ("right_wing", "root", (-2, 2, 2), [C(0, 32, -20, 0, 0, 20, 14, 1, MEMB, "wing")]),
    ("left_wing", "root", (2, 2, 2), [C(0, 32, 0, 0, 0, 20, 14, 1, MEMB, "wing", True)]),
], scale=1.0)

# ---------------------------------------------------------------- java
def f(v):
    s = ("%g" % v)
    return s + "F"

def java_layer(name, m):
    W, H = m["tex"]
    lines = [f"\tpublic static LayerDefinition {name}() {{"]
    if m["humanoid"]:
        lines.append("\t\tMeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);")
    else:
        lines.append("\t\tMeshDefinition mesh = new MeshDefinition();")
    lines.append("\t\tPartDefinition root = mesh.getRoot();")
    for pname, parent, piv, cubes, *rest in m["parts"]:
        b = "CubeListBuilder.create()"
        for c in cubes:
            b += f".texOffs({c['u']}, {c['v']})"
            if c["mirror"]:
                b += ".mirror()"
            b += f".addBox({f(c['x'])}, {f(c['y'])}, {f(c['z'])}, {f(c['w'])}, {f(c['h'])}, {f(c['d'])})"
            if c["mirror"]:
                b += ".mirror(false)"
        par = "root" if parent == "root" else "p_" + parent
        lines.append(f"\t\tPartDefinition p_{pname} = {par}.addOrReplaceChild(\"{pname}\", {b}, PartPose.offset({f(piv[0])}, {f(piv[1])}, {f(piv[2])}));")
    lines.append(f"\t\treturn LayerDefinition.create(mesh, {W}, {H});")
    lines.append("\t}")
    return "\n".join(lines)

java = """package com.ceniza.client.render;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Geometría de las divisiones de zombi.
 * GENERADO por tools/divisions.py (que también pinta las texturas con las mismas coordenadas UV):
 * si cambias una caja aquí, cámbiala también allí o la textura no cuadrará.
 */
@SuppressWarnings("unused")
public final class DivisionModelLayers {
	private DivisionModelLayers() {
	}

"""
java += "\n\n".join(java_layer(n, m) for n, m in MODELS.items())
java += "\n}\n"
open(OUT_JAVA, "w").write(java)

# ---------------------------------------------------------------- textures
def faces(u, v, w, h, d):
    return {"top": (u+d, v, w, d), "bottom": (u+d+w, v, w, d), "right": (u, v+d, d, h),
            "front": (u+d, v+d, w, h), "left": (u+d+w, v+d, d, h), "back": (u+2*d+w, v+d, w, h)}

class Painter:
    def __init__(self, W, H, seed):
        self.img = Image.new("RGBA", (W, H), (0, 0, 0, 0)); self.px = self.img.load(); self.R = random.Random(seed)
        self.W, self.H = W, H
    def put(self, x, y, c):
        x, y = int(x), int(y)
        if 0 <= x < self.W and 0 <= y < self.H:
            self.px[x, y] = hexc(c) if isinstance(c, str) else c
    def rnd(self, pal): return self.R.choice(pal)
    def fill(self, rect, pal, shade=True):
        x0, y0, w, h = rect
        for y in range(y0, y0+h):
            for x in range(x0, x0+w):
                c = hexc(self.rnd(pal))
                if shade and h > 3:   # degradado: más oscuro abajo
                    k = 1.0 - 0.18 * (y - y0) / max(1, h - 1)
                    c = tuple(int(v * k) for v in c[:3]) + (255,)
                self.px[x, y] = c
    def speckle(self, rect, pal, n):
        x0, y0, w, h = rect
        for _ in range(n): self.put(x0 + self.R.randrange(w), y0 + self.R.randrange(h), self.rnd(pal))

def paint_model(name, m, seed):
    W, H = m["tex"]; P = Painter(W, H, seed)
    F = {}
    for pname, parent, piv, cubes, *rest in m["parts"]:
        for c in cubes:
            if c["mirror"]:
                continue  # comparten UV con su gemela
            fc = faces(c["u"], c["v"], int(c["w"]), int(c["h"]), int(c["d"]))
            for k, r in fc.items():
                if r[2] > 0 and r[3] > 0:
                    P.fill(r, c["pal"])
            F[c["tag"]] = fc
    return P, F

def face_eyes(P, fr, y, glow, core, gap=None):
    x, yy, w, h = fr
    l = 1 if w >= 7 else 1
    r = w - 3 if w >= 7 else w - 2
    for ex in (l, r):
        P.put(x+ex, yy+y, glow); P.put(x+ex+1, yy+y, glow); P.put(x+ex, yy+y-1, "#20181a"); P.put(x+ex+1, yy+y-1, "#20181a")
    P.put(x+l, yy+y, core); P.put(x+r+1, yy+y, core)

def jaw(P, fr, y, x0, x1):
    x, yy, w, h = fr
    for dx in range(x0, x1):
        P.put(x+dx, yy+y, "#1a1210"); P.put(x+dx, yy+y+1, "#3b0f0f")
    for dx in range(x0, x1, 2):
        P.put(x+dx, yy+y, "#d9d2b8")

def mold(P, fr, n):  # costras del Moho Ceniza
    P.speckle(fr, MOLD, n)


BLOOD = ["#5a0d0d", "#6e1212", "#4a0a0a"]
FLESH = ["#9c3b3b", "#b04848", "#8a2f35", "#c25a5a"]
DARK = "#140c0c"
MAGGOT = ["#e8e2c4", "#f2edd6", "#d8d1b0"]

def wound(P, rect, cx, cy, rx, ry, bone=False):
    x0, y0, w, h = rect
    for y in range(-ry, ry + 1):
        for x in range(-rx, rx + 1):
            d = (x / max(rx, 0.5)) ** 2 + (y / max(ry, 0.5)) ** 2
            if d > 1.05: continue
            X, Y = x0 + cx + x, y0 + cy + y
            if not (x0 <= X < x0 + w and y0 <= Y < y0 + h): continue
            if d > 0.6: P.put(X, Y, P.rnd(FLESH))
            elif d > 0.25: P.put(X, Y, P.rnd(BLOOD))
            else: P.put(X, Y, BONE[0] if bone else DARK)
    for _ in range(max(1, rx)):  # gusanos en la herida
        P.put(x0 + cx + P.R.randint(-rx + 1, max(-rx + 1, rx - 1)), y0 + cy + P.R.randint(-ry + 1, max(-ry + 1, ry - 1)), P.rnd(MAGGOT))

def drip(P, rect, x, y, n, col=None):
    x0, y0, w, h = rect
    for i in range(n):
        if y0 + y + i < y0 + h: P.put(x0 + x, y0 + y + i, col or P.rnd(BLOOD))

def veins(P, rect, n, col="#3e4a5a"):
    x0, y0, w, h = rect
    for _ in range(n):
        x, y = P.R.randrange(w), P.R.randrange(h)
        for i in range(P.R.randint(3, 6)):
            P.put(x0 + x, y0 + y, col)
            x += P.R.choice([-1, 0, 1]); y += P.R.choice([0, 1])
            if not (0 <= x < w and 0 <= y < h): break

def sockets(P, fr, y, lx, rx, eye_l, eye_r, w=2):
    """eye_*: color de ojo o None (cuenca vacía)."""
    x0, y0, _, _ = fr
    for ex, col in ((lx, eye_l), (rx, eye_r)):
        for dx in range(w):
            P.put(x0 + ex + dx, y0 + y - 1, "#2a1414")
            P.put(x0 + ex + dx, y0 + y, DARK)
        if col: P.put(x0 + ex, y0 + y, col)

def mouth(P, fr, y, x0m, x1m, rows=2, teeth=True):
    x0, y0, _, _ = fr
    for r in range(rows):
        for dx in range(x0m, x1m):
            P.put(x0 + dx, y0 + y + r, DARK if r < rows - 1 else "#3b0f0f")
    if teeth:
        for dx in range(x0m, x1m):
            if P.R.random() < 0.6: P.put(x0 + dx, y0 + y, P.rnd(["#d9d2b8", "#bfb48a", "#8f8660"]))
            if rows > 2 and P.R.random() < 0.5: P.put(x0 + dx, y0 + y + rows - 1, P.rnd(["#d9d2b8", "#bfb48a"]))
    for dx in range(x0m, x1m):  # babas/sangre colgando
        if P.R.random() < 0.4: drip(P, fr, dx, y + rows, P.R.randint(1, 3))

def mold(P, fr, n):
    P.speckle(fr, MOLD, n)

def allf(F, tag, keys=("front", "back", "left", "right")):
    return [F[tag][k] for k in keys]

previews = {}

# ---- Corredor: cara despellejada, mandíbula descolgada, costillas abiertas, brazos en carne viva
P, F = paint_model("runner", MODELS["runner"], 11)
hf = F["head"]["front"]
for dy in range(0, 4):  # media cara sin piel
    for dx in range(4, 7): P.put(hf[0]+dx, hf[1]+dy, P.rnd(FLESH))
for dx in range(4, 7): P.put(hf[0]+dx, hf[1]+1, BONE[1])
sockets(P, hf, 3, 1, 4, "#ff2a1f", None)
P.put(hf[0]+5, hf[1]+5, "#fff6c8"); P.put(hf[0]+5, hf[1]+6, "#b03030")  # ojo colgando de su nervio
mouth(P, hf, 6, 1, 6, rows=1)
for r in allf(F, "jaw"): P.fill(r, FLESH); P.put(r[0]+1, r[1], "#d9d2b8"); P.put(r[0]+3, r[1], "#d9d2b8")
P.fill(F["jaw"]["top"], BLOOD)
wound(P, F["head"]["left"], 3, 4, 2, 2, bone=True); wound(P, F["head"]["top"], 3, 3, 2, 1, bone=True)
b = F["body"]["front"]
for dy in range(1, 10):
    for dx in range(1, 5): P.put(b[0]+dx, b[1]+dy, P.rnd(BLOOD))
for dy in range(2, 10, 2): [P.put(b[0]+dx, b[1]+dy, BONE[0]) for dx in range(1, 5)]
for dy in range(1, 10, 2): P.put(b[0]+2, b[1]+dy, DARK)
drip(P, b, 2, 10, 2)
bb = F["body"]["back"]
for dy in range(0, 11): P.put(bb[0]+2+(dy % 2), bb[1]+dy, BONE[1]); P.put(bb[0]+3-(dy % 2), bb[1]+dy, P.rnd(FLESH))
for r in allf(F, "arm"):
    for dy in range(4, 10): P.put(r[0], r[1]+dy, P.rnd(FLESH)); P.put(r[0]+1, r[1]+dy, P.rnd(BLOOD)) if dy % 3 == 0 else None
    for dx in range(r[2]): P.put(r[0]+dx, r[1]+r[3]-1, "#1c1a14")
    for dx in range(r[2]): P.put(r[0]+dx, r[1]+r[3]-2, "#3a3628")
for r in allf(F, "leg"):
    wound(P, r, 1, 5, 1, 1); veins(P, r, 1)
    for dx in range(r[2]):
        if P.R.random() < .5: P.px[r[0]+dx, r[1]+r[3]-1] = (0, 0, 0, 0) if False else hexc("#2a2a2a")
veins(P, F["head"]["right"], 2); mold(P, F["head"]["top"], 4)
previews["runner"] = P.img; P.img.save(f"{OUT_TEX}/runner.png")

# ---- Bruto: músculo expuesto, espinas de hueso, cara aplastada con colmillos
P, F = paint_model("brute", MODELS["brute"], 12)
hf = F["head"]["front"]
sockets(P, hf, 2, 0, 4, "#ffcf3a", "#ffcf3a")
mouth(P, hf, 4, 0, 6, rows=2)
P.put(hf[0]+0, hf[1]+3, "#e6e0c8"); P.put(hf[0]+5, hf[1]+3, "#e6e0c8")  # colmillos
b = F["body"]["front"]
wound(P, b, 4, 4, 3, 2); wound(P, b, 10, 8, 2, 3, bone=True)
for dy in range(5, 13): P.put(b[0]+7, b[1]+dy, P.rnd(FLESH)); P.put(b[0]+6+(dy % 2), b[1]+dy, P.rnd(BLOOD))
for k in ("back", "left", "right"): veins(P, F["body"][k], 6, "#2e3a46"); wound(P, F["body"][k], 3, 6, 1, 2)
for k in ("front", "back", "left", "right", "top"): mold(P, F["hump"][k], 18); P.speckle(F["hump"][k], MAGGOT, 3)
for r in allf(F, "spike") + [F["spike"]["top"]]:
    P.fill(r, BONE)
for r in allf(F, "spike"):
    for dy in range(r[3]-2, r[3]): [P.put(r[0]+dx, r[1]+dy, P.rnd(BLOOD)) for dx in range(r[2])]
for k in ("front", "back", "left", "right"):
    a = F["arm"][k]
    for dy in range(0, 9):  # brazo superior sin piel: fibras musculares
        for dx in range(a[2]): P.put(a[0]+dx, a[1]+dy, FLESH[(dx + dy) % 2] if dx % 2 == 0 else P.rnd(BLOOD))
    veins(P, a, 3, "#2e3a46")
    r = F["fist"][k]
    for dx in range(r[2]): P.put(r[0]+dx, r[1]+r[3]-1, "#1c2024")
    for dx in range(0, r[2], 2): P.put(r[0]+dx, r[1], BONE[0])  # nudillos rotos asomando
    drip(P, r, 3, 1, 3)
for r in allf(F, "leg"): wound(P, r, 3, 7, 2, 2)
previews["brute"] = P.img; P.img.save(f"{OUT_TEX}/brute.png")

# ---- Hinchado: piel tensa a punto de reventar, venas, pústulas, tripas colgando
P, F = paint_model("bloater", MODELS["bloater"], 13)
hf = F["head"]["front"]
for dy in range(1, 5):  # ojos hundidos e hinchados
    pass
sockets(P, hf, 4, 1, 5, "#d6f04a", "#d6f04a")
P.put(hf[0]+0, hf[1]+3, P.rnd(PUS)); P.put(hf[0]+7, hf[1]+5, P.rnd(PUS))
mouth(P, hf, 6, 1, 7, rows=2)
for k in ("front", "left", "right", "top", "bottom"):
    r = F["belly"][k]
    veins(P, r, 8, "#4d6a3a"); veins(P, r, 4, "#5a2e4a"); P.speckle(r, PUS, 12)
bf = F["belly"]["front"]
wound(P, bf, 5, 7, 3, 2)  # boquete del que salen las tripas
wound(P, F["belly"]["left"], 4, 3, 1, 1); wound(P, F["belly"]["right"], 6, 5, 2, 1)
for k in ("front", "back", "left", "right", "top"):
    r = F["pus"][k]; P.fill(r, PUS); P.put(r[0], r[1], "#fff2a0"); P.put(r[0]+r[2]-1, r[1]+r[3]-1, "#7a6a1a")
for tag in ("gut", "gut2"):
    for r in allf(F, tag) + [F[tag]["bottom"]]:
        P.fill(r, GUTS)
        for dy in range(0, r[3], 2): P.put(r[0], r[1]+dy, "#c26a7a")
    drip(P, F[tag]["front"], 0, F[tag]["front"][3]-2, 2, "#3b0a12")
for r in allf(F, "arm"): veins(P, r, 2, "#4d6a3a"); P.speckle(r, PUS, 3)
for r in allf(F, "leg"): veins(P, r, 2, "#4d6a3a")
previews["bloater"] = P.img; P.img.save(f"{OUT_TEX}/bloater.png")

# ---- Reptante: torso partido arrastrando tripas, cara aplastada, dedos en hueso
P, F = paint_model("crawler", MODELS["crawler"], 14)
hf = F["head"]["front"]
sockets(P, hf, 3, 1, 5, "#7fd3ff", "#7fd3ff")
mouth(P, hf, 5, 1, 7, rows=3)
wound(P, F["head"]["top"], 4, 4, 2, 2, bone=True)
for k in ("left", "right"): wound(P, F["head"][k], 4, 3, 1, 2)
bk = F["body"]["back"]
P.fill(bk, BLOOD)
for dx in range(0, bk[2]): P.put(bk[0]+dx, bk[1]+1, BONE[0] if dx in (3, 4) else P.rnd(FLESH))
for k in ("top", "left", "right", "bottom"):
    r = F["body"][k]; P.speckle(r, ["#3a2c22"], 8); wound(P, r, r[2]-3, r[3]//2, 1, 1)
    for i in range(r[2]-4, r[2]): P.put(r[0]+i, r[1]+P.R.randrange(r[3]), P.rnd(BLOOD))  # el corte sangra hacia atrás
for tag in ("gut", "gut2"):
    for r in allf(F, tag) + [F[tag]["top"], F[tag]["bottom"]]:
        P.fill(r, GUTS)
        for dx in range(0, r[2], 2): P.put(r[0]+dx, r[1], "#c26a7a")
for r in allf(F, "arm") + [F["arm"]["top"], F["arm"]["bottom"]]:
    P.speckle(r, ["#3f5139"], 5)
fr = F["arm"]["front"]
P.fill(fr, BONE)  # puntas de los dedos en hueso pelado
for k in ("left", "right", "top", "bottom"):
    r = F["arm"][k]
    for dx in range(0, 3): [P.put(r[0]+dx, r[1]+dy, BONE[dx % 2]) for dy in range(r[3])]
    drip(P, r, 3, 0, r[3])
previews["crawler"] = P.img; P.img.save(f"{OUT_TEX}/crawler.png")

# ---- Alado: cráneo semidescarnado, mandíbula de hueso suelta, membranas rotas y venosas
P, F = paint_model("winged", MODELS["winged"], 15)
hf = F["head"]["front"]
for dy in range(0, 8):
    for dx in range(0, 8):
        if dy >= 2 and 1 <= dx <= 6: P.put(hf[0]+dx, hf[1]+dy, P.rnd(BONE))  # calavera
for dx in range(8): P.put(hf[0]+dx, hf[1], "#2c3238"); P.put(hf[0]+dx, hf[1]+1, P.rnd(FLESH) if dx in (0, 7) else P.rnd(SKIN_GREY))
sockets(P, hf, 4, 1, 5, "#c77dff", "#c77dff")
P.put(hf[0]+3, hf[1]+5, DARK); P.put(hf[0]+4, hf[1]+5, DARK)  # nariz de calavera
for dx in range(1, 7): P.put(hf[0]+dx, hf[1]+7, "#e6e0c8" if dx % 2 else DARK)
for r in allf(F, "jaw") + [F["jaw"]["bottom"]]:
    P.fill(r, BONE)
for dx in range(0, F["jaw"]["front"][2], 2): P.put(F["jaw"]["front"][0]+dx, F["jaw"]["front"][1], DARK)
P.fill(F["jaw"]["top"], BLOOD)
for k in ("left", "right"): wound(P, F["head"][k], 4, 4, 2, 2)
for k in ("front", "back"):
    r = F["wing"][k]
    x0, y0, w, h = r
    veins(P, r, 10, "#7a2f5a")
    for bone in range(4):
        tx = w - 1 - bone * 6 if k == "front" else bone * 6
        sx = w - 1 if k == "front" else 0
        for i in range(h):
            xx = int(round(sx + (tx - sx) * i / (h - 1)))
            P.put(x0+xx, y0+i, BONE[1] if i < 3 else "#2a2230")
    for dx in range(w):
        cut = P.R.choice([0, 0, 1, 2, 3, 4])
        for dy in range(cut): P.px[x0+dx, y0+h-1-dy] = (0, 0, 0, 0)
        if cut and P.R.random() < 0.4: P.put(x0+dx, y0+h-1-cut, P.rnd(BLOOD))
    for _ in range(5):
        hx, hy = x0 + P.R.randrange(2, w-2), y0 + P.R.randrange(3, h-4)
        P.px[hx, hy] = (0, 0, 0, 0); P.put(hx+1, hy, P.rnd(BLOOD))
b = F["body"]["front"]
for dy in range(1, 10):
    for dx in range(1, 6): P.put(b[0]+dx, b[1]+dy, P.rnd(BLOOD))
for dy in range(2, 9, 2): [P.put(b[0]+dx, b[1]+dy, BONE[2]) for dx in range(1, 6)]
P.put(b[0]+3, b[1]+5, "#7a1f3a"); P.put(b[0]+3, b[1]+6, "#5a0d2a")  # corazón ennegrecido latiendo
bb = F["body"]["back"]
for dy in range(0, 11): P.put(bb[0]+3, bb[1]+dy, BONE[0])
wound(P, bb, 1, 2, 1, 1); wound(P, bb, 5, 2, 1, 1)  # de aquí brotan las alas
for r in allf(F, "arm") + allf(F, "leg"):
    veins(P, r, 1, "#2e3a46")
    for dy in range(r[3]-2, r[3]): [P.put(r[0]+dx, r[1]+dy, "#1c1a14") for dx in range(r[2])]
previews["winged"] = P.img; P.img.save(f"{OUT_TEX}/winged.png")

# hoja de vista previa
S = 6
sheet = Image.new("RGBA", (sum(i.width for i in previews.values()) * S + 10 * S * len(previews), 64 * S + 40), hexc("#1d2226"))
x = 10
for n, im in previews.items():
    sheet.alpha_composite(im.resize((im.width * S, im.height * S), Image.NEAREST), (x, 30)); x += im.width * S + 10 * S
sheet.save(f"{OUT_TEX}/../_uv_sheet.png")
print("ok")
