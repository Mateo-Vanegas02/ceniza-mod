"""Mutaciones: cada una parte del modelo de su zombi base (mismas piezas animadas) y le añade crecimientos,
otra piel y otros ojos. Así el modelo Java de la base sirve tal cual para su mutación."""
import models
import mats as M


def _claw(m, name, parent, pivot, rot, length, thick=0.6, mat="bone"):
    p = m.part(name, parent, pivot, rot)
    p.box(-thick / 2, 0, -thick / 2, thick, length, thick, mat, "claw")
    return p


# ------------------------------------------------------------------ ERRANTE -> INFESTADO
def infested():
    m = models.walker()
    m.name = "infested"
    sk = M.skin('#5e6a58', '#4f4a52', '#7d8a5a', '#2c3a3a', seed=101, veins=0.4)
    m.mats["skin"] = sk
    m.mats["shirt"] = M.cloth('#7d7a68', '#3e3b30', seed=102, tear=0.45, under=sk)
    m.mats["pants"] = M.cloth('#30363f', '#191c22', seed=103, tear=0.3, under=sk)
    m.mats["mold"] = M.mold(104, '#b7b29c')
    m.mats["cap"] = M.fungus(105, '#9a8f74', '#9dffb4', glow=1.0)
    m.mats["stalk"] = M.fungus(106, '#d8d2bc')
    m.mats["spore"] = M.tumor('#4f6a4a', '#b8ff9a', seed=107, glow=0.9)
    # setas que le revientan por la espalda, los hombros y la cabeza
    shrooms = [("body", (-2.5, -11.0, 2.4), (-62, 0, -18), 2.6, 3.6), ("body", (1.8, -9.0, 2.4), (-70, 0, 12), 3.2, 4.2),
               ("body", (-0.5, -6.0, 2.4), (-80, 0, -4), 2.0, 2.8), ("body", (4.0, -11.6, -0.5), (0, 0, 42), 2.2, 3.0),
               ("head", (2.0, -8.0, -0.5), (0, 0, 22), 3.2, 4.6), ("head", (-2.4, -8.0, 1.5), (-20, 0, -30), 2.2, 3.2),
               ("right_arm", (-1.4, 1.5, 0.5), (0, 0, -60), 1.8, 2.6)]
    for i, (par, piv, rot, h, cap) in enumerate(shrooms):
        p = m.part(f"shroom{i}", par, piv, rot)
        p.box(-0.5, -h, -0.5, 1.0, h, 1.0, "stalk", "stalk")
        p.box(-cap / 2, -h - 1.0, -cap / 2, cap, 1.0, cap, "cap", "cap")
        p.box(-cap / 2 + 0.5, -h - 1.6, -cap / 2 + 0.5, cap - 1.0, 0.6, cap - 1.0, "cap", "cap")
    # costra de moho que le tapa medio rostro y quistes de esporas
    head = m.parts["head"]
    head.box(-3.8, -6.5, -4.0, 3.6, 3.2, 1.0, "mold", "mold")
    head.box(-3.8, -8.2, -2.5, 1.2, 4.0, 4.5, "mold", "mold")
    body = m.parts["body"]
    for (x, y, z, s) in [(-3.0, -7.5, -2.9, 1.6), (2.5, -4.5, -2.4, 1.2), (4.6, -9.0, 0.5, 1.4), (-4.8, -10.0, -0.5, 1.2)]:
        body.box(x - s / 2, y - s / 2, z - s / 2, s, s, s, "spore", "spore")
    m.parts["left_fore"].box(-1.6, 1.0, -1.6, 3.2, 2.0, 3.2, "mold", "mold")
    m.decal("head", "front", M.eyes([(0.72, 0.6, 0.12, 0.09, '#b8ff9a', 1.4)]))
    m.wound((0.0, -9.0, 2.5), 2.4, "flesh", part="body")
    return m


