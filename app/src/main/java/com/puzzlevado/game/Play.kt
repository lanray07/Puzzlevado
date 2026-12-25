package com.puzzlevado.game

import android.graphics.Bitmap
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.*
import androidx.compose.ui.semantics.*
import androidx.compose.foundation.lazy.*
import kotlinx.coroutines.*

@OptIn(ExperimentalLayoutApi::class)
@Composable fun Editor(t:Words,source:Bitmap,album:String,name:(String)->Unit,cancel:()->Unit,save:(Bitmap)->Unit){
 var angle by remember{mutableIntStateOf(0)}
 var mirror by remember{mutableStateOf(false)}
 var zoom by remember{mutableFloatStateOf(1f)}
 var x by remember{mutableFloatStateOf(0f)}
 var y by remember{mutableFloatStateOf(0f)}
 var light by remember{mutableFloatStateOf(0f)}
 val preview=remember(source){val f=640f/maxOf(source.width,source.height);Bitmap.createScaledBitmap(source,maxOf(1,(source.width*f).toInt()),maxOf(1,(source.height*f).toInt()),true)}
 val bmp=remember(angle,mirror,zoom,x,y,light){crop(preview,angle,mirror,zoom,x,y,light)}
 Page{
    Heading(t("photo"))
    Image(bmp.asImageBitmap(),t("preview"),Modifier.align(Alignment.CenterHorizontally).sizeIn(maxHeight=360.dp,maxWidth=360.dp).aspectRatio(1f).clip(round).pointerInput(Unit){
        detectTransformGestures{_,pan,scale,_->
            zoom=(zoom*scale).coerceIn(1f,4f)
            x=(x+pan.x*2/size.width).coerceIn(-1f,1f)
            y=(y+pan.y*2/size.height).coerceIn(-1f,1f)
        }
    })
    FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)){
        Action(t("rotate")){angle=(angle+90)%360}
        Action(t("flip")){mirror=!mirror}
        Action(t("reset")){angle=0;mirror=false;x=0f;y=0f;light=0f;zoom=1f}
    }
    Text(t("zoom"));Slider(zoom,{zoom=it},valueRange=1f..4f)
    Text(t("light"));Slider(light,{light=it},valueRange=-65f..65f)
    OutlinedTextField(album,{name(it.take(48))},label={Text(t("album"))},singleLine=true)
    Action(t("fits"),true){save(crop(source,angle,mirror,zoom,x,y,light))}
    Action(t("cancel"),run=cancel)
 }
}

