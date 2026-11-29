"""Diseño de cada zombi. Todas las cajas en unidades de modelo (1/16 bloque); grados en rotaciones."""
from engine import Model
import mats as M

# ------------------------------------------------------------------ piezas reutilizables
def fingers(m, parent, n, y, x0, x1, z, length, thick, curl, mat, tag, spread=6):
    for i in range(n):
        x = x0 + (x1 - x0) * (i / max(1, n - 1))
        p = m.part(f"{parent}_f{i}", parent, (x, y, z), (curl + (i % 2) * 8, 0, (i - (n - 1) / 2) * spread))
        p.box(-thick / 2, 0, -thick / 2, thick, length + (0.5 if i in (1, 2) else 0), thick, mat, tag)


def humanoid_arm(m, side, pivot, rest, upper, fore, elbow, hand, skin, sleeve=None, finger_len=3.0, n_fingers=4,
                 claw_tag="claw", bone_fore=False, wrist=10, finger_w=0.6, root="root", name=None):
    """upper/fore: (ancho, largo, fondo). side: 'right' o 'left'."""
    name = name or f"{side}_arm"
    a = m.part(name, root, pivot, rest)
    uw, ul, ud = upper
    a.box(-uw / 2, -1.5, -ud / 2, uw, ul, ud, sleeve or skin, f"{side}_upper")
    f = m.part(f"{side}_fore", name, (0, ul - 2.0, 0), (elbow, 0, 0))
    fw, fl, fd = fore
    if bone_fore:
        f.box(-fw / 2, 0, -fd / 2, fw, fl * 0.45, fd, skin, f"{side}_fore")
        f.box(-fw / 2 + 0.2, fl * 0.45, -0.4, 0.75, fl * 0.6, 0.75, "bone", "bone")
        f.box(fw / 2 - 0.95, fl * 0.45, -0.2, 0.75, fl * 0.6, 0.75, "bone", "bone")
        f.box(-fw / 2 + 0.2, fl * 0.45, -fd / 2 + 0.2, fw - 0.4, 1.0, fd - 0.4, "flesh", "stump")
    else:
        f.box(-fw / 2, 0, -fd / 2, fw, fl, fd, skin, f"{side}_fore")
    hw, hl, hd = hand
    h = m.part(f"{side}_hand", f"{side}_fore", (0, fl - 0.3, 0), (wrist, 0, 0))
    h.box(-hw / 2, 0, -hd / 2, hw, hl, hd, skin, f"{side}_hand")
    fingers(m, f"{side}_hand", n_fingers, hl - 0.3, -hw / 2 + 0.4, hw / 2 - 0.4, -hd / 2 + finger_w / 2 + 0.05, finger_len, finger_w, 18, skin, claw_tag)
    return a


def humanoid_leg(m, side, pivot, rest, thigh, shin, knee, foot, pants, skin_or_boot, foot_mat=None, root="root", name=None):
    name = name or f"{side}_leg"
    l = m.part(name, root, pivot, rest)
    tw, tl, td = thigh
    l.box(-tw / 2, 0, -td / 2, tw, tl, td, pants, f"{side}_thigh")
    s = m.part(f"{side}_shin", name, (0, tl - 0.5, 0), (knee, 0, 0))
    sw, sl, sd = shin
    s.box(-sw / 2, 0, -sd / 2, sw, sl, sd, skin_or_boot, f"{side}_shin")
    fw, fh, fd = foot
    s.box(-fw / 2, sl - fh, -sd / 2 - (fd - sd), fw, fh, fd, foot_mat or skin_or_boot, f"{side}_foot")
    return l


ZOMBIE_ARMS = {"right_arm": (-80, 0, 3), "left_arm": (-80, 0, -3)}