# ------------------------------------------------------------------ CORREDOR -> DESOLLADO
def flayed():
    m = models.runner()
    m.name = "flayed"
    mus = M.muscle(111, '#8a2620', '#9b9478', 0.16)
    m.mats["skin"] = mus
    m.mats["rag"] = M.cloth('#3c3228', '#1a140e', seed=112, tear=0.5, under=mus)
    m.mats["teeth"] = M.bone(113, '#efe6c8')
    # dientes sin labios en toda la cara
    head = m.parts["head"]
    for k in range(6):
        head.box(-2.4 + 0.85 * k, -1.4, -3.75, 0.55, 1.2, 0.4, "teeth", "fang")
    # espolones de hueso que le salen de codos, hombros y espalda
    for side, sx in (("right", -1), ("left", 1)):
        _claw(m, f"{side}_elbow_spur", f"{side}_fore", (sx * 0.6, 0.6, 1.0), (60, 0, sx * -20), 3.2, 0.8)
        _claw(m, f"{side}_shoulder_spur", f"{side}_arm", (sx * 0.8, -1.2, 0.6), (-30, 0, sx * -50), 2.6, 0.8)
    for k in range(3):
        _claw(m, f"back_spur{k}", "body", (0, -10.5 + 2.6 * k, 2.4), (-120, 0, (k - 1) * 12), 2.4 + 0.6 * (k % 2), 0.9)
    # garras más largas (falanges de hueso al aire)
    for side in ("right", "left"):
        for i in range(4):
            _claw(m, f"{side}_talon{i}", f"{side}_hand_f{i}", (0, 4.4, 0), (20, 0, 0), 1.6, 0.4)
    m.decal("head", "front", M.eyes([(0.27, 0.66, 0.16, 0.12, None, 0), (0.73, 0.66, 0.16, 0.12, None, 0)], socket='#e8e0d0'))
    m.decal("head", "front", M.eyes([(0.27, 0.66, 0.06, 0.06, '#ff2a1a', 1.5), (0.73, 0.66, 0.06, 0.06, '#ff2a1a', 1.5)]))
    return m


# ------------------------------------------------------------------ BRUTO -> COLOSO
def colossus():
    m = models.brute()
    m.name = "colossus"
    m.scale = 1.65
    sk = M.glow_veins(M.skin('#4a4f4c', '#3a2f38', '#5a5640', '#1e2530', seed=121, veins=0.5), '#ff7a1a', seed=122, glow=1.0)
    m.mats["skin"] = sk
    m.mats["pants"] = M.cloth('#3a2c22', '#160f0a', seed=123, tear=0.45, under=sk)
    m.mats["plate"] = M.bone(124, '#bdb398')
    m.mats["mold"] = M.glow_veins(M.mold(125, '#8f8a7a'), '#ff7a1a', seed=126, glow=1.0, width=0.03)
    # coraza de hueso: casco, hombreras, antebrazos y espinilleras
    head = m.parts["head"]
    head.box(-3.4, -6.4, -3.4, 6.8, 1.2, 6.8, "plate", "plate")
    for i, x in enumerate((-2.2, 0.0, 2.2)):
        _claw(m, f"crown{i}", "head", (x, -6.2, 0.5), (-20, 0, x * 8), 3.0 + (1.2 if i == 1 else 0), 1.0)
    for side, sx in (("right", -1), ("left", 1)):
        arm = m.parts[f"{side}_arm"]
        w = 7.0 if side == "right" else 5.2
        arm.box(-w / 2 - 0.4, -2.4, -w / 2 - 0.4, w + 0.8, 2.0, w + 0.8, "plate", "plate")
        for k in range(2):
            _claw(m, f"{side}_pauldron{k}", f"{side}_arm", (sx * (w / 2 - 0.5), -2.0, -1.5 + 3.0 * k), (0, 0, sx * -55), 3.2, 1.1)
        fore = m.parts[f"{side}_fore"]
        fw = 7.0 if side == "right" else 4.2
        fore.box(-fw / 2 - 0.3, 1.0, -fw / 2 - 0.3, fw + 0.6, 3.0, 0.6, "plate", "plate")
        shin = m.parts[f"{side}_shin"]
        shin.box(-2.6, 0.8, -2.8, 5.2, 4.0, 0.6, "plate", "plate")
    for i in range(3):
        _claw(m, f"left_arm_spike{i}", "left_fore", (2.3, 1.5 + i * 2.2, 0.3), (0, 0, -55 - i * 5), 2.6, 0.9)
    body = m.parts["body"]
    body.box(-7.4, -12.8, -4.9, 14.8, 2.0, 1.0, "plate", "plate")
    for i in range(4):
        _claw(m, f"back_horn{i}", "body", (-4.5 + 3.0 * i, -9.0, 4.4), (-110, 0, (i - 1.5) * 10), 3.0, 1.2)
    m.decal("head", "front", M.eyes([(0.25, 0.52, 0.12, 0.09, '#ff9a2e', 1.6), (0.75, 0.52, 0.12, 0.09, '#ff9a2e', 1.6)]))
    return m


