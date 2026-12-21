from pathlib import Path
import json,csv
from PIL import Image
root=Path('app/src/main/assets')
def read(c):return json.loads((root/(c+'.json')).read_text('utf8'))
def write(c,d):(root/(c+'.json')).write_text(json.dumps(d,ensure_ascii=False,indent=1),'utf8')
keys='jhelp mhelp shelp rhelp privacy confirm'.split()
rows="""en Drag pieces into place. With rotation on, select a piece and tap it again to turn it.|Turn over two cards to find identical pictures.|Tap a tile beside the empty space to move it. Put the picture back together.|Find the next number in order to uncover the picture.|Your photos stay on this device unless you export a backup. Deleting a photo removes its saved games.|This cannot be undone. Continue?
es Arrastra las piezas a su sitio. Si activas la rotación, selecciona una pieza y tócala de nuevo para girarla.|Destapa dos cartas para encontrar imágenes idénticas.|Toca una ficha junto al hueco para moverla y recomponer la imagen.|Busca los números en orden para revelar la imagen.|Las fotos se guardan en este dispositivo salvo si exportas una copia. Al borrar una foto se eliminan sus partidas.|Esta acción no se puede deshacer. ¿Continuar?
fr Faites glisser les pièces. Si la rotation est activée, touchez une pièce deux fois pour la tourner.|Retournez deux cartes pour trouver des images identiques.|Touchez une tuile à côté de la case vide pour la déplacer et reconstituer l’image.|Trouvez les nombres dans l’ordre pour découvrir l’image.|Vos photos restent sur cet appareil sauf si vous exportez une sauvegarde. Supprimer une photo efface les parties associées.|Cette action est irréversible. Continuer ?
de Ziehe die Teile an ihren Platz. Ist die Drehung aktiv, tippe ein Teil zweimal an, um es zu drehen.|Decke zwei Karten auf und finde gleiche Bilder.|Tippe auf ein Teil neben der Lücke, um es zu verschieben.|Finde die Zahlen der Reihe nach, um das Bild aufzudecken.|Fotos bleiben auf diesem Gerät, außer wenn du eine Sicherung exportierst. Beim Löschen eines Fotos werden seine Spiele gelöscht.|Das lässt sich nicht rückgängig machen. Fortfahren?
it Trascina i pezzi al loro posto. Se la rotazione è attiva, tocca due volte un pezzo per ruotarlo.|Gira due carte per trovare le immagini uguali.|Tocca una tessera accanto allo spazio vuoto per spostarla.|Trova i numeri in ordine per rivelare l’immagine.|Le foto restano sul dispositivo salvo se esporti una copia. Eliminando una foto elimini anche le relative partite.|L’azione è irreversibile. Continuare?
pt Arraste as peças para o lugar certo. Com a rotação ativa, toque duas vezes na peça para girá-la.|Vire duas cartas e encontre imagens iguais.|Toque na peça ao lado do espaço vazio para movê-la.|Encontre os números em ordem para revelar a imagem.|As fotos ficam neste dispositivo, exceto ao exportar uma cópia. Apagar uma foto também apaga os jogos relacionados.|Esta ação é irreversível. Continuar?
nl Sleep de stukjes op hun plek. Tik twee keer op een stukje om het te draaien als draaien aanstaat.|Draai twee kaarten om en zoek dezelfde afbeeldingen.|Tik op een tegel naast het lege vak om hem te verschuiven.|Zoek de getallen in volgorde om de afbeelding te onthullen.|Foto’s blijven op dit apparaat tenzij je een reservekopie exporteert. Als je een foto verwijdert, wis je ook de bijbehorende spellen.|Dit kan niet ongedaan worden gemaakt. Doorgaan?
pl Przeciągnij elementy na miejsce. Jeśli włączono obracanie, stuknij element dwa razy, aby go obrócić.|Odwróć dwie karty i znajdź takie same obrazki.|Stuknij płytkę obok pustego pola, aby ją przesunąć.|Znajdź liczby po kolei, aby odsłonić obraz.|Zdjęcia pozostają na urządzeniu, chyba że wyeksportujesz kopię. Usunięcie zdjęcia usuwa też jego gry.|Tej operacji nie można cofnąć. Kontynuować?
sv Dra bitarna på plats. Om rotation är på kan du trycka två gånger på en bit för att vrida den.|Vänd två kort och hitta likadana bilder.|Tryck på en bricka intill den tomma platsen för att flytta den.|Hitta talen i ordning för att visa bilden.|Bilderna finns kvar på enheten om du inte exporterar en kopia. När du tar bort ett foto raderas även tillhörande spel.|Det går inte att ångra. Fortsätta?
ja ピースをドラッグして合わせます。回転が有効なときは、ピースを2回タップすると回転します。|カードを2枚めくり、同じ絵を見つけましょう。|空きマスの隣のタイルをタップして動かします。|数字を順番に選んで絵を表示しましょう。|バックアップを書き出さない限り写真は端末内に保存されます。写真を削除すると関連するゲームも消えます。|この操作は取り消せません。続けますか？
hi टुकड़ों को खींचकर सही जगह रखें। घुमाने का विकल्प चालू हो तो टुकड़े को दो बार टैप करें।|दो कार्ड पलटकर एक जैसी तस्वीरें खोजें।|खाली जगह के पास की टाइल को खिसकाने के लिए टैप करें।|तस्वीर देखने के लिए क्रम से संख्याएँ चुनें।|बैकअप निर्यात करने तक फ़ोटो इसी डिवाइस पर रहती हैं। फ़ोटो हटाने से उसके खेल भी हट जाएँगे।|इसे वापस नहीं किया जा सकता। जारी रखें?
ar اسحب القطع إلى مكانها. عند تفعيل التدوير اضغط على القطعة مرتين لتدويرها.|اقلب بطاقتين للعثور على صورتين متطابقتين.|اضغط على مربع بجوار الفراغ لتحريكه.|اختر الأرقام بالترتيب لكشف الصورة.|تبقى الصور على الجهاز ما لم تصدّر نسخة احتياطية. حذف الصورة يزيل ألعابها أيضًا.|لا يمكن التراجع عن هذا الإجراء. هل تريد المتابعة؟
tr Parçaları yerlerine sürükle. Döndürme açıksa parçaya iki kez dokunarak döndür.|İki kart çevir ve aynı resimleri bul.|Boşluğun yanındaki kareye dokunarak kaydır.|Resmi görmek için sayıları sırayla bul.|Yedek dışa aktarılmadıkça fotoğraflar cihazda kalır. Fotoğrafı silmek ilgili oyunları da siler.|Bu işlem geri alınamaz. Devam edilsin mi?
id Seret kepingan ke tempatnya. Jika rotasi aktif, ketuk dua kali untuk memutar kepingan.|Balik dua kartu dan temukan gambar yang sama.|Ketuk ubin di sebelah ruang kosong untuk menggesernya.|Temukan angka secara berurutan untuk membuka gambar.|Foto tetap di perangkat kecuali jika Anda mengekspor cadangan. Menghapus foto juga menghapus permainannya.|Tindakan ini tidak dapat dibatalkan. Lanjutkan?
ko 조각을 끌어서 맞추세요. 회전이 켜져 있으면 조각을 두 번 탭해 돌리세요.|카드 두 장을 뒤집어 같은 그림을 찾으세요.|빈칸 옆의 타일을 탭해 이동하세요.|숫자를 순서대로 찾아 그림을 열어 보세요.|백업을 내보내지 않으면 사진은 기기에만 저장됩니다. 사진을 삭제하면 관련 게임도 삭제됩니다.|되돌릴 수 없습니다. 계속할까요?
zh 拖动拼图块到正确位置。开启旋转后，点两次即可旋转。|翻开两张卡片，找出相同的图片。|点击空格旁的方块来移动它。|按顺序找出数字，揭开图片。|除非导出备份，否则照片只保存在此设备上。删除照片也会删除相关游戏。|此操作无法撤销。继续吗？
zh-TW 拖曳拼圖塊到正確位置。開啟旋轉後，點兩次即可旋轉。|翻開兩張卡片，找出相同的圖片。|點選空格旁的方塊來移動它。|按順序找出數字，揭開圖片。|除非匯出備份，否則照片只儲存在此裝置上。刪除照片也會刪除相關遊戲。|此操作無法復原。繼續嗎？"""
for row in rows.splitlines():
 lang,vals=row.split(' ',1)
 for f in root.glob('*.json'):
  if f.stem!=lang and f.stem.split('-')[0]!=lang:continue
  d=read(f.stem)
  d.update(dict(zip(keys,vals.split('|'),strict=True)))
  write(f.stem,d)
