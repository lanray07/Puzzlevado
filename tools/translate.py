import json,sys
from pathlib import Path
import ctranslate2,sentencepiece as sp
root=Path(sys.argv[1])
model=ctranslate2.Translator(str(root),compute_type='int8',intra_threads=3)
tok=sp.SentencePieceProcessor(model_file=str(root/'sentencepiece.bpe.model'))
out=Path('app/src/main/assets')
labels="""noVoice Voice input is unavailable on this device. Use the on-screen controls.
home Home
create Create
gallery Collections
daily Challenges
more More
photo Create a photo puzzle
choose Choose a photo
intro Turn your favourite pictures into puzzles.
privacy Your photos stay on this device. Delete a photo to remove its saved puzzles.
play Play
today Daily puzzle
continue Continue
mode Choose a game
jigsaw Jigsaw puzzle
memory Memory pairs
slide Sliding tiles
reveal Mystery picture
jhelp Drag pieces into place. Join neighbouring pieces or tap a piece to rotate it when rotation is enabled.
mhelp Turn over two cards to find identical pictures.
shelp Tap a tile beside the empty space to move it. Put the picture back together.
rhelp Find the next number in order to uncover the picture.
next Next
moves Moves
hint Hint
preview Preview
pause Pause
again Play again
won Puzzle complete!
back Back
close Close
save Save
album Family albums
name Name
delete Delete
confirm This cannot be undone. Continue?
settings Settings
large Large pieces
relax Relax without a timer
contrast High contrast
dark Dark theme
motion Reduce motion
sound Sound effects
music Music
voice Voice commands
listen Listen
speak Spoken feedback
mic Your device's speech service may process speech online. Tap Listen to allow microphone access.
error Unavailable. Please try again or use the touch controls.
players Players
child Child mode
adult Ask an adult to solve this sum.
games Saved games
done Completed puzzles
best Best time
language Language
auto Automatic
rotate Rotate
rotation Piece rotation
zoom Zoom
edges Edges first
premium Unlock all pictures and unlimited photo puzzles with one purchase.
restore Restore purchases
buy Buy once
backup Export backup
import Restore backup
warning Backups include private photos. Choose a safe location. Restoring replaces all local games and photos.
remind Daily reminder
suggest Recommended for you
size Grid size
start Get started
new New player
wrong Try again
empty No pictures yet
library Picture library
remove Delete all data
reset Restart
loading Loading…
free You can save three photos for free.
story Make a puzzle from a family photo. Choose a picture, adjust the crop and play at your own pace.
desc Play offline with jigsaws, matching cards, sliding tiles and hidden pictures. Save your progress and come back to a daily puzzle. Includes optional purchases.
keywords photo puzzle, jigsaw, memory game, offline games
why Try fewer pieces for a relaxed game.
goal Match the picture
success Saved
undo Undo
shuffle Shuffle
privacyTitle Privacy
results Achievements
local On this device
help How to play
cancel Cancel
pin Adult access
light Brightness
flip Mirror image
guide Show outline
time Time
fits Use this picture
locked More pictures
title Photo puzzles and memory games"""
en=dict(x.split(' ',1) for x in labels.splitlines())
for lang in "en es fr de it pt nl pl sv ja hi ar tr id ko zh".split():
 file=out/(lang+'.json')
 d=json.loads(file.read_text('utf8')) if file.exists() else {}
 keys=[k for k in en if k not in d]
 if lang=='en': d=en
 elif keys:
  src=[['__en__']+tok.encode(en[k],out_type=str)+['</s>'] for k in keys]
  r=model.translate_batch(src,target_prefix=[['__'+lang+'__']]*len(keys),beam_size=3,max_batch_size=24,max_decoding_length=80)
  d.update({k:tok.decode(v.hypotheses[0][1:]) for k,v in zip(keys,r)})
 file.write_text(json.dumps(d,ensure_ascii=False,indent=1),'utf8')
 print(lang,len(d),flush=True)