# ------------------------------------------------------------------ HINCHADO -> INCUBADORA
def brood():
    m = models.bloater()
    m.name = "brood"
    sk = M.skin('#9a8a86', '#6e4a62', '#a08a5a', '#5a2a4a', seed=131, veins=0.95)
    m.mats["skin"] = sk
    m.mats["pants"] = M.cloth('#33304a', '#18162a', seed=132, tear=0.4, under=sk)
    m.mats["pus"] = M.tumor('#8a3a5a', '#ffb07a', seed=133, glow=1.0)
    m.mats["egg"] = M.tumor('#c9a07a', '#fff0b0', seed=134, glow=0.8)
    body = m.parts["body"]
    # racimos de huevos en la barriga, la espalda y los costados
    eggs = [(-3.0, -5.0, -8.2, 1.8), (-1.2, -3.2, -8.4, 1.4), (0.8, -5.6, -8.6, 1.6), (4.0, -3.6, -7.6, 1.3),
            (-6.8, -4.0, -2.5, 1.6), (6.8, -3.0, 1.0, 1.5), (-2.0, -10.0, 3.2, 2.2), (1.5, -8.0, 4.6, 1.8),
            (3.5, -10.6, 2.0, 1.4), (-4.0, -6.0, 4.4, 1.6), (0.0, -11.8, 0.5, 1.4)]
    for (x, y, z, s) in eggs:
        body.box(x - s / 2, y - s / 2, z - s / 2, s, s, s, "egg", "egg")
    # cordones que cuelgan de la barriga con crías a medio formar
    for i, (x, rz) in enumerate([(-2.6, 12), (3.4, -10)]):
        c = m.part(f"cord{i}", "body", (x, -2.0, -7.0), (12, 0, rz))
        c.box(-0.5, 0, -0.5, 1.0, 3.5, 1.0, "guts", "gut")
        c.box(-1.2, 3.5, -1.0, 2.4, 2.0, 2.0, "egg", "egg")
    head = m.parts["head"]
    head.box(2.2, -7.4, -1.5, 2.0, 1.6, 2.0, "pus", "pus")
    m.decal("head", "front", M.eyes([(0.28, 0.5, 0.1, 0.05, '#ffb07a', 1.3), (0.72, 0.5, 0.1, 0.05, '#ffb07a', 1.3),
                                     (0.5, 0.3, 0.07, 0.04, '#ffb07a', 1.3), (0.15, 0.3, 0.05, 0.04, '#ffb07a', 1.3)]))
    return m


# ------------------------------------------------------------------ REPTANTE -> CIEMPIÉS
def centipede():
    m = models.crawler()
    m.name = "centipede"
    sk = M.skin('#6a5e58', '#4a3a4a', '#7a6a4a', '#2a1f2a', seed=141, veins=0.7)
    m.mats["skin"] = sk
    m.mats["rag"] = M.cloth('#4a3e30', '#1e1812', seed=142, tear=0.55, under=sk)
    m.mats["chitin"] = M.bone(143, '#6a5a48')
    # dos pares más de brazos a lo largo del cuerpo, como patas de insecto
    for k, z in enumerate((-0.5, 2.8), start=1):
        for side, sx in (("right", -1), ("left", 1)):
            a = m.part(f"{side}_arm{k}", "root", (sx * 4.4, 19.6, z), (0, sx * 10 * k, -sx * 55))
            a.box(-0.9, 0, -0.9, 1.8, 3.6, 1.8, "skin", f"{side}_upper")
            f = m.part(f"{side}_leg{k}fore", f"{side}_arm{k}", (0, 3.4, 0), (0, 0, sx * 30))
            f.box(-0.75, 0, -0.75, 1.5, 3.0, 1.5, "skin", f"{side}_fore")
            _claw(m, f"{side}_leg{k}claw", f"{side}_leg{k}fore", (0, 2.8, 0), (0, 0, sx * 10), 1.4, 0.5)
    # cola de vértebras más larga con púas
    prev = "vert3"
    for k in range(4, 8):
        v = m.part(f"vert{k}", prev, (0, 0, 1.5), (4, 8 - k, 0))
        v.box(-0.6, -0.5, 0, 1.2, 1.0, 1.3, "bone", "vert")
        _claw(m, f"tail_spike{k}", f"vert{k}", (0, -0.4, 0.6), (-140, 0, 0), 1.4, 0.4)
        prev = f"vert{k}"
    # placas de quitina en la espalda y pinzas junto a la boca
    body = m.parts["body"]
    for k in range(3):
        body.box(-3.5, -3.2, -5.0 + 2.8 * k, 7.0, 0.8, 2.2, "chitin", "plate")
    for side, sx in (("r", -1), ("l", 1)):
        _claw(m, f"mandible_{side}", "head", (sx * 2.8, -0.2, -6.0), (90, sx * 25, 0), 3.0, 0.8)
    m.decal("head", "front", M.eyes([(0.28, 0.6, 0.11, 0.08, '#6fffd0', 1.4), (0.72, 0.6, 0.11, 0.08, '#6fffd0', 1.4),
                                     (0.4, 0.4, 0.06, 0.05, '#6fffd0', 1.4), (0.6, 0.4, 0.06, 0.05, '#6fffd0', 1.4),
                                     (0.12, 0.42, 0.05, 0.04, '#6fffd0', 1.4), (0.88, 0.42, 0.05, 0.04, '#6fffd0', 1.4)]))
    return m


