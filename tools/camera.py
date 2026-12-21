import json
from pathlib import Path
translations=dict(zip('en es fr de it pt nl pl sv ja hi ar tr id ko zh zh-TW'.split(),'Take a photo|Hacer una foto|Prendre une photo|Foto aufnehmen|Scatta una foto|Tirar uma foto|Foto maken|Zrób zdjęcie|Ta ett foto|写真を撮る|फ़ोटो लें|التقاط صورة|Fotoğraf çek|Ambil foto|사진 촬영|拍照|拍照'.split('|')))
for f in Path('app/src/main/assets').glob('*.json'):
 d=json.loads(f.read_text('utf8'));d['camera']=translations.get(f.stem,translations[f.stem.split('-')[0]])
 f.write_text(json.dumps(d,ensure_ascii=False,indent=1),'utf8')