# ------------------------------------------------------------------ ERRANTE
def walker():
    m = Model("walker", humanoid=True, scale=1.0)
    skin = "skin"
    m.mats = {
        "skin": M.skin('#6b7560', '#5d4a5a', '#8a8150', '#2f3a4a', seed=1),
        "shirt": M.cloth('#a39a84', '#5e5646', seed=2, tear=0.33, under=M.skin('#6b7560', '#5d4a5a', '#8a8150', '#2f3a4a', seed=1)),
        "pants": M.cloth('#3b4250', '#1f232b', seed=3, tear=0.22, under=M.skin('#6b7560', '#5d4a5a', '#8a8150', '#2f3a4a', seed=1)),
        "boot": M.solid('#2b221b', 0.12, 4),
        "bone": M.bone(5), "flesh": M.flesh(6), "mold": M.mold(7),
        "teeth": M.bone(8, '#cfc39a'),
    }
    # torso encorvado: pivote en la cadera
    body = m.part("body", "root", (0, 11.5, 1.0), (24, 0, 0))
    body.box(-3.5, -5.5, -2.0, 7, 5.5, 4, "shirt", "waist")
    body.box(-4.5, -12.0, -2.5, 9, 6.5, 5, "shirt", "chest")
    body.box(-1.5, -14.0, -1.6, 3, 2.5, 3, skin, "neck")
    for k in range(5):  # vértebras marcadas en la joroba
        body.box(-0.75, -11.0 + 2.0 * k, 2.3 + (0.3 if k % 2 else 0), 1.5, 1.0, 0.8, "bone", "spine")
    for k in range(3):  # costillas al aire en el costado izquierdo
        body.box(3.6, -10.5 + 1.4 * k, -2.0, 1.2, 0.5, 3.6, "bone", "rib")
    flap = m.part("shirt_flap", "body", (1.0, -0.2, -2.0), (-8, 0, 10))
    flap.box(-1.5, 0, -0.25, 3, 4, 0.25, "shirt", "flap")
    moho = m.part("mold_growth", "body", (-3.5, -12.0, 0), (0, 0, -15))
    moho.box(-1.5, -1.5, -2.0, 3, 1.5, 3.5, "mold", "mold")
    moho.box(-0.5, -2.5, -1.0, 2, 1.0, 2, "mold", "mold")

    # cabeza caída hacia delante e inclinada
    head = m.part("head", "root", (0, -1.0, -4.8), (6, 0, -14))
    head.box(-3.5, -8.0, -3.5, 7, 6, 7, skin, "head")
    head.box(-3.0, -2.0, -3.3, 6, 1.6, 6, skin, "cheek")
    head.box(-3.4, -5.5, -3.9, 3.0, 0.9, 0.6, skin, "brow")
    head.box(0.6, -5.3, -3.8, 2.8, 0.8, 0.5, skin, "brow")
    head.box(1.0, -9.2, -2.0, 2.5, 1.2, 3, "mold", "mold")
    head.box(2.2, -8.6, 0.5, 1.6, 2.0, 1.6, "mold", "mold")
    m.part("hat", "root")
    jaw = m.part("jaw", "head", (0, -0.8, -0.5), (32, 0, 6))
    jaw.box(-2.5, 0, -3.2, 5, 1.4, 3.6, skin, "jaw")
    m.decal("head", "front", M.eyes([(0.28, 0.62, 0.11, 0.08, '#e8f07a', 1.2), (0.72, 0.6, 0.12, 0.09, None, 0)]))
    m.decal("cheek", "front", M.mouth(0.12, 0.88, 0.0, 0.9, seed=3, lower=False))
    m.decal("cheek", "front", M.nose_hole(0.5, 0.1, 0.05))
    m.decal("jaw", "top", M.mouth(0.08, 0.92, 0.0, 0.35, seed=4))
    m.decal("jaw", "back", M.mouth(0.05, 0.95, 0.0, 0.6, seed=5))

    humanoid_arm(m, "right", (-5.6, 1.0, -3.4), (0, 0, 6), (3, 6.5, 3), (2.5, 6, 2.5), 22, (3, 2, 2), skin, sleeve="shirt", finger_len=3.2)
    humanoid_arm(m, "left", (5.6, 1.2, -3.4), (10, 0, -4), (3, 6.5, 3), (2.5, 6.5, 2.5), 14, (3, 2, 2), skin, finger_len=3.5, bone_fore=True)
    humanoid_leg(m, "right", (-2.0, 11.0, 0.5), (-6, 0, 3), (3.6, 6.5, 3.6), (3.2, 7.0, 3.2), 12, (3.6, 1.6, 5.0), "pants", "pants", "boot")
    humanoid_leg(m, "left", (2.0, 11.0, 0.5), (-2, 0, -2), (3.6, 6.5, 3.6), (3.2, 7.0, 3.2), 6, (3.6, 1.6, 5.0), "pants", skin, "skin")

    # pecho abierto: costillas por delante de la cavidad
    for k in range(4):
        rib = m.part(f"chest_rib{k}", "body", (0, -10.6 + 1.25 * k, -2.6), (0, 0, (k % 2) * 4 - 2))
        rib.box(-2.6 + (k % 2) * 0.3, 0, -0.6, 5.0 - (k % 2) * 0.6, 0.55, 0.8, "bone", "rib")
    m.wound((0.0, -8.6, -2.5), 2.6, "flesh", stretch=(1.0, 1.4, 1.0), part="body")   # cavidad del pecho
    m.wound((4.5, -4.0, 0.0), 1.9, "flesh", part="body")          # costado izquierdo
    m.wound((0.0, -6.0, 2.5), 2.0, "flesh", stretch=(1.4, 1, 1), part="body")   # espalda
    m.wound((-3.2, -6.0, -2.5), 1.5, "bone", part="head")         # sien derecha con hueso
    m.wound((3.5, -2.2, -2.0), 1.2, "flesh", stretch=(0.8, 0.8, 1.6), part="head")  # mejilla rajada
    m.wound((0.5, 3.5, -1.8), 1.5, "flesh", part="left_leg")      # muslo
    m.wound((0.0, 0.5, -1.5), 1.3, "flesh", part="right_arm")     # hombro
    m.blood((0.0, -1.0, -3.5), 3.0, 0.95, part="head")       # boca y barbilla
    m.blood((0.0, -11.0, -2.5), 3.5, 0.7, part="body")       # pecho
    m.blood((0.0, 1.0, 0.0), 3.0, 0.85, part="right_hand")   # manos
    m.blood((0.0, 1.0, 0.0), 3.0, 0.85, part="left_hand")
    m.game_pose = ZOMBIE_ARMS
    return m