# ------------------------------------------------------------------ ALADO -> ARPÍA
def harpy():
    m = models.winged()
    m.name = "harpy"
    sk = M.skin('#4a4048', '#5a2a3a', '#5a4a50', '#2a1420', seed=151, veins=0.85)
    m.mats["skin"] = sk
    m.mats["memb"] = M.membrane(152, '#5a1f2a')
    # segundo par de alas, más pequeño, bajo el primero
    for side, sx in (("right", -1), ("left", 1)):
        w = m.part(f"{side}_wing2", "root", (sx * 1.6, 6.0, 1.8), (0, 0, sx * -25))
        w.box(-8 if sx < 0 else 0, -0.5, -0.5, 8, 1.0, 1.0, "bone", "wingbone")
        w.box(-8 if sx < 0 else 0, 0.5, 0, 8, 7.0, 0, "memb", f"{side}_memb2")
        for k in range(2):
            fb = m.part(f"{side}_wing2_finger{k}", f"{side}_wing2", (sx * (3.0 + 3.5 * k), 0.5, 0), (0, 0, sx * (10 + k * 12)))
            fb.box(-0.25, 0, -0.25, 0.5, 6.5 - k, 0.5, "bone", "wingfinger")
        # garras en los pies
        for i, x in enumerate((-0.6, 0.0, 0.6)):
            _claw(m, f"{side}_talon{i}", f"{side}_shin", (x, 6.2, -1.2), (-50 + i * 5, 0, (i - 1) * 15), 2.0, 0.4)
    # cresta de hueso
    for i in range(4):
        _claw(m, f"crest{i}", "head", (0, -6.6 + 0.2 * i, -2.0 + 1.6 * i), (-30 - i * 12, 0, 0), 2.4 - 0.3 * i, 0.7)
    m.decal("head", "front", M.eyes([(0.28, 0.6, 0.12, 0.1, '#ff3a5a', 1.5), (0.72, 0.6, 0.12, 0.1, '#ff3a5a', 1.5),
                                     (0.5, 0.42, 0.07, 0.06, '#ff3a5a', 1.5)]))
    m.game_pose = dict(m.game_pose, right_wing2=(0, 15, -20), left_wing2=(0, -15, 20))
    return m


# ------------------------------------------------------------------ ESCUPIDOR -> VOMITADOR
def vomiter():
    m = models.spitter()
    m.name = "vomiter"
    sk = M.glow_veins(M.skin('#6e7a48', '#5a4a3a', '#8a9a30', '#3a4a20', seed=161, veins=0.8), '#b8ff3a', seed=162, glow=1.0, width=0.03)
    m.mats["skin"] = sk
    m.mats["rag"] = M.cloth('#4a4a3a', '#22221a', seed=163, tear=0.5, under=sk)
    m.mats["boil"] = M.tumor('#6a8a2a', '#d8ff5a', seed=164, glow=1.0)
    # buche enorme que le cuelga de la garganta y otro en la barriga
    sac = m.parts["sac"]
    sac.box(-3.4, 1.5, -2.6, 6.8, 4.0, 5.6, "sac", "sac")
    body = m.parts["body"]
    body.box(-3.6, -8.5, -4.4, 7.2, 5.5, 2.4, "sac", "sac")
    for (x, y, z, s) in [(-2.0, -6.0, -4.9, 1.4), (1.5, -7.2, -4.9, 1.2), (0.0, -4.0, -4.7, 1.0), (3.6, -9.5, -1.0, 1.4), (-4.0, -3.0, 0.5, 1.2)]:
        body.box(x - s / 2, y - s / 2, z - s / 2, s, s, s, "boil", "boil")
    for i, (x, ln) in enumerate([(-1.8, 5.0), (-0.2, 6.5), (1.2, 4.0), (2.0, 2.6)]):
        d = m.part(f"vomit{i}", "jaw", (x, 0.9, -2.2), (-48, 0, (i - 1.5) * 4))
        d.box(-0.3, 0, -0.3, 0.6, ln, 0.6, "bile", "bile")
    m.decal("head", "front", M.eyes([(0.25, 0.6, 0.12, 0.09, '#d8ff5a', 1.5), (0.72, 0.62, 0.15, 0.12, '#d8ff5a', 1.5)]))
    return m


