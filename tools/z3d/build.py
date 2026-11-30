import sys, os, math, re
import numpy as np
from PIL import Image
import engine, models, mutations

CATALOG = dict(models.ALL)
CATALOG.update(mutations.ALL)


def jf(v):
    s = "%.4f" % v
    s = s.rstrip("0").rstrip(".") if "." in s else s
    if s in ("-0", ""):
        s = "0"
    return s + "F"


def java_layer(m):
    lines = [f"\tpublic static LayerDefinition {m.name}() {{",
             "\t\tMeshDefinition mesh = new MeshDefinition();",
             "\t\tPartDefinition root = mesh.getRoot();"]
    var = {"root": "root"}
    for i, name in enumerate(m.order):
        p = m.parts[name]
        assert re.fullmatch(r"[a-z0-9_]+", name), name
        b = "CubeListBuilder.create()"
        for c in p.cubes:
            b += f".texOffs({c.u}, {c.v}).addBox({jf(c.x)}, {jf(c.y)}, {jf(c.z)}, {jf(c.w)}, {jf(c.h)}, {jf(c.d)})"
        rx, ry, rz = [math.radians(a) for a in p.rot]
        if any(abs(a) > 1e-9 for a in (rx, ry, rz)):
            pose = f"PartPose.offsetAndRotation({jf(p.pivot[0])}, {jf(p.pivot[1])}, {jf(p.pivot[2])}, {jf(rx)}, {jf(ry)}, {jf(rz)})"
        else:
            pose = f"PartPose.offset({jf(p.pivot[0])}, {jf(p.pivot[1])}, {jf(p.pivot[2])})"
        v = f"p{i}"
        var[name] = v
        parent = var[p.parent if p.parent else "root"]
        lines.append(f"\t\tPartDefinition {v} = {parent}.addOrReplaceChild(\"{name}\", {b}, {pose});")
    lines.append(f"\t\treturn LayerDefinition.create(mesh, {m.tex_w}, {m.tex_h});")
    lines.append("\t}")
    return "\n".join(lines)


HEADER = """package com.ceniza.client.render;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Geometría de todas las divisiones de zombi.
 * GENERADO por tools/z3d/build.py, que también pinta las texturas HD (4x) con las mismas UV:
 * no edites a mano, cambia el diseño en tools/z3d/models.py y vuelve a generar.
 */
@SuppressWarnings("unused")
public final class DivisionModelLayers {
\tprivate DivisionModelLayers() {
\t}

"""


def build(name, out_dir="/tmp/z3d", previews=True):
    os.makedirs(out_dir, exist_ok=True)
    m = CATALOG[name]()
    if name not in ("winged", "harpy"):
        m.ground()
    W, H = m.pack()
    tex, glow, occ = engine.paint(m, m.mats, seed=3)
    tex.save(f"{out_dir}/{name}.png"); glow.save(f"{out_dir}/{name}_eyes.png")
    print(name, "tex", W, H, "cubes", len(m.cubes), "alto(bloques)", round((24 - m.top_point()) / 16 * m.scale, 2),
          "ancho", round(max(abs(c) for c in [0]) , 2))
    if previews:
        pose = getattr(m, "game_pose", {})
        sz = (420, 560)
        views = [engine.render(m, tex, yaw=y, pitch=10, ppu=13, size=sz, glow=glow, pose=pose) for y in (28, 160, -75)]
        views.append(engine.render(m, tex, yaw=20, pitch=8, ppu=13, size=sz, glow=glow, night=True, bg=(6, 8, 12), pose=pose))
        sheet = Image.new("RGB", (sz[0] * len(views), sz[1]))
        for i, v in enumerate(views):
            sheet.paste(v, (sz[0] * i, 0))
        sheet.save(f"{out_dir}/{name}_preview.png")
    return m, tex, glow


if __name__ == "__main__":
    args = sys.argv[1:]
    if args and args[0] == "--all":
        java_out, tex_out = args[1], args[2]
        os.makedirs(tex_out, exist_ok=True)
        layers = []
        for n in CATALOG:
            m, tex, glow = build(n, tex_out, previews=False)
            layers.append(java_layer(m))
        open(java_out, "w").write(HEADER + "\n\n".join(layers) + "\n}\n")
    else:
        for n in args:
            build(n)