locales="en-GB en-US en-AU es-ES es-419 fr-FR fr-CA de-DE it-IT pt-BR pt-PT nl-NL pl-PL sv-SE ja-JP hi-IN ar tr-TR id-ID ko-KR zh-CN zh-TW".split()
folder=Path('deliverables/store-assets/metadata')
folder.mkdir(parents=True,exist_ok=True)
with open('deliverables/localization.csv','w',newline='',encoding='utf-8-sig') as f:
 w=csv.writer(f);w.writerow(['locale','file','keys','blank','unchanged','review'])
 for tag in locales:
  code=tag if (root/(tag+'.json')).exists() else tag.split('-')[0]
  d=read(code);en=read('en')
  assert d.keys()==en.keys()
  w.writerow([tag,code,len(d),sum(not v.strip() for v in d.values()),sum(v==en[k] for k,v in d.items()),'NOT TESTED'])
  assert all(v.strip() for v in d.values()),code
  bullets=[d[k] for k in 'photo jigsaw memory slide reveal today album'.split()]
  data=dict(locale=tag,title='Puzzlevado – '+d['jigsaw']+' & '+d['memory'],short=d['intro'],description=d['story']+' '+d['desc'],features=bullets,keywords=', '.join(bullets[:5]),category='Games / Puzzle',screenshots=[d[k] for k in 'intro photo jigsaw memory slide today album voice'.split()],review='NOT TESTED')
  (folder/(tag+'.json')).write_text(json.dumps(data,ensure_ascii=False,indent=2),'utf8')
for f in root.glob('*.webp'):
 with Image.open(f) as im:im.load();assert im.width==im.height
print('Verified',len(locales),'catalogues and',len(list(root.glob('*.webp'))),'decoded images')