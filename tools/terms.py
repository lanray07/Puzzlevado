import json
from pathlib import Path
keys='edges guide speak results done best next mic free'.split()
terms="""es Bordes primero|Mostrar guía|Respuestas habladas|Logros|Puzles completados|Mejor tiempo|Siguiente|El servicio de voz del dispositivo puede procesar tu voz en línea. Pulsa Escuchar para permitir el acceso al micrófono.|Puedes guardar tres fotos gratis.
fr Bords d’abord|Afficher le modèle|Réponses vocales|Succès|Puzzles terminés|Meilleur temps|Suivant|Le service vocal de votre appareil peut traiter votre voix en ligne. Touchez Écouter pour autoriser l’accès au micro.|Vous pouvez enregistrer trois photos gratuitement.
de Zuerst die Ränder|Vorlage anzeigen|Sprachausgabe|Erfolge|Gelöste Puzzles|Bestzeit|Weiter|Der Sprachdienst deines Geräts kann Sprache online verarbeiten. Tippe auf Zuhören, um Zugriff auf das Mikrofon zu erlauben.|Du kannst drei Fotos kostenlos speichern.
it Prima i bordi|Mostra guida|Risposte vocali|Traguardi|Puzzle completati|Tempo migliore|Avanti|Il servizio vocale del dispositivo può elaborare la voce online. Tocca Ascolta per consentire l’accesso al microfono.|Puoi salvare tre foto gratis.
pt Bordas primeiro|Mostrar guia|Respostas por voz|Conquistas|Jogos concluídos|Melhor tempo|Seguinte|O serviço de voz do dispositivo pode processar a voz online. Toque em Ouvir para permitir o acesso ao microfone.|Pode guardar três fotos grátis.
nl Eerst de randen|Voorbeeld tonen|Gesproken feedback|Prestaties|Voltooide puzzels|Beste tijd|Volgende|De spraakdienst van je apparaat kan spraak online verwerken. Tik op Luisteren om toegang tot de microfoon toe te staan.|Je kunt drie foto's gratis opslaan.
pl Najpierw brzegi|Pokaż wzór|Odpowiedzi głosowe|Osiągnięcia|Ułożone puzzle|Najlepszy czas|Dalej|Usługa głosowa urządzenia może przetwarzać mowę online. Stuknij Słuchaj, aby zezwolić na dostęp do mikrofonu.|Możesz zapisać trzy zdjęcia za darmo.
sv Kanter först|Visa mall|Talade svar|Prestationer|Lösta pussel|Bästa tid|Nästa|Enhetens taltjänst kan bearbeta tal online. Tryck på Lyssna för att tillåta mikrofonåtkomst.|Du kan spara tre foton gratis.
ja 外枠から|ガイドを表示|音声読み上げ|実績|完成したパズル|ベストタイム|次の数字|端末の音声サービスが音声をオンラインで処理する場合があります。「聞き取る」をタップしてマイクの使用を許可してください。|写真は3枚まで無料で保存できます。
hi पहले किनारे|नमूना दिखाएँ|बोलकर जवाब दें|उपलब्धियाँ|हल की गई पहेलियाँ|सबसे अच्छा समय|अगला|डिवाइस की वॉइस सेवा आपकी आवाज़ को ऑनलाइन प्रोसेस कर सकती है। माइक्रोफ़ोन की अनुमति देने के लिए सुनें पर टैप करें।|तीन फ़ोटो मुफ़्त में सहेजें।
ar الحواف أولًا|إظهار الدليل|ردود صوتية|الإنجازات|الأحاجي المكتملة|أفضل وقت|التالي|قد تعالج خدمة الصوت على جهازك الكلام عبر الإنترنت. اضغط على «استماع» للسماح باستخدام الميكروفون.|يمكنك حفظ ثلاث صور مجانًا.
tr Önce kenarlar|Kılavuzu göster|Sesli geri bildirim|Başarılar|Tamamlanan bulmacalar|En iyi süre|Sıradaki|Cihazınızın ses hizmeti konuşmayı çevrimiçi işleyebilir. Mikrofona erişim izni vermek için Dinle’ye dokunun.|Üç fotoğrafı ücretsiz kaydedebilirsiniz.
id Tepi dahulu|Tampilkan panduan|Umpan balik suara|Pencapaian|Puzzle selesai|Waktu terbaik|Berikutnya|Layanan suara perangkat dapat memproses ucapan secara daring. Ketuk Dengarkan untuk mengizinkan akses mikrofon.|Anda dapat menyimpan tiga foto gratis.
ko 가장자리 먼저|가이드 표시|음성 안내|업적|완성한 퍼즐|최고 기록|다음 숫자|기기 음성 서비스가 음성을 온라인으로 처리할 수 있습니다. 듣기를 탭하여 마이크 접근을 허용하세요.|사진 세 장을 무료로 저장할 수 있습니다.
zh 边缘优先|显示参考图|语音反馈|成就|已完成的拼图|最佳时间|下一个|设备的语音服务可能会在线处理语音。点按“聆听”以允许使用麦克风。|可免费保存三张照片。
zh-TW 邊緣優先|顯示參考圖|語音回饋|成就|已完成的拼圖|最佳時間|下一個|裝置的語音服務可能會在線上處理語音。點選「聆聽」以允許使用麥克風。|可免費儲存三張照片。"""
rows=dict(row.split(' ',1) for row in terms.splitlines())
for f in Path('app/src/main/assets').glob('*.json'):
 lang=f.stem.split('-')[0]
 if lang=='en':continue
 d=json.loads(f.read_text('utf8'))
 d.update(dict(zip(keys,rows.get(f.stem,rows[lang]).split('|'),strict=True)))
 if f.stem=='pt':d['free']='Você pode salvar três fotos grátis.'
 if f.stem=='es-419':d['done']='Rompecabezas completados'
 f.write_text(json.dumps(d,indent=1,ensure_ascii=False),'utf8')