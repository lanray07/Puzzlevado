"""Original seeded vector-style print collection and synthesised sounds."""
from PIL import Image,ImageDraw
import numpy as np,random,math,wave,hashlib,csv
from pathlib import Path
out=Path('app/src/main/assets')
raw=Path('app/src/main/res/raw')
raw.mkdir(exist_ok=True)
brand=Path('deliverables/brand-assets')
reg=Path('deliverables/puzzle-assets')
reg.mkdir(exist_ok=True,parents=True)
rows=[]
def save(im,i,category,source):
 f=out/f'{i}.webp'
 im.save(f,quality=88)
 rows.append([i,category,source,f.as_posix(),im.width,im.height,hashlib.sha256(f.read_bytes()).hexdigest()])
# Extract the four independent panels from the generated atlas.
atlas=Image.open(brand/'gallery.png').convert('RGB')
w=atlas.width//2
for i,label in enumerate(['Cape','Fox','Family','Provence']):
 x,y=i%2*w,i//2*w
 panel=atlas.crop((x+3,y+3,x+w-3,y+w-3))
 panel.save(brand/(label+'.png'))
 save(panel,i,label,'OpenAI image generation, original gallery panel')
palettes=['123b55 2b7182 79b9af f1ce88 f37c57 b64142 fff2d6','202548 475285 9a87b5 f6b5a6 fcca73 eb686b fff3da','142f40 255955 609574 aecb84 ffcd69 f8844d fcf1ce','18284c 1a6180 52b6bb 98dfd6 f0bc67 db6457 fff6df','372843 75435e a76671 f89375 f9cc85 d14a47 fff4de']
def point(x,y,r,a):return (x+r*math.cos(a),y+r*math.sin(a))
for i in range(4,204):
 rnd=random.Random(i)
 R=rnd.randint
 C=rnd.choice
 p=['#'+s for s in C(palettes).split()]
 kind=i%5
 im=Image.new('RGB',(1200,1200),p[0])
 d=ImageDraw.Draw(im)
 def circle(x,y,r,c):d.ellipse((x-r,y-r,x+r,y+r),fill=c)
 def poly(pts,c):d.polygon(pts,fill=c)
 def bloom(x,y,r):
  n=R(5,12); c=C(p[3:]); phase=rnd.random()
  for a in range(n):
   q=phase+a*math.tau/n
   circle(*point(x,y,r*.65,q),r*2.55/n,c)
  circle(x,y,r*.36,p[4]);circle(x,y,r*.18,p[0])
 if kind==0:
  d.rectangle((0,0,1200,1200),p[3])
  circle(R(170,1030),R(140,350),R(85,164),p[6])
  for j in range(3):
   poly([(-5,1210)]+[(x,R(200,560)+j*180) for x in range(-5,1380,170)]+[(1350,1220)],p[2-j])
  for j in range(26):
   x=R(0,1200);y=R(680,1250);h=R(80,310)
   for a in range(3):
    b=y-a*h*.22
    poly([(x-h*.24,b),(x,b-h*.6),(x+h*.24,b)],p[1+j%2])
  for j in range(17):bloom(R(0,1200),R(1050,1230),R(17,63))
 elif kind==1:
  for j in range(290):circle(R(0,1200),R(0,1200),R(1,5),C(p[2:]))
  for j in range(9):
   x,y=j%3*400+R(130,270),j//3*400+R(130,270)
   r=R(48,198)
   circle(x,y,r,C(p[2:6]))
   for a in range(R(3,10)):
    q=rnd.random()*math.tau
    circle(*point(x,y,r*rnd.random()*.74,q),r*.13,p[1])
   if R(0,1):d.arc((x-r*1.48,y-r*.34,x+r*1.48,y+r*.34),-12,190,p[6],12)
 elif kind==2:
  for j in range(42):
   x=R(0,1200);y=R(0,1200)
   d.line((x,y,x+R(-100,100),y+450),p[2],10)
   bloom(x,y,R(46,169))
 elif kind==3:
  for j in range(4):
   x=-40
   while x<1200:
    y=R(105,280)+j*287;w=R(122,260);h=R(60,144)
    d.rectangle((x,y,x+w,1200),C(p[2:5]))
    poly([(x-5,y),(x+w/2,y-h),(x+w+5,y)],C([p[0],p[1],p[5]]))
    for u in range(x+22,x+w-24,54):
     for v in range(y+25,y+290,83):
      d.rounded_rectangle((u,v,u+29,v+54),10,C([p[0],p[1],p[6]]))
    x+=w
 else:
  for j in range(70):
   x=R(0,1200);y=R(0,1200);r=R(5,32)
   d.ellipse((x-r,y-r,x+r,y+r),outline=p[2],width=4)
  for j in range(15):
   x=j%3*410+R(130,260);y=j//3*240+R(70,190);r=R(52,146);s=C([-1,1])
   poly([(x,y),(x-s*1.55*r,y-.62*r),(x-s*1.55*r,y+.62*r)],p[5])
   d.ellipse((x-r,y-r*.65,x+r,y+r*.65),C(p[2:]))
   circle(x+s*r*.55,y-r*.15,r*.14,p[0]);circle(x+s*r*.58,y-r*.17,r*.05,p[6])
   for a in [-.4,-.15,.1]:d.arc((x+a*r-r*.4,y-r*.5,x+a*r+r*.4,y+r*.5),-70,70,p[1],6)
 im=im.resize((840,840),Image.Resampling.LANCZOS)
 save(im,i,['Alpine','Orbit','Botanical','Village','Reef'][kind],'Original procedural illustration tools/art.py seed '+str(i))
atlas=Image.open(brand/'travels.png').convert('RGB')
for i,label in enumerate('Dog Train Canal Turtle Macaw Scooter Kitten Galaxy Temple Tart Elephant Horses Cabin Sail Butterfly Fireworks'.split()):
 x=round(i%4*atlas.width/4)+4;y=round(i//4*atlas.height/4)+4
 panel=atlas.crop((x,y,x+305,y+305))
 save(panel,204+i,label,'OpenAI image generation, original travel panel')
assert len(set(r[-1] for r in rows))==len(rows)
for name in ['PUZZLE_ASSET_MANIFEST','ASSET_LICENSE_REGISTER']:
 with (reg/(name+'.csv')).open('w',newline='') as f:
  writer=csv.writer(f);writer.writerow(['id','collection','origin','path','width','height','sha256']);writer.writerows(rows)
for name,notes,step in [('snap',[659,880],.075),('win',[523,659,784,1046],.21),('drift',[262,392,494,587,494,392,330,392,220,330,440,523,440,330,294,330],1.2)]:
 rate=22050
 samples=np.zeros(round(rate*step*len(notes)))
 for j,hz in enumerate(notes):
  t=np.arange(round(rate*step*3))/rate
  a=np.sin(2*np.pi*hz*t)+.23*np.sin(4*np.pi*hz*t)
  v=a*np.minimum(1,t*90)*np.exp(-t*2.3/step)*np.minimum(1,(3*step-t)*20)
  np.add.at(samples,(np.arange(len(t))+round(rate*j*step))%len(samples),v)
 with wave.open(str(raw/(name+'.wav')),'wb') as f:
  f.setparams((1,2,rate,0,'NONE',''));f.writeframes((samples*6900).astype('<i2').tobytes())