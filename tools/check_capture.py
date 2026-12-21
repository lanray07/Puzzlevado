"""Read-only screenshot audit. Human language and visual review remain required."""
from pathlib import Path
from PIL import Image
import numpy as np,csv,json,hashlib
folder=Path('deliverables/store-assets/screenshots')
names=['01-home','02-photo','03-jigsaw','04-memory','05-slide','06-daily','07-albums','08-voice','09-reveal']
matrix=list(csv.DictReader(Path('deliverables/localization.csv').open(encoding='utf-8-sig')))
hashes={}
files=[]
def digest(p):
 with Image.open(p) as im:
  im.load()
  assert im.size==(1280,800),(p,im.size)
  a=np.asarray(im)
  # Text-only settings pages have low overall variance. Check foreground pixels inside app bounds.
  app=a[28:740,:,0]
  assert (app<135).sum()>900 and (app>205).sum()>900,p
  # Ignore system status and task bars when comparing language variants.
  return hashlib.sha256(a[28:740].tobytes()).hexdigest()
with open(folder/'audit.csv','w',newline='',encoding='utf-8-sig') as file:
 w=csv.writer(file);w.writerow(['locale','screen','headline','dimensions','identical pixels to','manual review'])
 for row in matrix:
  code=row['locale']
  metadata=json.loads((folder.parent/'metadata'/(code+'.json')).read_text('utf8'))
  for name,title in zip(names,metadata['screenshots']+[metadata['features'][4]]):
   p=folder/code/(name+'.jpg')
   if p.is_file():
    key=digest(p)
    files.append([p.as_posix(),1280,800,hashlib.sha256(p.read_bytes()).hexdigest(),'NOT TESTED'])
    w.writerow([code,name,title,'1280x800',hashes.get(key,''),'NOT TESTED'])
    hashes.setdefault(key,code+'/'+name)
   else:w.writerow([code,name,title,'missing','','NOT TESTED'])
with (folder/'manifest.csv').open('w',newline='',encoding='utf8') as f:
 w=csv.writer(f);w.writerow(['file','width','height','sha256','visual review']);w.writerows(files)
assert len(files)==len(matrix)*9
print(len(list(folder.glob('*/*.jpg'))),'captures;',len(hashes),'distinct app view hashes')
