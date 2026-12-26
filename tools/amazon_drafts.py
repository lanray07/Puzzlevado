"""Build offline Amazon tablet listing drafts from existing QA captures and copy."""
from pathlib import Path
from html import escape
from zipfile import ZipFile
from PIL import Image
import csv
import json
import os
import shutil

root = Path("deliverables/store-assets")
out = root / "amazon"
out.mkdir(exist_ok=True)
fields = ["Locale", "Display title", "Category", "Short description", "Long description",
          "Product features", "Keywords", "Support email", "Privacy policy URL"]
# Preserve Amazon-specific search terms instead of splitting translated UI labels.
amazon_keywords = {
    "en-US": "jigsaw, puzzle, photo, picture, memory, pairs, sliding, tiles, number, reveal, family, offline, matching, brain, games",
    "es-ES": "puzle, rompecabezas, foto, imagen, parejas, memoria, fichas, deslizante, familia, piezas, jugar, crear, oculto",
    "es-419": "rompecabezas, foto, imagen, parejas, memoria, fichas, deslizante, familia, piezas, jugar, crear, oculto",
    "fr-FR": "puzzle, photo, image, mémoire, paires, taquin, tuiles, famille, pièces, assembler, jeu, mystère",
    "it-IT": "puzzle, foto, immagine, memoria, coppie, tessere, scorrevole, famiglia, gioco, creare, pezzi",
    "pl-PL": "puzzle, układanka, zdjęcia, obraz, pamięć, pary, przesuwanka, kafelki, rodzina, gra, dopasowanie",
    "pt-BR": "quebra-cabeça, foto, imagem, memória, pares, peças, deslizantes, família, jogo, montar, criar",
    "pt-PT": "puzzle, fotografia, imagem, memória, pares, peças, deslizantes, família, jogo, montar, criar",
    "sv-SE": "fotopussel, pussel, bild, par, minne, skjutpussel, familjespel, pusselbitar, skapa, hitta",
}
rows = []
for file in sorted((root / "metadata").glob("*.json")):
    item = json.loads(file.read_text(encoding="utf8"))
    locale = item["locale"]
    assert file.stem == locale
    folder = out / locale
    shots = sorted(folder.glob("*.png"))
    assert len(shots) == 9, f"Run java tools/TabletScreens.java first for {locale}"
    for shot in shots:
        with Image.open(shot) as im:
            assert im.size == (1280, 720) and im.format == "PNG"
            im.verify()
    features = item["features"][:5]
    if locale.startswith("en-"):
        features = ["Turn a photo into a jigsaw with 4 to 64 pieces.",
                    "Zoom in, join pieces and move a whole group together.",
                    "Play memory pairs, slide tiles or uncover a hidden picture.",
                    "Save puzzles offline in separate player profiles.",
                    "Try a new puzzle each day."]
    assert 3 <= len(features) <= 5 and len(item["short"].encode()) <= 2000
    assert len(item["description"]) <= 4000
    rows.append([locale, item["title"], item["category"], item["short"], item["description"],
                 "\n".join(features), amazon_keywords.get(locale, item["keywords"]), os.getenv("PUZZLEVADO_SUPPORT_EMAIL", ""),
                 os.getenv("PUZZLEVADO_PRIVACY_URL", "")])
    with (folder / "listing.txt").open("w", encoding="utf8") as f:
        for label, value in zip(fields, rows[-1]):
            f.write(f"{label}\n{value}\n\n")
with (out / "listing-fields.csv").open("w", encoding="utf-8-sig", newline="") as f:
    csv.writer(f).writerows([fields] + rows)

doc = ["""<!doctype html><html lang="en"><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>Puzzlevado • Amazon tablet drafts</title>
<style>
body{max-width:1000px;margin:2rem auto;padding:0 1rem;background:#fff9ef;color:#17354a;font:16px/1.5 system-ui}
h1,h2{font-family:Georgia} nav{display:flex;flex-wrap:wrap;gap:12px}
a,summary{color:#174e66;cursor:pointer;font-weight:600}
summary{padding:14px 0;font-size:20px} details{border-bottom:1px solid #cfcbc3}
label{display:block;font-weight:600;margin-top:12px}
textarea{font:inherit;padding:8px;box-sizing:border-box;width:100%;border:1px solid #ced6da;border-radius:6px}
section{display:grid;grid-template-columns:repeat(auto-fit,minmax(245px,1fr));gap:12px;margin:16px 0}img{width:100%;display:block}
</style><h1>Puzzlevado</h1><b>Amazon Appstore · Fire tablet · Offline drafts</b>
<p>These fields are for review. Nothing here sends data to Amazon. Copy approved text into the matching console locale. Edits in this preview are temporary. The CSV and individual text files contain the original drafts.</p>
<p><b>Before submission</b> confirm support details, privacy policy, age audience, content rating,
territories, rights and pricing. Verify the purchase claims after Amazon billing tests. Check which locales the console accepts. Review translations and screens before publication.</p>
<h2>Reviewer instructions</h2>
<p>No game login is required. Choose Get started, select Jigsaw puzzle, choose a grid and press Play.
Drag pieces to join them. Use Undo to restore the previous position.
For a personal puzzle, open Create and choose an image. Microphone access is optional.
Touch controls work without voice services.</p>
<h2>Store listing</h2>"""]
for row in sorted(rows, key=lambda x: (x[0] != "en-US", x[0])):
    locale = row[0]
    doc.append(f'<details {"open" if locale=="en-US" else ""}><summary>{locale}</summary>')
    for label, value in zip(fields[1:], row[1:]):
        lines = max(2, len(value)//75+value.count("\n")+2)
        doc.append(f'<label>{label}<textarea dir="auto" lang="{locale}" rows="{lines}">{escape(value)}</textarea></label>')
    doc.append("<section>")
    for image in sorted((out / locale).glob("*.png")):
        path = f"{locale}/{image.name}"
        doc.append(f'<a href="{path}"><img loading="lazy" alt="{image.stem}" src="{path}">{image.stem}</a>')
    doc.append("</section></details>")
doc.append("</html>")
(out / "index.html").write_text("\n".join(doc),encoding="utf8")
for icon in ["icon-114.png", "icon-512.png"]:
    shutil.copyfile(root.parent/"brand-assets"/icon, out/icon)
with ZipFile(out/"Puzzlevado-Amazon.zip","w") as z:
    for name in ["index.html", "listing-fields.csv", "icon-114.png", "icon-512.png"]:
        z.write(out/name,name)
    for row in rows:
        folder = out/row[0]
        for p in [folder/"listing.txt", *sorted(folder.glob("*.png"))]:
            z.write(p,p.relative_to(out))
with ZipFile(out/"Puzzlevado-Amazon.zip") as z:
    assert z.testzip() is None
print(len(rows),"drafts,",9*len(rows),"screenshots")
