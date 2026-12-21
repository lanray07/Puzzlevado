from pathlib import Path
from xml.etree import ElementTree as ET
import pymupdf
from PIL import Image,ImageDraw,ImageFont
import hashlib,csv,json
brand=Path("deliverables/brand-assets")
assets=ET.parse("app/src/main/res/drawable/emblem.xml")
attr="{http://schemas.android.com/apk/res/android}"
paths=[(node.attrib[attr+"fillColor"],node.attrib[attr+"pathData"]) for node in assets.getroot()]
for size in [114,512,1024]:
 svg=f'<svg xmlns="http://www.w3.org/2000/svg" width="{size}" height="{size}" viewBox="0 0 100 100"><rect width="100" height="100" fill="#17354A"/>'+''.join(f'<path d="{d}" fill="{c}"/>' for c,d in paths[1:])+'</svg>'
 with pymupdf.open(stream=svg.encode(),filetype='svg') as doc:
  doc[0].get_pixmap(alpha=True).save(str(brand/f'icon-{size}.png'))
banner=Image.new('RGB',(1024,500),'#17354a')
banner.paste(Image.open(brand/'Family.png').resize((500,500)),(524,0))
icon=Image.open(brand/'icon-512.png').resize((200,200))
banner.paste(icon,(158,74))
ImageDraw.Draw(banner).text((260,316),'Puzzlevado',font=ImageFont.truetype('C:/Windows/Fonts/georgiab.ttf',68),fill='#fff8ee',anchor='mm')
banner.save(brand/'promotional.png')
samples=Image.new('RGB',(1200,1080),'#17354a')
for i in range(204):
 with Image.open('app/src/main/assets/'+str(i)+'.webp') as im:
  samples.paste(im.resize((77,77)),(i%15*80,i//15*77))
samples.save(brand/'index.jpg',quality=92)
with open('deliverables/AUDIO_LICENSE_REGISTER.csv','w',newline='') as f:
 w=csv.writer(f);w.writerow(['file','sha256','source'])
 for f in Path('app/src/main/res/raw').glob('*.wav'):
  w.writerow([str(f),hashlib.sha256(f.read_bytes()).hexdigest(),'Original additive synthesis and score in tools/art.py'])