// Only this text observes clock ticks. Rebuilding the tray and the board once
// per second during a drag causes visible stalls on older Fire tablets.
@Composable private fun MoveClock(t:Words,moves:Int,seconds:IntState){
    Text(t("moves")+" "+t.num(moves)+"    "+clockText(seconds.intValue,t.locale))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable fun Play(vm:Model,t:Words,g:Game,id:String,foreground:Boolean,paused:Boolean,pause:(Boolean)->Unit,
 flag:(String)->Boolean,commands:(Map<String,()->Unit>)->Unit,mic:(()->Unit)?,exit:()->Unit,replay:()->Unit,save:()->Unit,sound:()->Unit){
 val bmp by produceState<Result<Bitmap>?>(null,id){value=runCatching{vm.bitmap(id)}}
 val image=bmp?.getOrNull()
 if(image==null){Page{Text(t(if(bmp==null)"loading" else "error"));Action(t("back"),run=exit)};return}
 val history=remember(g){ArrayDeque<String>()}
 var previous by remember(g){mutableStateOf(g.encode())}
 var selection by remember(g){mutableIntStateOf(-1)}
 var rev by remember(g){mutableIntStateOf(0)}
 val elapsed=remember(g){mutableIntStateOf(g.seconds)}
 var preview by remember(g){mutableStateOf(false)}
 var hint by remember(g){mutableIntStateOf(-1)}
 var edge by remember(g){mutableStateOf(false)}
 var guide by remember(g){mutableStateOf(flag("guide"))}
 var help by remember(g){mutableStateOf(false)}
 val solved=remember(g,rev){g.solved}
 val currentSave by rememberUpdatedState(save)
 DisposableEffect(g){onDispose{currentSave()}}
 LaunchedEffect(g,foreground,paused,solved){
    if(!foreground || paused || solved){save();return@LaunchedEffect}
    while(true){
        delay(1000)
        g.seconds++
        elapsed.intValue=g.seconds
        if(g.seconds%5==0)currentSave()
    }
 }
 LaunchedEffect(g,g.second){
    if(g.second>=0){delay(1000);g.conceal();rev++;save()}
 }
 fun tip(){hint=g.hint();edge=false;g.hints++;rev++;save()}
 fun look(){preview=!preview}
 SideEffect{commands(mapOf("hint" to {tip()},"preview" to {look()},"pause" to {pause(true)},"continue" to {pause(false)},"home" to exit))}
 val fade by animateFloatAsState(if(solved)1f else .985f,tween(if(flag("motion"))0 else 300))
 BoxWithConstraints(Modifier.fillMaxSize()){
    val wide=maxWidth>maxHeight
    val controlLimit=maxHeight*.42f
    val gameBoard:@Composable (Modifier)->Unit={modifier->
        Box(modifier.background(navy),contentAlignment=Alignment.Center){
            if(!paused)Board(g,image,rev,preview,guide,edge,selection,{selection=it},hint,t(g.mode.key)+" · "+t(g.mode.help),t.locale,Modifier.fillMaxSize().scale(fade)){commit->
                rev++
                if(commit){if(history.size>=40)history.removeFirst();history.addLast(previous);previous=g.encode();hint=-1;save();sound()}
            } else Action(t("continue"),true){pause(false)}
        }
    }
    val controls:@Composable ()->Unit={
        Column(Modifier.verticalScroll(rememberScrollState()).padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
            Row(verticalAlignment=Alignment.CenterVertically){
                Box(Modifier.weight(1f)){Heading(t(if(solved)"won" else g.mode.key))}
                TextButton(onClick=exit){Text(t("home"))}
            }
            if(!flag("relax"))MoveClock(t,g.moves,elapsed)
            if(!solved && !paused && g.mode==Mode.CUT){
                LazyRow(horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    items(g.order.filter{g.pieces[it].group>=0 && (!edge || g.edges(it).contains(0))},key={it}){i->
                        val part=remember(image,g,i){
                            val w=image.width/g.n
                            Bitmap.createBitmap(image,i%g.n*w,i/g.n*w,w,w).asImageBitmap()
                        }
                        Image(part,t("jigsaw")+" "+t.num(i+1),Modifier.size(52.dp).border(if(i==selection)3.dp else 1.dp,if(i==selection)gold else navy).clickable{
                            g.move(i,0f,0f);selection=i;hint=-1;rev++
                        })
                    }
                }
            }
            if(!solved && g.mode==Mode.PAIRS)Text(t.num(g.found.size/2)+" / "+t.num(g.count/2))
            if(!solved && g.mode==Mode.FIND)Text(t("next")+"   "+t.num(g.found.size+1))
            if(solved){Action(t("again"),true,replay)}
            else FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)){
                Action(t(if(paused)"continue" else "pause"),paused){pause(!paused)}
                if(!paused){
                    Action(t("hint"),true){tip()}
                    if(g.mode!=Mode.FIND && g.mode!=Mode.PAIRS)Action(t("preview"),preview){look()}
                    if(history.isNotEmpty() && g.mode!=Mode.PAIRS)Action(t("undo")){
                        g.restore(history.removeLast());previous=g.encode();selection=-1;hint=-1;rev++;save()
                    }
                    Action(t("help")){help=true}
                    if(g.mode==Mode.CUT){
                        Action(t("edges"),edge){edge=!edge};Action(t("guide"),guide){guide=!guide}
                    }
                }
                if(mic!=null)Action(t("voice"),run=mic)
            }
            if(wide && !solved) Text(t(g.mode.help))
        }
    }
    if(wide)Row{gameBoard(Modifier.weight(1f).fillMaxHeight());Box(Modifier.fillMaxWidth(.34f)){controls()}}
    else Column{gameBoard(Modifier.fillMaxWidth().weight(1f));Box(Modifier.heightIn(max=controlLimit)){controls()}}
 }
 if(help)AlertDialog({help=false},title={Heading(t("help"))},text={Text(t(g.mode.help))},
    confirmButton={TextButton(onClick={help=false}){Text(t("close"))}})
}