# ------------------------------------------------------------------ CORREDOR
def runner():
    m = Model("runner", humanoid=True, scale=1.0)
    sk = M.skin('#9b9478', '#6e5a62', '#b0a46a', '#3b4658', seed=21, veins=0.7)
    m.mats = {"skin": sk, "bone": M.bone(22), "flesh": M.flesh(23),
              "rag": M.cloth('#4e4436', '#231d16', seed=24, tear=0.3, under=sk), "teeth": M.bone(25, '#e0d6b0')}
    body = m.part("body", "root", (0, 11.5, 1.0), (34, 0, 0))
    body.box(-2.75, -5.0, -1.5, 5.5, 5.0, 3, "skin", "waist")
    body.box(-3.5, -11.0, -2.0, 7, 6.0, 4, "skin", "chest")
    body.box(-1.0, -13.5, -1.0, 2, 2.6, 2, "skin", "neck")
    body.box(-0.5, -11.0, -2.3, 1, 5.5, 0.4, "bone", "sternum")
    for side in (-1, 1):
        for k in range(4):
            x0 = 0.6 if side > 0 else -3.4
            body.box(x0, -10.6 + 1.3 * k, -2.35, 2.8, 0.55, 0.5, "bone", "rib")
    for k in range(6):
        body.box(-0.6, -11.5 + 1.9 * k, 1.8, 1.2, 1.0, 0.9, "bone", "spine")
    body.box(-3.0, -1.6, -1.7, 6, 2.0, 3.4, "rag", "rag")
    flap = m.part("rag_flap", "body", (-1.0, 0.3, -1.7), (-6, 0, -8))
    flap.box(-1.5, 0, -0.2, 3, 4.5, 0.2, "rag", "flap")
    hp = m.world("body", (0, -13.3, -0.3))
    head = m.part("head", "root", (hp[0], hp[1] + 0.4, hp[2] - 0.8), (10, 0, 9))
    head.box(-3.0, -6.6, -3.2, 6, 5.6, 6.2, "skin", "head")
    head.box(-2.6, -1.2, -3.4, 5.2, 1.6, 5.4, "skin", "cheek")
    head.box(-3.1, -4.9, -3.7, 2.6, 0.8, 0.6, "skin", "brow")
    head.box(0.5, -4.9, -3.7, 2.6, 0.8, 0.6, "skin", "brow")
    m.part("hat", "root")
    jaw = m.part("jaw", "head", (0, 0.2, -0.6), (24, 0, -5))
    jaw.box(-2.3, 0, -2.9, 4.6, 1.2, 3.3, "skin", "jaw")
    m.decal("head", "front", M.eyes([(0.27, 0.66, 0.12, 0.08, '#ff3b2a', 1.3), (0.73, 0.66, 0.12, 0.08, '#ff3b2a', 1.3)]))
    m.decal("cheek", "front", M.mouth(0.05, 0.95, 0.0, 1.0, seed=7, lower=False, gums='#3a0b0b'))
    m.decal("head", "front", M.nose_hole(0.5, 0.86, 0.05))
    m.decal("jaw", "top", M.mouth(0.05, 0.95, 0.0, 0.4, seed=8))
    m.decal("jaw", "back", M.mouth(0.05, 0.95, 0.0, 0.7, seed=9))
    sp = m.world("body", (0, -10.5, 0))
    humanoid_arm(m, "right", (sp[0] - 4.6, sp[1], sp[2]), (0, 0, 4), (2.2, 6.8, 2.2), (2.0, 7.5, 2.0), 18, (2.4, 1.6, 1.6), "skin",
                 finger_len=4.6, finger_w=0.5)
    humanoid_arm(m, "left", (sp[0] + 4.6, sp[1], sp[2]), (6, 0, -4), (2.2, 6.8, 2.2), (2.0, 7.5, 2.0), 24, (2.4, 1.6, 1.6), "skin",
                 finger_len=4.6, finger_w=0.5)
    humanoid_leg(m, "right", (-1.7, 11.0, 0.8), (-10, 0, 4), (2.6, 6.6, 2.6), (2.2, 7.3, 2.2), 18, (2.4, 1.2, 4.2), "skin", "skin")
    humanoid_leg(m, "left", (1.7, 11.0, 0.8), (-2, 0, -3), (2.6, 6.6, 2.6), (2.2, 7.3, 2.2), 8, (2.4, 1.2, 4.2), "skin", "skin")
    m.wound((0.0, -6.0, -1.0), 1.6, "bone", part="head")          # cuero cabelludo arrancado
    m.wound((-3.0, -3.5, 0.0), 1.4, "flesh", part="head")
    m.wound((2.0, -3.0, -1.5), 1.6, "flesh", part="body")         # tripa
    m.wound((0.0, 2.0, 0.0), 1.2, "flesh", part="left_fore")
    m.wound((0.0, 3.0, -1.0), 1.3, "flesh", part="right_shin")
    m.blood((0.0, -0.5, -3.5), 3.0, 0.9, part="head")
    m.blood((0.0, 1.0, 0.0), 2.6, 0.9, part="right_hand")
    m.blood((0.0, 1.0, 0.0), 2.6, 0.9, part="left_hand")
    m.blood((0.0, -9.0, -2.0), 3.0, 0.6, part="body")
    m.game_pose = ZOMBIE_ARMS
    return m


