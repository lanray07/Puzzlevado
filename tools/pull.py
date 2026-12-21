import os,subprocess,sys,csv,hashlib
from pathlib import Path
from PIL import Image
out=Path('deliverables/store-assets/screenshots')
out.mkdir(parents=True,exist_ok=True)
cmd=[os.environ['LOCALAPPDATA']+'/Android/sdk/platform-tools/adb.exe','-s',sys.argv[1],'exec-out','run-as','com.puzzlevado.game']
import tarfile
p=subprocess.Popen(cmd+['tar','-cf','-','files/screens'],stdout=subprocess.PIPE)
with tarfile.open(fileobj=p.stdout,mode='r|') as tar:
 for item in tar:
  if item.isfile() and item.name.endswith('.jpg'):
   name=Path(item.name)
   target=out/name.parent.name/name.name
   assert target.resolve().is_relative_to(out.resolve())
   target.parent.mkdir(parents=True,exist_ok=True)
   target.write_bytes(tar.extractfile(item).read())
assert p.wait()==0
with (out/'manifest.csv').open('w',newline='') as f:
 w=csv.writer(f);w.writerow(['file','width','height','sha256','visual review'])
 for file in sorted(out.glob('*/*.jpg')):
  with Image.open(file) as im:
   im.load()
   w.writerow([file.as_posix(),im.width,im.height,hashlib.sha256(file.read_bytes()).hexdigest(),'NOT TESTED'])
print(len(list(out.glob('*/*.jpg'))),'screenshots')
