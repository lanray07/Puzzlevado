"""Validate deliverables without consuming user data or contacting external services."""
import csv,hashlib,json,re,sys,wave,zipfile
from pathlib import Path
from PIL import Image
assets=Path('app/src/main/assets')
out=Path('deliverables')
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
rows=list(csv.DictReader((out/'puzzle-assets/PUZZLE_ASSET_MANIFEST.csv').open()))
assert len(rows)==len(set(r['sha256'] for r in rows))==220
for i,r in enumerate(rows):
 file=assets/f'{i}.webp'
 assert str(i)==r['id'] and r['sha256']==sha(file)
 with Image.open(file) as im:
  im.load()
  assert im.width==im.height==int(r['width']) and im.width>=300
source='\n'.join(f.read_text('utf8') for f in Path('app/src/main/java').rglob('*.kt'))
refs=set(re.findall(r'\bt\("([A-Za-z]+)"\)',source))
en=json.loads((assets/'en.json').read_text('utf8'))
assert refs<=en.keys(),refs-en.keys()
matrix=list(csv.DictReader((out/'localization.csv').open(encoding='utf-8-sig')))
for row in matrix:
 values=json.loads((assets/(row['file']+'.json')).read_text('utf8'))
 assert values.keys()==en.keys() and all(v.strip() for v in values.values())
 assert int(row['keys'])==len(values) and int(row['blank'])==0
 assert len(set(values[k] for k in ['home','gallery','today','photo','jigsaw','slide','memory','reveal']))==8
 listing=json.loads((out/('store-assets/metadata/'+row['locale']+'.json')).read_text('utf8'))
 assert len(listing['screenshots'])==8
for f in Path('app/src/main/res/raw').glob('*.wav'):
 with wave.open(str(f)) as audio:assert audio.getnframes()>0 and audio.getframerate()==22050
print('PASS',len(rows),'distinct image hashes and decoded sources,',len(en),'keys in',len(matrix),'configurations, voice shortcut uniqueness, listing headline counts, WAV headers')
for apk in (out/'android').rglob('*.apk'):
 with zipfile.ZipFile(apk) as z:
  assert z.testzip()==None and 'classes.dex' in z.namelist()
  for config in matrix:
   filename=config['file']+'.json'
   assert json.loads(z.read('assets/'+filename))==json.loads((assets/filename).read_text('utf8')),filename
  assert len([n for n in z.namelist() if n.startswith('assets/') and n.endswith('.webp')])==len(rows)
  for row in rows:assert hashlib.sha256(z.read('assets/'+row['id']+'.webp')).hexdigest()==row['sha256']
 print('PASS',apk,sha(apk))
with (out/'DELIVERABLES_MANIFEST.csv').open('w',newline='',encoding='utf8') as f:
 w=csv.writer(f);w.writerow(['path','bytes','sha256'])
 for p in sorted(out.rglob('*')):
  if p.is_file() and p.name!='DELIVERABLES_MANIFEST.csv' and not p.name.endswith('.log'):
   w.writerow([p.as_posix(),p.stat().st_size,sha(p)])