# ------------------------------------------------------------------ BRUTO
def brute():
    m = Model("brute", humanoid=True, scale=1.3)
    sk = M.skin('#5f6662', '#4d3f4a', '#6e6a4c', '#26303c', seed=31, veins=0.6)
    m.mats = {"skin": sk, "bone": M.bone(32), "flesh": M.flesh(33), "mold": M.mold(34),
              "pants": M.cloth('#4a3a2c', '#211912', seed=35, tear=0.35, under=sk), "teeth": M.bone(36, '#d6c99c'),
              "nail": M.solid('#2b2622', 0.1, 37)}
    body = m.part("body", "root", (0, 12.5, 1.5), (30, 0, 0))
    body.box(-5.0, -5.0, -3.5, 10, 5.0, 7, "skin", "belly")
    body.box(-7.0, -12.5, -4.5, 14, 7.5, 9, "skin", "chest")
    body.box(-5.0, -14.5, 0.0, 10, 4.0, 5.5, "mold", "hump")
    body.box(-5.2, -1.0, -3.8, 10.4, 2.5, 7.6, "pants", "belt")
    for i, (x, rz) in enumerate([(-3.5, -20), (-0.6, 0), (2.4, 18), (-2.0, -8), (1.2, 10)]):
        sp = m.part(f"spike{i}", "body", (x, -13.5 + (i // 3) * 2.5, 3.0 + (i // 3) * 0.5), (-25 - (i // 3) * 20, 0, rz))
        sp.box(-0.7, -4.5 + (i % 2), -0.7, 1.4, 4.5 - (i % 2), 1.4, "bone", "spike")
    for side in (-1, 1):
        pl = m.part(f"plate{side + 1}", "body", (side * 6.0, -12.5, -0.5), (0, 0, side * 18))
        pl.box(-2.5, -1.5, -3.0, 5, 1.6, 6, "mold", "plate")
    hp = m.world("body", (0, -11.0, -4.5))
    head = m.part("head", "root", (hp[0], hp[1] + 1.5, hp[2] - 1.0), (-4, 0, 0))
    head.box(-3.0, -5.5, -3.0, 6, 5.0, 6, "skin", "head")
    head.box(-3.2, -4.1, -3.5, 6.4, 1.0, 0.8, "skin", "brow")
    m.part("hat", "root")
    jaw = m.part("jaw", "head", (0, -0.8, 0.0), (8, 0, 0))
    jaw.box(-3.4, 0, -3.8, 6.8, 2.2, 4.4, "skin", "jaw")
    for x in (-2.6, 1.8):
        jaw.box(x, -1.6, -3.7, 0.8, 1.6, 0.8, "teeth", "tusk")
    m.decal("head", "front", M.eyes([(0.25, 0.52, 0.11, 0.08, '#ffb52e', 1.3), (0.75, 0.52, 0.11, 0.08, '#ffb52e', 1.3)]))
    m.decal("head", "front", M.nose_hole(0.5, 0.78, 0.06))
    m.decal("jaw", "top", M.mouth(0.05, 0.95, 0.0, 0.5, seed=11))
    m.decal("jaw", "front", M.mouth(0.08, 0.92, 0.0, 0.35, seed=12, lower=False))
    sp = m.world("body", (0, -11.0, 0))
    # brazo derecho monstruoso con espolones de hueso
    humanoid_arm(m, "right", (sp[0] - 9.0, sp[1] + 0.5, sp[2] - 0.5), (0, 0, 8), (6, 7.5, 6), (7, 8.0, 7), 16, (6.5, 3.5, 5.5), "skin",
                 finger_len=3.0, n_fingers=3, finger_w=1.5)
    for i in range(3):
        b = m.part(f"arm_spike{i}", "right_fore", (-3.5, 1.5 + i * 2.4, 0.5), (0, 0, 55 + i * 5))
        b.box(-0.5, -3.0, -0.5, 1.0, 3.0, 1.0, "bone", "spike")
    humanoid_arm(m, "left", (sp[0] + 7.6, sp[1] + 1.0, sp[2] - 0.5), (6, 0, -6), (4.4, 7.0, 4.4), (4.2, 7.5, 4.2), 20, (4.2, 2.4, 3.2), "skin",
                 finger_len=2.8, n_fingers=4, finger_w=1.0)
    humanoid_leg(m, "right", (-3.4, 12.5, 1.5), (-6, 0, 4), (5.0, 5.5, 5.0), (4.6, 6.6, 4.6), 10, (5.0, 1.6, 6.8), "pants", "skin")
    humanoid_leg(m, "left", (3.4, 12.5, 1.5), (-2, 0, -3), (5.0, 5.5, 5.0), (4.6, 6.6, 4.6), 6, (5.0, 1.6, 6.8), "pants", "skin")
    m.wound((-2.5, -9.0, -4.5), 2.4, "flesh", part="body")
    m.wound((4.0, -7.0, -4.5), 1.8, "bone", part="body")
    m.wound((-7.0, -8.0, 0.0), 2.0, "flesh", part="body")
    m.wound((0.0, 2.0, -3.0), 2.4, "flesh", stretch=(1, 1.4, 1), part="right_arm")
    m.wound((0.0, 3.0, 0.0), 1.6, "flesh", part="left_fore")
    m.wound((2.0, -3.0, 0.0), 1.3, "flesh", part="head")
    m.blood((0.0, 0.5, -3.5), 3.5, 0.9, part="head")
    m.blood((0.0, 2.0, 0.0), 4.5, 0.9, part="right_hand")
    m.blood((0.0, 1.0, 0.0), 3.0, 0.8, part="left_hand")
    m.game_pose = ZOMBIE_ARMS
    return m


# ------------------------------------------------------------------ HINCHADO
def bloater():
    m = Model("bloater", humanoid=True, scale=1.15)
    sk = M.skin('#a3a36e', '#7a5a70', '#7e8e45', '#4d6a3a', seed=41, veins=0.85)
    m.mats = {"skin": sk, "bone": M.bone(42), "flesh": M.flesh(43), "guts": M.guts(44), "pus": M.pustule(45),
              "pants": M.cloth('#3a4458', '#1c2230', seed=46, tear=0.3, under=sk), "teeth": M.bone(47, '#c9bd8c')}
    body = m.part("body", "root", (0, 12.0, 0.5), (8, 0, 0))
    body.box(-6.0, -9.0, -6.0, 12, 8.5, 10.5, "skin", "belly")
    body.box(-5.0, -8.0, -7.5, 10, 6.5, 1.5, "skin", "belly_front")
    body.box(-7.0, -7.5, -4.5, 1.0, 6.0, 7.5, "skin", "belly_side")
    body.box(6.0, -7.5, -4.5, 1.0, 6.0, 7.5, "skin", "belly_side")
    body.box(-4.0, -1.0, -5.0, 8.0, 1.2, 8.0, "skin", "belly_low")
    body.box(-4.5, -13.0, -3.0, 9, 4.5, 5.5, "skin", "chest")
    body.box(-4.4, -1.2, -3.2, 8.8, 2.4, 6.4, "pants", "belt")
    for i, (x, y, z, s) in enumerate([(2.0, -6.5, -8.5, 2.2), (-4.0, -4.0, -8.3, 1.6), (6.4, -5.0, -2.0, 2.0), (-6.6, -6.0, 0.0, 1.8),
                                      (-1.0, -9.6, -4.0, 1.5), (3.5, -2.8, -7.2, 1.2), (-2.5, -7.0, 4.0, 2.0), (4.0, -11.5, -2.5, 1.2)]):
        body.box(x - s / 2, y - s / 2, z - s / 2 + (0.3 if z < 0 else -0.3), s, s, s, "pus", "pus")
    for i in range(3):
        g = m.part(f"gut{i}", "body" if i == 0 else f"gut{i - 1}", (-0.5, -1.2, -6.8) if i == 0 else (0, 2.6, 0), (15 if i == 0 else 20, 0, 10 - i * 12))
        g.box(-0.9, 0, -0.9, 1.8, 3.0, 1.8, "guts", "gut")
    g2 = m.part("gut_b", "body", (1.6, -1.2, -6.5), (8, 0, -6))
    g2.box(-0.7, 0, -0.7, 1.4, 4.5, 1.4, "guts", "gut")
    hp = m.world("body", (0, -12.8, -0.5))
    head = m.part("head", "root", (hp[0], hp[1] + 0.8, hp[2] - 0.6), (4, 0, 6))
    head.box(-3.5, -6.5, -3.5, 7, 6.5, 7, "skin", "head")
    head.box(-3.9, -3.2, -3.0, 7.8, 2.6, 5.5, "skin", "cheek")
    m.part("hat", "root")
    jaw = m.part("jaw", "head", (0, -0.3, -0.2), (18, 0, 0))
    jaw.box(-2.6, 0, -3.3, 5.2, 1.2, 3.6, "skin", "jaw")
    m.decal("head", "front", M.eyes([(0.28, 0.5, 0.1, 0.05, '#cfff4a', 1.2), (0.72, 0.5, 0.1, 0.05, '#cfff4a', 1.2)]))
    m.decal("head", "front", M.mouth(0.2, 0.8, 0.82, 1.0, seed=13, lower=False))
    m.decal("jaw", "top", M.mouth(0.1, 0.9, 0.0, 0.4, seed=14))
    sp = m.world("body", (0, -12.0, 0))
    humanoid_arm(m, "right", (sp[0] - 6.4, sp[1] + 0.5, sp[2]), (0, 0, 14), (3.0, 5.0, 3.0), (2.6, 4.8, 2.6), 12, (2.6, 1.6, 2.0), "skin", finger_len=2.2)
    humanoid_arm(m, "left", (sp[0] + 6.4, sp[1] + 0.5, sp[2]), (0, 0, -14), (3.0, 5.0, 3.0), (2.6, 4.8, 2.6), 16, (2.6, 1.6, 2.0), "skin", finger_len=2.2)
    humanoid_leg(m, "right", (-2.9, 12.0, 0.5), (-4, 0, 3), (4.6, 5.6, 4.6), (4.0, 6.6, 4.0), 6, (4.2, 1.4, 5.6), "pants", "skin")
    humanoid_leg(m, "left", (2.9, 12.0, 0.5), (-2, 0, -3), (4.6, 5.6, 4.6), (4.0, 6.6, 4.0), 4, (4.2, 1.4, 5.6), "pants", "skin")
    m.wound((0.0, -1.5, -7.6), 2.2, "flesh", stretch=(1.3, 1, 1), part="body")   # boquete de donde salen las tripas
    m.wound((-4.5, -9.0, -4.0), 1.5, "flesh", part="body")
    m.wound((3.0, -4.0, -3.5), 1.2, "flesh", part="head")
    m.blood((0.0, 0.0, -3.5), 2.6, 0.7, part="head")
    m.blood((0.0, -2.0, -7.5), 4.0, 0.6, part="body")
    m.game_pose = ZOMBIE_ARMS
    return m


# ------------------------------------------------------------------ ESCUPIDOR (mutación)
def spitter():
    m = Model("spitter", humanoid=True, scale=1.0)
    sk = M.skin('#7d8456', '#6a4e5e', '#9c9a3c', '#3c4d33', seed=51, veins=0.75)
    m.mats = {"skin": sk, "bone": M.bone(52), "flesh": M.flesh(53),
              "sac": M.skin('#b6c44a', '#d6c93a', '#7f9a30', '#5a7a2a', seed=54, veins=0.9),
              "bile": M.solid('#b8ff3a', 0.15, 55, emis=1.0),
              "rag": M.cloth('#5c5a4a', '#2a281e', seed=56, tear=0.4, under=sk), "teeth": M.bone(57, '#d2c890')}
    body = m.part("body", "root", (0, 11.5, 1.0), (28, 0, 0))
    body.box(-3.0, -5.0, -1.8, 6, 5.0, 3.6, "rag", "waist")
    body.box(-4.0, -11.0, -2.2, 8, 6.0, 4.4, "rag", "chest")
    for k in range(5):
        body.box(-0.6, -11.0 + 2.0 * k, 2.0, 1.2, 1.0, 0.8, "bone", "spine")
    n1 = m.part("neck1", "body", (0, -11.0, -0.5), (12, 0, 0))
    n1.box(-1.4, -3.5, -1.4, 2.8, 3.8, 2.8, "skin", "neck")
    n2 = m.part("neck2", "neck1", (0, -3.3, 0), (16, 0, 6))
    n2.box(-1.2, -3.5, -1.2, 2.4, 3.8, 2.4, "skin", "neck")
    n3 = m.part("neck3", "neck2", (0, -3.3, 0), (10, 0, -8))
    n3.box(-1.1, -3.0, -1.1, 2.2, 3.3, 2.2, "skin", "neck")
    hp = m.world("neck3", (0, -3.0, 0))
    head = m.part("head", "root", (hp[0], hp[1] + 1.2, hp[2] + 0.6), (-14, 0, -10))
    head.box(-3.0, -6.0, -3.2, 6, 5.0, 6, "skin", "head")
    head.box(-2.6, -1.0, -3.0, 5.2, 1.0, 5.2, "skin", "cheek")
    sac = m.part("sac", "head", (0, 0.0, 0.0), (10, 0, 0))
    sac.box(-2.8, 0.0, -2.0, 5.6, 4.2, 4.8, "sac", "sac")
    sac.box(-2.0, 3.8, -1.4, 4.0, 1.4, 3.6, "sac", "sac_low")
    m.part("hat", "root")
    jaw = m.part("jaw", "head", (0, -0.2, -0.8), (42, 0, 0))
    jaw.box(-2.4, 0, -3.0, 4.8, 1.0, 3.2, "skin", "jaw")
    for i, (x, ln) in enumerate([(-1.0, 3.0), (0.6, 4.5), (1.4, 2.2)]):
        d = m.part(f"drool{i}", "jaw", (x, 0.8, -2.6), (-42, 0, 0))
        d.box(-0.25, 0, -0.25, 0.5, ln, 0.5, "bile", "bile")
    m.decal("head", "front", M.eyes([(0.25, 0.6, 0.1, 0.07, '#d4ff3a', 1.3), (0.72, 0.62, 0.13, 0.1, '#d4ff3a', 1.3)]))
    m.decal("cheek", "front", M.mouth(0.05, 0.95, 0.0, 1.0, seed=15, lower=False))
    m.decal("jaw", "top", M.mouth(0.05, 0.95, 0.0, 0.5, seed=16))
    m.decal("head", "front", M.nose_hole(0.5, 0.86, 0.05))
    sp = m.world("body", (0, -10.5, 0))
    humanoid_arm(m, "right", (sp[0] - 5.2, sp[1], sp[2]), (0, 0, 6), (2.6, 6.5, 2.6), (2.3, 6.5, 2.3), 20, (2.6, 1.8, 1.8), "skin", finger_len=3.4)
    humanoid_arm(m, "left", (sp[0] + 5.2, sp[1], sp[2]), (8, 0, -6), (2.6, 6.5, 2.6), (2.3, 6.5, 2.3), 26, (2.6, 1.8, 1.8), "skin", finger_len=3.4,
                 bone_fore=True)
    humanoid_leg(m, "right", (-1.8, 11.0, 0.8), (-8, 0, 3), (3.0, 6.6, 3.0), (2.6, 7.3, 2.6), 14, (2.8, 1.2, 4.4), "rag", "skin")
    humanoid_leg(m, "left", (1.8, 11.0, 0.8), (-2, 0, -2), (3.0, 6.6, 3.0), (2.6, 7.3, 2.6), 8, (2.8, 1.2, 4.4), "rag", "skin")
    m.wound((0.0, -1.5, -1.2), 1.2, "flesh", part="neck2")
    m.wound((1.5, -8.0, -2.2), 2.0, "flesh", part="body")
    m.wound((-2.0, -4.5, 0.0), 1.3, "bone", part="head")
    m.blood((0.0, 0.5, -3.0), 2.5, 0.6, part="head")
    m.game_pose = ZOMBIE_ARMS
    return m


# ------------------------------------------------------------------ CHILLÓN (mutación)
def screamer():
    m = Model("screamer", humanoid=True, scale=1.0)
    sk = M.skin('#b5b0a6', '#7f6f7a', '#9aa0a8', '#4a5468', seed=61, veins=0.8)
    m.mats = {"skin": sk, "bone": M.bone(62), "flesh": M.flesh(63), "hair": M.solid('#15120f', 0.2, 64),
              "dress": M.cloth('#6b6660', '#2c2925', seed=65, tear=0.45, under=sk), "teeth": M.bone(66, '#e6dcc0')}
    body = m.part("body", "root", (0, 11.0, 1.0), (18, 0, 0))
    body.box(-3.0, -5.5, -1.7, 6, 5.5, 3.4, "dress", "waist")
    body.box(-3.6, -12.0, -2.0, 7.2, 6.5, 4.0, "skin", "chest")
    body.box(-1.0, -15.0, -1.0, 2, 3.4, 2, "skin", "neck")
    # costillas abiertas hacia fuera, como puertas
    for side in (-1, 1):
        for k in range(3):
            r = m.part(f"open_rib{side + 1}{k}", "body", (side * 0.8, -11.0 + 1.6 * k, -2.0), (0, side * 38, 0))
            r.box(0 if side > 0 else -3.2, 0, -0.35, 3.2, 0.6, 0.7, "bone", "rib")
    skirt = m.part("skirt", "body", (0, -0.5, 0), (-10, 0, 0))
    skirt.box(-3.4, 0, -2.0, 6.8, 5.5, 4.0, "dress", "skirt")
    hp = m.world("body", (0, -14.8, 0))
    head = m.part("head", "root", (hp[0], hp[1] + 0.4, hp[2] - 0.3), (-8, 0, 0))
    head.box(-3.0, -7.0, -3.0, 6, 5.0, 6, "skin", "head")
    head.box(-3.0, -2.0, -2.2, 6, 2.0, 5.2, "skin", "cheek")
    for i, (x, z, ln) in enumerate([(-3.2, -1.0, 9), (-3.2, 1.5, 11), (3.0, -0.8, 10), (3.0, 1.6, 12), (-1.5, 3.1, 12), (1.0, 3.1, 13)]):
        side_plane = abs(x) > 2
        hpart = m.part(f"hair{i}", "head", (x, -6.8, z), (8 if not side_plane else 4, 0, (8 if x > 0 else -8) if side_plane else 0))
        if side_plane:
            hpart.box(0, 0, -1.2, 0.2, ln, 2.6, "hair", "hair")
        else:
            hpart.box(-1.4, 0, 0, 2.8, ln, 0.2, "hair", "hair")
    head.box(-3.2, -7.3, -3.0, 6.4, 0.6, 6.4, "hair", "scalp")
    m.part("hat", "root")
    jaw = m.part("jaw", "head", (0, -1.0, 0.4), (30, 0, 0))
    jaw.box(-2.8, 0, -3.6, 5.6, 1.6, 4.2, "skin", "jaw")
    jaw.box(-2.5, 1.6, -3.3, 5.0, 3.0, 1.0, "skin", "chin")   # mandíbula estirada hasta el pecho
    m.decal("head", "front", M.eyes([(0.27, 0.56, 0.13, 0.11, None, 0), (0.73, 0.56, 0.13, 0.11, None, 0)]))
    m.decal("head", "front", M.eyes([(0.27, 0.58, 0.05, 0.05, '#e9f4ff', 1.5), (0.73, 0.58, 0.05, 0.05, '#e9f4ff', 1.5)]))
    m.decal("cheek", "front", M.mouth(0.02, 0.98, 0.0, 1.0, seed=17, lower=False, gums='#4a0b0b'))
    m.decal("jaw", "top", M.mouth(0.02, 0.98, 0.0, 0.9, seed=18))
    m.decal("jaw", "back", M.mouth(0.02, 0.98, 0.0, 1.0, seed=19))
    m.decal("chin", "back", M.mouth(0.02, 0.98, 0.0, 1.0, seed=20, teeth='#3a0b0b'))
    sp = m.world("body", (0, -11.5, 0))
    humanoid_arm(m, "right", (sp[0] - 4.6, sp[1], sp[2]), (0, 0, 5), (2.2, 7.2, 2.2), (2.0, 8.0, 2.0), 10, (2.4, 1.6, 1.6), "skin", finger_len=4.8, finger_w=0.5)
    humanoid_arm(m, "left", (sp[0] + 4.6, sp[1], sp[2]), (0, 0, -5), (2.2, 7.2, 2.2), (2.0, 8.0, 2.0), 10, (2.4, 1.6, 1.6), "skin", finger_len=4.8, finger_w=0.5)
    humanoid_leg(m, "right", (-1.6, 11.0, 0.8), (-4, 0, 2), (2.6, 6.8, 2.6), (2.2, 7.4, 2.2), 6, (2.4, 1.2, 4.0), "skin", "skin")
    humanoid_leg(m, "left", (1.6, 11.0, 0.8), (-2, 0, -2), (2.6, 6.8, 2.6), (2.2, 7.4, 2.2), 4, (2.4, 1.2, 4.0), "skin", "skin")
    m.wound((0.0, -8.6, -2.0), 2.2, "flesh", stretch=(0.8, 1.5, 1), part="body")    # pecho abierto
    m.wound((-3.0, -1.0, -1.0), 1.4, "flesh", stretch=(0.6, 0.6, 1.6), part="head")  # mejillas rajadas
    m.wound((3.0, -1.0, -1.0), 1.4, "flesh", stretch=(0.6, 0.6, 1.6), part="head")
    m.blood((0.0, 2.0, -3.0), 3.0, 0.8, part="jaw")
    m.blood((0.0, -12.0, -2.0), 3.0, 0.6, part="body")
    m.game_pose = ZOMBIE_ARMS
    return m


# ------------------------------------------------------------------ REPTANTE
def crawler():
    m = Model("crawler", humanoid=False, scale=1.0)
    sk = M.skin('#6f7863', '#5a4656', '#8a8350', '#2f3b4a', seed=71)
    m.mats = {"skin": sk, "bone": M.bone(72), "flesh": M.flesh(73), "guts": M.guts(74),
              "rag": M.cloth('#5a4e3e', '#262019', seed=75, tear=0.4, under=sk), "teeth": M.bone(76, '#d4c99e')}
    body = m.part("body", "root", (0, 20.6, 0.5), (4, 0, 0))
    body.box(-4.5, -2.6, -5.5, 9, 5.0, 8.5, "rag", "chest")
    body.box(-3.6, -2.2, 3.0, 7.2, 4.0, 2.0, "flesh", "stump")
    for k in range(4):
        v = m.part(f"vert{k}", "body" if k == 0 else f"vert{k - 1}", (0, -0.6, 4.6) if k == 0 else (0, 0, 1.5), (8, 6 - k * 4, 0))
        v.box(-0.7, -0.6, 0, 1.4, 1.2, 1.4, "bone", "vert")
    for k in range(3):
        g = m.part(f"gut{k}", "body" if k == 0 else f"gut{k - 1}", (1.2, 1.0, 4.4) if k == 0 else (0, 0, 2.6), (-6 + k * 6, -20 + k * 18, 0))
        g.box(-0.9, -0.9, 0, 1.8, 1.8, 2.8, "guts", "gut")
    g2 = m.part("gut_b", "body", (-1.5, 1.4, 4.4), (-10, 25, 0))
    g2.box(-0.7, -0.7, 0, 1.4, 1.4, 4.5, "guts", "gut")
    for k in range(3):
        body.box(4.4, -1.8 + 1.4 * k, -4.5, 0.5, 0.5, 3.6, "bone", "rib")
    head = m.part("head", "root", (0, 18.6, -5.2), (-12, 0, 8))
    head.box(-3.5, -6.0, -6.6, 7, 6.0, 7, "skin", "head")
    head.box(-3.2, -0.2, -6.4, 6.4, 1.4, 6.0, "skin", "cheek")
    jaw = m.part("jaw", "head", (0, 0.8, -1.0), (34, 0, -6))
    jaw.box(-2.6, 0, -5.0, 5.2, 1.3, 5.0, "skin", "jaw")
    m.decal("head", "front", M.eyes([(0.28, 0.6, 0.11, 0.08, '#6fd8ff', 1.3), (0.72, 0.6, 0.11, 0.08, '#6fd8ff', 1.3)]))
    m.decal("cheek", "front", M.mouth(0.08, 0.92, 0.0, 1.0, seed=21, lower=False))
    m.decal("jaw", "top", M.mouth(0.08, 0.92, 0.0, 0.4, seed=22))
    for side, sx in (("right", -1), ("left", 1)):
        a = m.part(f"{side}_arm", "root", (sx * 5.4, 18.8, -3.6), (-76, 0, sx * -10))
        a.box(-1.3, -1.0, -1.3, 2.6, 7.0, 2.6, "skin", f"{side}_upper")
        f = m.part(f"{side}_fore", f"{side}_arm", (0, 5.8, 0), (14, 0, 0))
        f.box(-1.15, 0, -1.15, 2.3, 6.5, 2.3, "skin", f"{side}_fore")
        h = m.part(f"{side}_hand", f"{side}_fore", (0, 6.2, 0), (34, 0, 0))
        h.box(-1.5, 0, -1.0, 3.0, 1.6, 2.0, "skin", f"{side}_hand")
        fingers(m, f"{side}_hand", 4, 1.3, -1.1, 1.1, -0.65, 3.2, 0.55, -80, "bone", "claw")
    m.wound((0.0, 0.0, 3.0), 3.0, "flesh", part="body", drip=False)
    m.wound((2.0, -2.6, -2.0), 1.6, "flesh", part="body")
    m.wound((0.0, -6.0, -3.0), 1.6, "bone", part="head")
    m.blood((0.0, 0.5, -6.0), 3.2, 0.95, part="head")
    m.blood((0.0, 1.0, 0.0), 2.6, 0.9, part="right_hand")
    m.blood((0.0, 1.0, 0.0), 2.6, 0.9, part="left_hand")
    m.blood((0.0, 2.4, 1.0), 5.0, 0.7, part="body")
    m.game_pose = {}
    return m


# ------------------------------------------------------------------ ALADO
def winged():
    m = Model("winged", humanoid=False, scale=1.0)
    sk = M.skin('#5c6168', '#4c3c56', '#6d6f62', '#2a2d40', seed=81, veins=0.8)
    m.mats = {"skin": sk, "bone": M.bone(82), "flesh": M.flesh(83), "memb": M.membrane(84), "teeth": M.bone(85, '#ddd2b0')}
    body = m.part("body", "root", (0, 0.0, 0), (14, 0, 0))
    body.box(-3.2, 0.0, -2.0, 6.4, 6.5, 4.0, "skin", "chest")
    body.box(-2.4, 6.5, -1.6, 4.8, 4.0, 3.2, "skin", "waist")
    for k in range(4):
        body.box(-3.0, 0.8 + 1.4 * k, -2.3, 6.0, 0.5, 0.4, "bone", "rib")
    for k in range(5):
        body.box(-0.6, 0.5 + 2.0 * k, 1.8, 1.2, 1.1, 0.9, "bone", "spine")
    head = m.part("head", "root", (0, 0.2, -0.8), (0, 0, 0))
    head.box(-3.2, -6.8, -3.4, 6.4, 5.8, 6.4, "skin", "head")
    head.box(-2.6, -1.2, -3.2, 5.2, 1.2, 5.0, "bone", "cheek")
    jaw = m.part("jaw", "head", (0, -0.2, -0.6), (30, 0, 0))
    jaw.box(-2.4, 0, -2.8, 4.8, 1.2, 3.2, "bone", "jaw")
    for x in (-2.2, 1.4):
        horn = m.part("horn_r" if x < 0 else "horn_l", "head", (x + 0.4, -6.4, 0.5), (-35, 0, -25 if x < 0 else 25))
        horn.box(-0.5, -3.5, -0.5, 1.0, 3.5, 1.0, "bone", "horn")
    m.decal("head", "front", M.eyes([(0.28, 0.6, 0.12, 0.1, '#c77dff', 1.4), (0.72, 0.6, 0.12, 0.1, '#c77dff', 1.4)]))
    m.decal("cheek", "front", M.mouth(0.05, 0.95, 0.0, 1.0, seed=23, lower=False))
    m.decal("jaw", "top", M.mouth(0.05, 0.95, 0.0, 0.5, seed=24))
    for side, sx in (("right", -1), ("left", 1)):
        humanoid_arm(m, side, (sx * 4.2, 1.2, 0), (0, 0, sx * 4), (2.0, 6.0, 2.0), (1.8, 6.5, 1.8), 14, (2.2, 1.4, 1.4), "skin",
                     finger_len=4.4, finger_w=0.45)
        humanoid_leg(m, side, (sx * 1.5, 10.0, 0), (0, 0, 0), (2.2, 6.0, 2.2), (1.8, 6.5, 1.8), 20, (1.8, 1.0, 3.2), "skin", "skin")
        w = m.part(f"{side}_wing", "root", (sx * 1.6, 1.6, 2.0), (0, 0, 0))
        w.box(-11 if sx < 0 else 0, -0.6, -0.6, 11, 1.2, 1.2, "bone", "wingbone")
        w.box(-11 if sx < 0 else 0, 0.6, 0, 11, 11.0, 0, "memb", f"{side}_memb")
        tip = m.part(f"{side}_wing_tip", f"{side}_wing", (sx * 11, 0, 0), (0, 0, sx * -10))
        tip.box(-10 if sx < 0 else 0, -0.5, -0.5, 10, 1.0, 1.0, "bone", "wingbone")
        tip.box(-10 if sx < 0 else 0, 0.5, 0, 10, 13.0, 0, "memb", f"{side}_memb_tip")
        for k in range(3):
            fb = m.part(f"{side}_wing_finger{k}", f"{side}_wing_tip", (sx * (3.0 + 3.2 * k), 0.5, 0), (0, 0, sx * (8 + k * 10)))
            fb.box(-0.3, 0, -0.3, 0.6, 11.0 - k * 1.5, 0.6, "bone", "wingfinger")
    m.wound((0.0, 3.0, -2.0), 2.0, "flesh", part="body")
    m.wound((0.0, -6.5, 0.0), 1.8, "bone", part="head")
    m.blood((0.0, 0.0, -3.0), 2.8, 0.8, part="head")
    m.blood((0.0, 1.0, 0.0), 2.4, 0.8, part="right_hand")
    m.blood((0.0, 1.0, 0.0), 2.4, 0.8, part="left_hand")
    m.game_pose = {"right_arm": (-75, 0, 0), "left_arm": (-75, 0, 0), "right_wing": (0, 20, 15), "left_wing": (0, -20, -15),
                   "right_leg": (15, 0, 0), "left_leg": (15, 0, 0)}
    return m


# ------------------------------------------------------------------ ACECHADOR (mutación)
def stalker():
    m = Model("stalker", humanoid=False, scale=1.0)
    sk = M.skin('#7a5e58', '#5a3a44', '#8a6a50', '#3a1f28', seed=91, veins=0.8)
    m.mats = {"skin": sk, "bone": M.bone(92), "flesh": M.flesh(93, '#6e1816'), "teeth": M.bone(94, '#e2d8b8')}
    body = m.part("body", "root", (0, 13.0, 3.0), (10, 0, 0))
    body.box(-3.2, -2.6, -6.0, 6.4, 5.0, 9.0, "skin", "torso")
    body.box(-4.0, -3.2, -11.0, 8.0, 6.0, 5.2, "skin", "chest")
    for k in range(7):
        sp = m.part(f"spike{k}", "body", (0, -2.8 - (0.4 if k < 3 else 0), -9.5 + 2.0 * k), (-35, 0, 0))
        sp.box(-0.6, -2.6 - (k % 2) * 0.8, -0.6, 1.2, 2.6 + (k % 2) * 0.8, 1.2, "bone", "spike")
    for side in (-1, 1):
        for k in range(4):
            body.box(3.3 if side > 0 else -3.8, -2.0 + 1.3 * k, -5.5 + k * 0.4, 0.5, 0.5, 3.5, "bone", "rib")
    head = m.part("head", "root", (0, 15.0, -9.2), (20, 0, 180))
    head.box(-3.2, -6.4, -3.2, 6.4, 5.8, 6.4, "skin", "head")
    head.box(-2.8, -0.8, -3.0, 5.6, 1.2, 5.2, "skin", "cheek")
    jaw = m.part("jaw", "head", (0, 0.2, -0.6), (40, 0, 0))
    jaw.box(-2.4, 0, -2.8, 4.8, 1.1, 3.2, "skin", "jaw")
    m.decal("head", "front", M.eyes([(0.25, 0.55, 0.1, 0.07, '#ff2020', 1.5), (0.5, 0.35, 0.07, 0.05, '#ff2020', 1.5), (0.75, 0.55, 0.1, 0.07, '#ff2020', 1.5)]))
    m.decal("cheek", "front", M.mouth(0.04, 0.96, 0.0, 1.0, seed=25, lower=False))
    m.decal("jaw", "top", M.mouth(0.05, 0.95, 0.0, 0.6, seed=26))
    for side, sx in (("right", -1), ("left", 1)):
        a = m.part(f"{side}_arm", "root", (sx * 4.4, 12.0, -7.5), (-22, 0, sx * -6))
        a.box(-1.2, -1.0, -1.2, 2.4, 7.0, 2.4, "skin", f"{side}_upper")
        f = m.part(f"{side}_fore", f"{side}_arm", (0, 5.8, 0), (8, 0, 0))
        f.box(-1.05, 0, -1.05, 2.1, 6.5, 2.1, "skin", f"{side}_fore")
        h = m.part(f"{side}_hand", f"{side}_fore", (0, 6.0, 0), (14, 0, 0))
        h.box(-1.5, 0, -1.4, 3.0, 1.2, 2.2, "skin", f"{side}_hand")
        fingers(m, f"{side}_hand", 3, 0.6, -1.0, 1.0, -1.1, 4.2, 0.55, -78, "bone", "claw", spread=10)
        l = m.part(f"{side}_leg", "root", (sx * 3.2, 12.4, 4.6), (-40, 0, sx * -4))
        l.box(-1.6, -1.0, -1.6, 3.2, 6.5, 3.2, "skin", f"{side}_thigh")
        s = m.part(f"{side}_shin", f"{side}_leg", (0, 5.2, 0), (88, 0, 0))
        s.box(-1.2, 0, -1.2, 2.4, 6.0, 2.4, "skin", f"{side}_shin")
        ft = m.part(f"{side}_foot", f"{side}_shin", (0, 5.6, 0), (-46, 0, 0))
        ft.box(-1.3, 0, -1.0, 2.6, 4.4, 1.6, "skin", f"{side}_foot")
    m.wound((0.0, -2.6, -3.0), 2.6, "flesh", stretch=(0.9, 1, 1.8), part="body", drip=False)
    m.wound((3.5, 0.0, -8.0), 1.8, "flesh", part="body")
    m.wound((-3.5, 0.5, -1.0), 1.6, "flesh", part="body")
    m.wound((0.0, -6.0, 0.0), 1.6, "bone", part="head")
    m.blood((0.0, 0.0, -3.0), 3.0, 0.95, part="head")
    m.blood((0.0, 1.0, -1.0), 3.0, 0.9, part="right_hand")
    m.blood((0.0, 1.0, -1.0), 3.0, 0.9, part="left_hand")
    m.game_pose = {}
    return m


ALL = {n: globals()[n] for n in ["walker", "runner", "brute", "bloater", "crawler", "winged", "spitter", "screamer", "stalker"]}