# ------------------------------------------------------------------ CHILLÓN -> BANSHEE
def banshee():
    m = models.screamer()
    m.name = "banshee"
    sk = M.glow_veins(M.skin('#a8b4bc', '#6f6f86', '#8a9aa8', '#3a4868', seed=171, veins=0.9), '#bfe8ff', seed=172, glow=0.9, width=0.025)
    m.mats["skin"] = sk
    m.mats["dress"] = M.cloth('#4a4a52', '#1e1e24', seed=173, tear=0.55, under=sk)
    m.mats["hair"] = M.solid('#d8dce0', 0.25, 174)
    m.mats["throat"] = M.solid('#bfe8ff', 0.2, 175, emis=1.0)
    # mandíbula aún más larga, garganta que brilla y melena blanca hasta la cintura
    jaw = m.parts["jaw"]
    jaw.box(-2.2, 4.6, -3.1, 4.4, 2.4, 0.9, "skin", "chin")
    jaw.box(-1.6, 1.8, -2.4, 3.2, 4.4, 0.4, "throat", "throat")
    for i, (x, z, ln) in enumerate([(-2.4, 3.0, 16), (0.0, 3.2, 18), (2.4, 3.0, 15), (-3.3, 0.5, 14), (3.1, 0.5, 15)]):
        side = abs(x) > 3
        h = m.part(f"mane{i}", "head", (x, -6.6, z), (10, 0, (6 if x > 0 else -6) if side else 0))
        if side:
            h.box(0, 0, -1.2, 0.2, ln, 2.4, "hair", "hair")
        else:
            h.box(-1.2, 0, 0, 2.4, ln, 0.2, "hair", "hair")
    # costillas abiertas extra
    for side in (-1, 1):
        r = m.part(f"open_rib{side + 1}3", "body", (side * 0.8, -6.2, -2.0), (0, side * 45, 0))
        r.box(0 if side > 0 else -3.0, 0, -0.35, 3.0, 0.6, 0.7, "bone", "rib")
    m.decal("head", "front", M.eyes([(0.27, 0.56, 0.13, 0.11, '#e9f4ff', 1.8), (0.73, 0.56, 0.13, 0.11, '#e9f4ff', 1.8)]))
    return m


# ------------------------------------------------------------------ ACECHADOR -> ACECHADOR ALFA
def alpha_stalker():
    m = models.stalker()
    m.name = "alpha_stalker"
    sk = M.glow_veins(M.skin('#4a3438', '#3a1f2a', '#5a3a38', '#1e0a12', seed=181, veins=0.85), '#ff2020', seed=182, glow=0.8, width=0.025)
    m.mats["skin"] = sk
    m.mats["plate"] = M.bone(183, '#a89c86')
    body = m.parts["body"]
    for k in range(4):
        body.box(-3.6, -3.4, -10.5 + 3.4 * k, 7.2, 1.0, 2.6, "plate", "plate")
    for k in range(5):
        _claw(m, f"side_spike_r{k}", "body", (-3.4, -2.0, -9.0 + 2.6 * k), (-30, 0, 55), 2.2, 0.7)
        _claw(m, f"side_spike_l{k}", "body", (3.4, -2.0, -9.0 + 2.6 * k), (-30, 0, -55), 2.2, 0.7)
    # garras de guadaña
    for side, sx in (("right", -1), ("left", 1)):
        _claw(m, f"{side}_scythe", f"{side}_fore", (sx * 1.1, 3.0, -0.6), (-72, 0, sx * -8), 6.0, 0.7)
    m.decal("head", "front", M.eyes([(0.25, 0.55, 0.1, 0.07, '#ff2020', 1.6), (0.5, 0.35, 0.07, 0.05, '#ff2020', 1.6),
                                     (0.75, 0.55, 0.1, 0.07, '#ff2020', 1.6), (0.35, 0.2, 0.05, 0.04, '#ff2020', 1.6),
                                     (0.65, 0.2, 0.05, 0.04, '#ff2020', 1.6)]))
    return m


MUTATIONS = {"walker": infested, "runner": flayed, "brute": colossus, "bloater": brood, "crawler": centipede,
             "winged": harpy, "spitter": vomiter, "screamer": banshee, "stalker": alpha_stalker}
ALL = {fn.__name__: fn for fn in MUTATIONS.values()}
