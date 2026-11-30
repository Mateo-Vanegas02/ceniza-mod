"""Añade (sin borrar nada) las claves de los zombis a los archivos de idioma del mod."""
import json, sys
ES = {"walker": "Zombi errante", "runner": "Corredor", "brute": "Bruto", "bloater": "Hinchado", "crawler": "Reptante",
      "winged": "Alado", "spitter": "Escupidor", "screamer": "Chillón", "stalker": "Acechador"}
EN = {"walker": "Walker Zombie", "runner": "Runner", "brute": "Brute", "bloater": "Bloater", "crawler": "Crawler",
      "winged": "Winged Zombie", "spitter": "Spitter", "screamer": "Screamer", "stalker": "Stalker"}
# mutaciones: variantes de cada base (usan la voz de su base, más grave)
MUT_ES = {"infested": "Infestado", "flayed": "Desollado", "colossus": "Coloso", "brood": "Incubadora", "centipede": "Ciempiés",
          "harpy": "Arpía", "vomiter": "Vomitador", "banshee": "Banshee", "alpha_stalker": "Acechador alfa"}
MUT_EN = {"infested": "Infested", "flayed": "Flayed", "colossus": "Colossus", "brood": "Brood Mother", "centipede": "Centipede",
          "harpy": "Harpy", "vomiter": "Vomiter", "banshee": "Banshee", "alpha_stalker": "Alpha Stalker"}
for path in sys.argv[1:]:
    d = json.load(open(path, encoding="utf-8-sig"))
    en = path.endswith("en_us.json")
    table = EN if en else ES
    for k, name in table.items():
        d[f"entity.ceniza.{k}"] = name
        d[f"item.ceniza.{k}_spawn_egg"] = f"{name} Spawn Egg" if en else f"Huevo de {name[0].lower() + name[1:]}"
        for ev, (txt_es, txt_en) in {"ambient": ("gruñe", "groans"), "hurt": ("sufre daño", "hurts"), "death": ("muere", "dies")}.items():
            d[f"subtitles.ceniza.{k}.{ev}"] = f"{name} {txt_en if en else txt_es}"
    d["subtitles.ceniza.walker.ambient"] = "Walker moans" if en else "Gemido de errante"
    d["subtitles.ceniza.spitter.spit"] = "Spitter spits acid" if en else "Escupidor lanza ácido"
    d["subtitles.ceniza.screamer.scream"] = "Screamer shrieks" if en else "Chillido desgarrador"
    d["subtitles.ceniza.stalker.ambient"] = "Stalker clicks" if en else "Chasquidos de acechador"
    for k, name in (MUT_EN if en else MUT_ES).items():
        d[f"entity.ceniza.{k}"] = name
        d[f"item.ceniza.{k}_spawn_egg"] = f"{name} Spawn Egg (mutation)" if en else f"Huevo de {name[0].lower() + name[1:]} (mutación)"
    d["entity.ceniza.acid_spit"] = "Acid Spit" if en else "Escupitajo ácido"
    d["effect.ceniza.bleeding"] = "Bleeding" if en else "Sangrado"
    json.dump(d, open(path, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
    print(path, len(d))
