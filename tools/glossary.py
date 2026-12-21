from pathlib import Path
import json,csv,opencc
root=Path('app/src/main/assets')
keys="home create gallery daily more photo choose intro play today continue mode jigsaw memory slide reveal voice hint pause preview help moves again won back start album games settings players listen".split()
rows="""es Inicio|Crear|Colecciones|Retos|Más|Crear un puzle con una foto|Elegir foto|Convierte tus fotos favoritas en puzles.|Jugar|Puzle diario|Continuar|Elige un juego|Rompecabezas|Buscar parejas|Puzle deslizante|Imagen oculta|Comandos de voz|Pista|Pausa|Vista previa|Cómo jugar|Movimientos|Volver a jugar|¡Puzle completado!|Volver|Empezar|Álbumes familiares|Partidas guardadas|Ajustes|Jugadores|Escuchar
fr Accueil|Créer|Collections|Défis|Plus|Créer un puzzle photo|Choisir une photo|Transformez vos photos préférées en puzzles.|Jouer|Puzzle du jour|Continuer|Choisissez un jeu|Puzzle classique|Jeu de paires|Taquin|Image mystère|Commandes vocales|Indice|Pause|Aperçu|Comment jouer|Coups|Rejouer|Puzzle terminé !|Retour|Commencer|Albums de famille|Parties sauvegardées|Paramètres|Joueurs|Écouter
de Start|Erstellen|Sammlungen|Aufgaben|Mehr|Fotopuzzle erstellen|Foto auswählen|Mach aus deinen Lieblingsfotos Puzzles.|Spielen|Tagespuzzle|Fortsetzen|Spiel auswählen|Legepuzzle|Paare finden|Schiebepuzzle|Geheimbild|Sprachbefehle|Tipp|Pause|Vorschau|Spielanleitung|Züge|Noch einmal|Puzzle gelöst!|Zurück|Los geht’s|Familienalben|Gespeicherte Spiele|Einstellungen|Spieler|Zuhören
it Home|Crea|Raccolte|Sfide|Altro|Crea un puzzle fotografico|Scegli una foto|Trasforma le tue foto preferite in puzzle.|Gioca|Puzzle del giorno|Continua|Scegli un gioco|Puzzle classico|Trova le coppie|Puzzle scorrevole|Immagine misteriosa|Comandi vocali|Suggerimento|Pausa|Anteprima|Come giocare|Mosse|Gioca ancora|Puzzle completato!|Indietro|Inizia|Album di famiglia|Partite salvate|Impostazioni|Giocatori|Ascolta
pt Início|Criar|Coleções|Desafios|Mais|Criar quebra-cabeça com foto|Escolher foto|Transforme suas fotos favoritas em quebra-cabeças.|Jogar|Desafio diário|Continuar|Escolha um jogo|Quebra-cabeça|Jogo da memória|Peças deslizantes|Imagem secreta|Comandos de voz|Dica|Pausa|Prévia|Como jogar|Jogadas|Jogar novamente|Desafio concluído!|Voltar|Começar|Álbuns de família|Jogos salvos|Configurações|Jogadores|Ouvir
nl Start|Maken|Collecties|Uitdagingen|Meer|Fotopuzzel maken|Foto kiezen|Maak puzzels van je favoriete foto's.|Spelen|Dagpuzzel|Doorgaan|Kies een spel|Legpuzzel|Paren zoeken|Schuifpuzzel|Verborgen afbeelding|Spraakopdrachten|Hint|Pauze|Voorbeeld|Spelregels|Zetten|Opnieuw spelen|Puzzel opgelost!|Terug|Beginnen|Familiealbums|Opgeslagen spellen|Instellingen|Spelers|Luisteren
pl Start|Utwórz|Kolekcje|Wyzwania|Więcej|Ułóż puzzle ze zdjęcia|Wybierz zdjęcie|Zamień ulubione zdjęcia w puzzle.|Graj|Puzzle dnia|Kontynuuj|Wybierz grę|Puzzle klasyczne|Znajdź pary|Przesuwanka|Ukryty obraz|Polecenia głosowe|Podpowiedź|Pauza|Podgląd|Jak grać|Ruchy|Zagraj ponownie|Puzzle ułożone!|Wróć|Zacznij|Albumy rodzinne|Zapisane gry|Ustawienia|Gracze|Słuchaj
sv Start|Skapa|Samlingar|Utmaningar|Mer|Skapa ett fotopussel|Välj foto|Gör pussel av dina favoritbilder.|Spela|Dagens pussel|Fortsätt|Välj spel|Pussel|Hitta par|Skjutpussel|Hemlig bild|Röstkommandon|Ledtråd|Paus|Förhandsvisning|Spelregler|Drag|Spela igen|Pusslet är klart!|Tillbaka|Börja|Familjealbum|Sparade spel|Inställningar|Spelare|Lyssna
ja ホーム|作成|コレクション|チャレンジ|その他|写真でパズルを作る|写真を選ぶ|お気に入りの写真をパズルにしよう。|遊ぶ|今日のパズル|続ける|ゲームを選ぶ|ジグソーパズル|神経衰弱|スライドパズル|かくれた絵|音声コマンド|ヒント|一時停止|見本|遊び方|手数|もう一度|完成！|戻る|始める|家族のアルバム|保存したゲーム|設定|プレイヤー|聞き取る
hi होम|बनाएँ|संग्रह|चुनौतियाँ|और|फ़ोटो से पहेली बनाएँ|फ़ोटो चुनें|अपनी पसंदीदा तस्वीरों से पहेलियाँ बनाएँ।|खेलें|आज की पहेली|जारी रखें|खेल चुनें|जिगसॉ पहेली|जोड़े मिलाएँ|टाइल खिसकाएँ|छिपी तस्वीर|वॉइस कमांड|संकेत|रोकें|झलक|कैसे खेलें|चालें|फिर खेलें|पहेली पूरी हुई!|वापस|शुरू करें|परिवार के एल्बम|सहेजे गए खेल|सेटिंग|खिलाड़ी|सुनें
ar الرئيسية|إنشاء|المجموعات|التحديات|المزيد|إنشاء أحجية من صورة|اختيار صورة|حوّل صورك المفضلة إلى أحاجي.|العب|أحجية اليوم|متابعة|اختر لعبة|تركيب الصور|تطابق الأزواج|مربعات منزلقة|الصورة المخفية|الأوامر الصوتية|تلميح|إيقاف مؤقت|معاينة|طريقة اللعب|الحركات|العب مجددًا|اكتملت الأحجية!|رجوع|ابدأ|ألبومات العائلة|الألعاب المحفوظة|الإعدادات|اللاعبون|استماع
tr Ana sayfa|Oluştur|Koleksiyonlar|Görevler|Diğer|Fotoğraftan yapboz oluştur|Fotoğraf seç|En sevdiğin fotoğrafları yapboza dönüştür.|Oyna|Günün yapbozu|Devam et|Oyun seç|Yapboz|Eşleri bul|Kaydırmalı bulmaca|Gizli resim|Sesli komutlar|İpucu|Duraklat|Ön izleme|Nasıl oynanır|Hamleler|Tekrar oyna|Tamamlandı!|Geri|Başla|Aile albümleri|Kayıtlı oyunlar|Ayarlar|Oyuncular|Dinle
id Beranda|Buat|Koleksi|Tantangan|Lainnya|Buat puzzle foto|Pilih foto|Ubah foto favorit menjadi puzzle.|Main|Puzzle harian|Lanjutkan|Pilih permainan|Susun gambar|Cari pasangan|Puzzle geser|Gambar misteri|Perintah suara|Petunjuk|Jeda|Pratinjau|Cara bermain|Langkah|Main lagi|Puzzle selesai!|Kembali|Mulai|Album keluarga|Permainan tersimpan|Pengaturan|Pemain|Dengarkan
ko 홈|만들기|컬렉션|도전|더 보기|사진 퍼즐 만들기|사진 선택|좋아하는 사진으로 퍼즐을 만들어 보세요.|시작|오늘의 퍼즐|계속하기|게임 선택|직소 퍼즐|짝 맞추기|슬라이딩 퍼즐|숨은 그림|음성 명령|힌트|일시 정지|미리 보기|게임 방법|이동 횟수|다시 하기|퍼즐 완성!|뒤로|시작하기|가족 앨범|저장한 게임|설정|플레이어|듣기
zh 首页|制作|合集|挑战|更多|制作照片拼图|选择照片|将喜爱的照片变成拼图。|开始游戏|每日拼图|继续|选择游戏|经典拼图|记忆配对|滑块拼图|神秘图片|语音指令|提示|暂停|预览|玩法|步数|再玩一次|拼图完成！|返回|开始|家庭相册|已保存的游戏|设置|玩家|聆听"""
def read(code):return json.loads((root/(code+'.json')).read_text('utf8'))
def write(code,data):(root/(code+'.json')).write_text(json.dumps(data,ensure_ascii=False,indent=1),'utf8')
for r in rows.splitlines():
 code,s=r.split(' ',1)
 d=read(code)
 assert len(s.split('|'))==len(keys),code
 d.update(dict(zip(keys,s.split('|'))))
 write(code,d)
for code,conv in [('zh','t2s'),('zh-TW','s2tw')]:
 cc=opencc.OpenCC(conv)
 write(code,{k:cc.convert(v) for k,v in read('zh').items()})
for code in ['en-US','en-AU','es-419','fr-CA','pt-PT']:
 d=read(code[:2])
 if code=='en-US':d={k:v.replace('favourite','favorite').replace('neighbour','neighbor') for k,v in d.items()}
 if code=='pt-PT':d.update(jigsaw='Puzzle',photo='Criar um puzzle com foto',settings='Definições',games='Jogos guardados',intro='Transforme as suas fotografias favoritas em puzzles.')
 if code=='es-419':d={k:v.replace('puzles','rompecabezas').replace('puzle','rompecabezas').replace('Puzle','Rompecabezas') for k,v in d.items()}
 write(code,d)
