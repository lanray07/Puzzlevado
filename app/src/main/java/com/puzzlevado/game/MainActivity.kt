package com.puzzlevado.game

import android.Manifest
import android.graphics.Bitmap
import android.os.*
import android.widget.Toast
import androidx.activity.*
import androidx.activity.compose.*
import androidx.activity.result.contract.ActivityResultContracts.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.*
import kotlinx.coroutines.*
import java.time.LocalDate
import java.time.format.*
import java.util.*

val navy=Color(0xff17354a)
val gold=Color(0xfff4ca88)
val ivory=Color(0xfffff8ee)
val round=RoundedCornerShape(22.dp)
val routes=listOf("home","create","gallery","daily","more")
val symbols=listOf(Icons.Default.Home,Icons.Default.Add,Icons.Default.List,Icons.Default.Star,Icons.Default.Settings)
class MainActivity:ComponentActivity(){
 val vm:Model by viewModels()
 private val store by lazy{Store(applicationContext)}
 override fun onCreate(state:Bundle?){
    super.onCreate(state);enableEdgeToEdge()
    store.register()
    setContent{App(vm,store)}
 }
 override fun onResume(){
    super.onResume()
    store.refresh()
 }
}

@Composable fun Heading(s:String,large:Boolean=false){
 Text(s,fontFamily=FontFamily.Serif,fontWeight=FontWeight.Bold,fontSize=if(large)32.sp else 23.sp,lineHeight=if(large)39.sp else 29.sp)
}
@Composable fun Action(label:String,primary:Boolean=false,run:()->Unit){
 val mod=Modifier.heightIn(min=48.dp)
 if(primary) Button(onClick=run,modifier=mod,colors=ButtonDefaults.buttonColors(containerColor=gold,contentColor=navy)){
    Text(label,fontWeight=FontWeight.Bold)
 } else OutlinedButton(onClick=run,modifier=mod){Text(label)}
}
@Composable fun Setting(label:String,value:Boolean,change:(Boolean)->Unit){
 Row(Modifier.fillMaxWidth().heightIn(min=54.dp).clickable{change(!value)},verticalAlignment=Alignment.CenterVertically){
    Text(label,Modifier.weight(1f));Switch(value,onCheckedChange=change)
 }
}
@Composable fun Picture(vm:Model,id:String,mod:Modifier,small:Boolean=true,label:String?=null){
 val bmp by produceState<Bitmap?>(null,id,small){value=runCatching{vm.bitmap(id,small)}.getOrNull()}
 Box(mod.clip(round).background(navy)){
    bmp?.let{Image(it.asImageBitmap(),label,Modifier.fillMaxSize(),contentScale=ContentScale.Crop)}
 }
}
@Composable fun Hero(vm:Model,id:String,title:String,button:String,run:()->Unit){
 Box(Modifier.fillMaxWidth().height(247.dp).clip(round).background(navy).clickable(onClick=run)){
    val tablet=LocalConfiguration.current.screenWidthDp>=800
    if(tablet){
        Picture(vm,id,Modifier.align(Alignment.CenterEnd).fillMaxWidth(.47f).fillMaxHeight(),false)
        val colors=listOf(navy,navy.copy(.7f),Color.Transparent)
        Box(Modifier.align(Alignment.CenterEnd).fillMaxWidth(.47f).fillMaxHeight().background(
            Brush.horizontalGradient(if(LocalLayoutDirection.current==LayoutDirection.Rtl)colors.reversed() else colors,endX=620f)))
    }else{
        Picture(vm,id,Modifier.fillMaxSize(),false)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent,navy.copy(.95f)))))
    }
    Column(Modifier.align(if(tablet)Alignment.CenterStart else Alignment.BottomStart).fillMaxWidth(if(tablet).57f else 1f).padding(22.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
        CompositionLocalProvider(LocalContentColor provides Color.White){Heading(title,true)}
        Action(button,true,run)
    }
 }
}
@Composable fun Page(content:@Composable ColumnScope.()->Unit){
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=20.dp,vertical=12.dp),
    verticalArrangement=Arrangement.spacedBy(14.dp),content=content)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable fun App(vm:Model,store:Store){
 val ctx=LocalContext.current
 val activity=ctx as MainActivity
 val settings by vm.prefs.collectAsState()
 if(settings==null)return
 fun pref(k:String,default:String="")=settings?.get(stringPreferencesKey(k))?:default
 fun flag(k:String)=pref(k,if(k=="sound" || k=="guide")"1" else "0")=="1"
 fun set(k:String,on:Boolean)=vm.set(k,if(on)"1" else "0")
 val tag=pref("language")
 val locale=if(tag.isBlank())LocalConfiguration.current.locales[0] else Locale.forLanguageTag(tag)
 val t=remember(locale){Words(ctx,locale)}
 val scope=rememberCoroutineScope()
 val audio=remember{Audio(ctx)}
 val voice=remember{Voice(ctx)}
 var foreground by remember{mutableStateOf(true)}
 DisposableEffect(Unit){
    val observer=LifecycleEventObserver{_,e->if(e==Lifecycle.Event.ON_STOP)foreground=false else if(e==Lifecycle.Event.ON_START)foreground=true}
    activity.lifecycle.addObserver(observer)
    onDispose{activity.lifecycle.removeObserver(observer);voice.close();audio.close()}
 }
 var page by rememberSaveable{mutableStateOf(if(flag("seen"))"home" else "welcome")}
 var state by remember{mutableStateOf<Game?>(null)}
 // A live board owns its state. Observing Room here during play would rebuild
 // the entire screen after every committed move and every periodic save.
 val all=if(page=="play" && state!=null)emptyList() else vm.games.collectAsState().value
 val photos by vm.photos.collectAsState()
 val player=pref("player","1")
 val mine=all.filter{it.player==player}
 val wins=mine.filter{it.finished}
 val library=photos.filter{it.player==player}
 val players=(pref("players","1").split("\n")+all.map{it.player}+photos.map{it.player}).distinct()
 val child=flag("child")
 var image by rememberSaveable{mutableStateOf("0")}
 var mode by rememberSaveable{mutableStateOf(Mode.CUT)}
 var n by rememberSaveable{mutableIntStateOf(3)}
 var session by rememberSaveable{mutableStateOf("")}
 var raw by remember{mutableStateOf<Bitmap?>(null)}
 var busy by remember{mutableStateOf(false)}
 var confirm by remember{mutableStateOf<(() -> Unit)?>(null)}
 var gate by remember{mutableStateOf<(() -> Unit)?>(null)}
 var album by rememberSaveable{mutableStateOf("")}
 var voiceActions by remember{mutableStateOf<Map<String,()->Unit>>(emptyMap())}
 var mic by remember{mutableStateOf(false)}
 var paused by rememberSaveable{mutableStateOf(false)}
 fun say(key:String){if(flag("speak"))voice.say(t(key),locale)}
 fun toast(k:String){Toast.makeText(ctx,t(k),Toast.LENGTH_SHORT).show()}
 fun task(block:suspend ()->Unit){
    if(busy)return
    busy=true;scope.launch{try{block()}catch(e:Exception){if(e !is CancellationException)toast("error")}finally{busy=false}}
 }
 fun protect(block:()->Unit){if(child)gate=block else block()}
 fun go(p:String){page=p;raw=null;paused=false;voiceActions=emptyMap()}
 fun back(){when(page){"play","setup","more","gallery","create","daily","album"->go("home");else->go("more")}}
 BackHandler(page!="home" && page!="welcome"){back()}
 fun setup(id:String,m:Mode=Mode.CUT){
    if((id.toIntOrNull()?:0) in 28..203 && !store.owned){protect{go("premium")};return}
    image=id;mode=m;n=if(flag("large"))2 else if(m==Mode.PAIRS)4 else 3;go("setup")
 }
 fun start(game:Game,id:String=UUID.randomUUID().toString()){
    session=id;state=game;go("play")
    vm.save(Session(id,player,image,game.encode(),game.solved,System.currentTimeMillis()))
    say(game.mode.help)
 }
 fun resume(s:Session){
    runCatching{val g=Game.decode(s.state);image=s.image;mode=g.mode;n=g.n;start(g,s.id)}.onFailure{toast("error")}
 }
 val date=LocalDate.now()
 val day=date.toEpochDay().toInt()
 val dailyId="daily-$player-$date"
 val dailyImage=Math.floorMod(day,28).toString()
 fun daily(){
    mine.find{it.id==dailyId}?.let{resume(it);return}
    image=dailyImage;mode=Mode.entries[Math.floorMod(day,4)];n=if(flag("large"))2 else if(mode==Mode.PAIRS)4 else 3
    start(Game(mode,n,day),dailyId)
 }
 val capture=remember{java.io.File(ctx.cacheDir,"capture/image.jpg")}
 fun captureUri()=androidx.core.content.FileProvider.getUriForFile(ctx,ctx.packageName+".camera",capture)
 val camera=rememberLauncherForActivityResult(TakePicture()){ok->
    if(ok)task{try{raw=vm.read(captureUri())}finally{capture.delete()}} else capture.delete()
 }
 val picker=rememberLauncherForActivityResult(OpenDocument()){uri->if(uri!=null)task{raw=vm.read(uri)}}
 val export=rememberLauncherForActivityResult(CreateDocument("application/octet-stream")){u->if(u!=null)task{vm.transfer(u,false);toast("success")}}
 val restore=rememberLauncherForActivityResult(OpenDocument()){u->if(u!=null)task{vm.transfer(u,true);vm.set("player","1");go("home");toast("success")}}
 val record=rememberLauncherForActivityResult(RequestPermission()){if(it)voice.listen(locale) else toast("error")}
 val notice=rememberLauncherForActivityResult(RequestPermission()){set("remind",it);schedule(ctx,it,t("today"));if(!it)toast("error")}
 val commands=if(page=="play")voiceActions else mapOf<String,()->Unit>("photo" to {go("create")},"today" to {daily()},"gallery" to {go("gallery")},"home" to {go("home")})+
    Mode.entries.associate{m->m.key to {setup(m.ordinal.toString(),m)}}
 SideEffect{
    voice.onWords={words->
        val action=commands.entries.firstOrNull{e->words.any{it.trim().equals(t(e.key),true)}}?.value
        if(action!=null && !child && foreground)action() else toast("error")
    }
 }
 val current=state
 LaunchedEffect(page,session,all){
    if(page=="play" && state==null && all.isNotEmpty())mine.find{it.id==session}?.let{resume(it)}?:go("home")
 }
 LaunchedEffect(foreground,page,paused,flag("music")){audio.music(foreground && page=="play" && !paused && flag("music"))}
 val dark=flag("dark")
 val scheme=if(dark)darkColorScheme(primary=gold,background=if(flag("contrast"))Color.Black else Color(0xff102737),surface=navy,onSurface=Color.White)
    else lightColorScheme(primary=if(flag("contrast"))Color.Black else navy,background=if(flag("contrast"))Color.White else ivory,surface=ivory,onSurface=navy,secondaryContainer=gold)
 val rtl=android.text.TextUtils.getLayoutDirectionFromLocale(locale)==1
 CompositionLocalProvider(LocalLayoutDirection provides if(rtl)LayoutDirection.Rtl else LayoutDirection.Ltr){
 MaterialTheme(colorScheme=scheme){
 Surface(color=scheme.background,contentColor=scheme.onSurface,modifier=Modifier.fillMaxSize()){
 BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()){
    val wide=maxWidth>=800.dp
    val chrome=page in routes
    val nav:@Composable ()->Unit={
        if(wide) NavigationRail(containerColor=navy){
            Spacer(Modifier.height(18.dp))
            routes.forEachIndexed{i,r->NavigationRailItem(page==r,{go(r)},icon={Icon(symbols[i],null)},label={Text(t(r))},
                colors=NavigationRailItemDefaults.colors(unselectedIconColor=Color.White,unselectedTextColor=Color.White,selectedTextColor=gold,indicatorColor=gold,selectedIconColor=navy))}
        }else NavigationBar(containerColor=scheme.surface){
            routes.forEachIndexed{i,r->NavigationBarItem(page==r,{go(r)},icon={Icon(symbols[i],t(r))},label={Text(t(r),fontSize=11.sp,maxLines=2)},alwaysShowLabel=false)}
        }
    }
    Row {
    if(chrome && wide)nav()
    Column(Modifier.weight(1f)){
        if(page!="play" && page!="welcome"){
            Row(Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically){
                if(!chrome)IconButton(onClick={back()}){Icon(Icons.Default.Close,t("back"))}
                else Image(painterResource(R.drawable.emblem),null,Modifier.size(42.dp))
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f)){Heading(when(page){"home"->"Puzzlevado";"premium"->"Premium";"setup"->t("mode");else->t(page)})}
                if(!child)IconButton(onClick={mic=true}){Icon(painterResource(R.drawable.microphone),t("voice"))}
                TextButton(onClick={protect{go("players")}}){Text(player.take(12))}
            }
        }
        Box(Modifier.weight(1f)){
        key(page,player){
        when(page){
            "welcome"->Page{
                Picture(vm,"2",Modifier.fillMaxWidth().height(if(wide)300.dp else 340.dp),false)
                Heading("Puzzlevado",true);Heading(t("intro"));Text(t("privacy"))
                Action(t("start"),true){set("seen",true);go("home")}
                LanguagePicker(t,tag){vm.set("language",it)}
            }
            "home"->Page{
                Hero(vm,"2",t("intro"),t("photo")){go("create")}
                mine.firstOrNull{!it.finished}?.let{s->
                    Row(Modifier.fillMaxWidth().clip(round).background(scheme.surfaceVariant).clickable{resume(s)}.padding(12.dp),verticalAlignment=Alignment.CenterVertically){
                        Picture(vm,s.image,Modifier.size(64.dp));Spacer(Modifier.width(14.dp))
                        Text(t("continue")+"  ·  "+t(runCatching{Game.decode(s.state).mode.key}.getOrDefault("games")),Modifier.weight(1f))
                        Icon(Icons.Default.PlayArrow,null)
                    }
                }
                Heading(t("mode"))
                val cols=if(wide)4 else 2
                Mode.entries.chunked(cols).forEach{modes->
                    Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){
                        modes.forEach{m->
                            Column(Modifier.weight(1f).clip(round).background(scheme.surfaceVariant).clickable{setup(m.ordinal.toString(),m)}){
                                Picture(vm,m.ordinal.toString(),Modifier.fillMaxWidth().height(if(wide)152.dp else 112.dp),false)
                                Text(t(m.key),Modifier.padding(13.dp),fontWeight=FontWeight.Bold)
                            }
                        }
                    }
                }
                Action(t("today"),true){daily()}
                Heading(t("suggest"))
                val suggested=Mode.entries.minBy{m->wins.count{it.state.startsWith("1|${m.name}|")}}
                val suggestedId=(0..27).firstOrNull{i->wins.none{it.image==i.toString()}}?:day%28
                Text(t("why"));Action(t(suggested.key)){setup(suggestedId.toString(),suggested);n=2}
            }
            "create"->if(raw==null)Page{
                Hero(vm,"3",t("photo"),t("choose")){
                    protect{if(photos.size>=3 && !store.owned)go("premium") else picker.launch(arrayOf("image/*"))}
                }
                if(android.content.Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE).resolveActivity(ctx.packageManager)!=null)
                    Action(t("camera")){protect{
                        if(photos.size>=3 && !store.owned)go("premium")
                        else runCatching{capture.parentFile?.mkdirs();camera.launch(captureUri())}.onFailure{toast("error")}
                    }}
                Text(t("privacy"));if(!store.owned)Text(t("free"))
                Action(t("album")){go("album")}
                if(library.isEmpty())Text(t("empty"))
            }else Editor(t,raw!!,album,{album=it},{raw=null}){bmp->
                task{val id=vm.store(player,album,bmp);setup(id)}
            }
            "album"->Page{
                val selected=remember{mutableStateListOf<String>()}
                if(library.isEmpty())Text(t("empty"))
                Action(t("photo"),true){go("create")}
                Heading(t("memory"))
                Text(t("choose")+" · "+t.num(selected.size)+" / "+t.num(if(selected.size>2)8 else 2))
                if(selected.size==2 || selected.size==8)Action(t("play"),true){
                    image=selected.joinToString("+");mode=Mode.PAIRS;n=if(selected.size==2)2 else 4
                    start(Game(mode,n,kotlin.random.Random.nextInt()))
                }
                library.groupBy{it.album}.forEach{(a,pics)->
                    Text(a.ifBlank{t("album")})
                    Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(12.dp)){
                        pics.forEach{p->Column{
                            Picture(vm,p.id,Modifier.size(174.dp).clickable{setup(p.id)},false,t("play"))
                            Row(verticalAlignment=Alignment.CenterVertically){
                                Checkbox(p.id in selected,{if(it && selected.size<8)selected.add(p.id) else selected.remove(p.id)})
                                Text(t("memory"))
                            }
                            TextButton(onClick={protect{confirm={vm.delete(p.id)}}}){Text(t("delete"))}
                        }}
                    }
                }
            }
            "gallery"->{
                var section by remember{mutableIntStateOf(-1)}
                Column{
                    Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal=14.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                        FilterChip(section<0,{section=-1},{Text(t("library"))})
                        repeat(5){k->FilterChip(section==k,{section=k},{Picture(vm,(5+k).toString(),Modifier.size(56.dp))})}
                        Action(t("album")){go("album")}
                    }
                    LazyVerticalGrid(GridCells.Adaptive(144.dp),contentPadding=PaddingValues(16.dp),horizontalArrangement=Arrangement.spacedBy(12.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                        items(((0..3)+(204..219)+(4..203)).filter{section<0 || it in 4..203 && it%5==section}){i->
                            Box(Modifier.aspectRatio(1f).clickable{setup(i.toString())}){
                                Picture(vm,i.toString(),Modifier.fillMaxSize(),true,t("play")+" "+t.num(i+1))
                                if(i in 28..203 && !store.owned) Icon(Icons.Default.Lock,t("locked"),Modifier.padding(8.dp).background(navy,round).padding(6.dp),tint=gold)
                            }
                        }
                    }
                }
            }
            "setup"->Page{
                Picture(vm,image,Modifier.fillMaxWidth().height(225.dp),false)
                FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    Mode.entries.forEach{m->FilterChip(mode==m,{mode=m;n=if(flag("large"))2 else if(m==Mode.PAIRS)4 else 3},{Text(t(m.key))})}
                }
                Text(t(mode.help));Heading(t("size"))
                FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    val sizes=when(mode){Mode.PAIRS->listOf(2,4,6);Mode.CUT->listOf(2,3,4,5,6,7,8);else->listOf(2,3,4,5)}
                    sizes.forEach{k->FilterChip(n==k,{n=k},{Text(t.num(k)+" × "+t.num(k))})}
                }
                if(mode==Mode.CUT)Setting(t("rotation"),flag("rotation")){set("rotation",it)}
                Action(t("play"),true){start(Game(mode,n,kotlin.random.Random.nextInt(),mode==Mode.CUT && flag("rotation")))}
            }
            "play"->if(current!=null) Play(vm,t,current,image,foreground,paused,{paused=it},::flag,
                {if(voiceActions.keys!=it.keys)voiceActions=it},if(child)null else {{mic=true}},{go("home")},
                {start(Game(current.mode,current.n,kotlin.random.Random.nextInt(),current.rotation))},
                {encoded->vm.save(Session(session,player,image,encoded,current.solved,System.currentTimeMillis()))},
                {if(flag("sound"))audio.play(current.solved);if(current.solved)say("won")})
            "daily"->Page{
                Hero(vm,dailyImage,date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)),t(if(mine.any{it.id==dailyId && it.finished})"won" else "today")){daily()}
                Heading(t("results"));Text(t("done")+"   "+t.num(wins.size))
                Mode.entries.forEach{m->
                    val scores=wins.filter{it.state.startsWith("1|${m.name}|")}.mapNotNull{runCatching{Game.decode(it.state)}.getOrNull()}
                    Row(verticalAlignment=Alignment.CenterVertically){
                        Icon(Icons.Default.Star,null,tint=if(scores.isEmpty())Color.Gray else Color(0xffcf912c))
                        Text("  "+t(m.key)+" · "+t.num(scores.size))
                    }
                    scores.minOfOrNull{it.seconds}?.let{Text(t("best")+"  "+clockText(it,locale))}
                }
            }
            "more"->Page{
                listOf("games","players","voice","settings","privacyTitle","premium").forEach{k->
                    Surface(onClick={if(k in listOf("premium","voice","players","privacyTitle"))protect{go(k)} else go(k)},shape=round,color=scheme.surfaceVariant,modifier=Modifier.fillMaxWidth()){
                        Text(if(k=="premium")"Puzzlevado Premium" else t(k),Modifier.padding(20.dp),fontSize=19.sp)
                    }
                }
                Setting(t("child"),child){on->if(on)set("child",true) else protect{set("child",false)}}
            }
            "games"->Page{
                if(mine.isEmpty())Text(t("empty"))
                mine.forEach{s->
                    Row(verticalAlignment=Alignment.CenterVertically){
                        Picture(vm,s.image,Modifier.size(68.dp))
                        TextButton(onClick={resume(s)},modifier=Modifier.weight(1f)){Text(t(if(s.finished)"won" else "continue")+" · "+t(runCatching{Game.decode(s.state).mode.key}.getOrDefault("games")))}
                        IconButton(onClick={protect{confirm={vm.delete(s.id)}}}){Icon(Icons.Default.Delete,t("delete"))}
                    }
                }
            }
            "players"->Page{
                players.forEach{name->Action(name,name==player){vm.set("player",name);go("home")}}
                var name by remember{mutableStateOf("")}
                OutlinedTextField(name,{name=it.take(20)},singleLine=true,label={Text(t("name"))})
                Action(t("new"),true){
                    val value=name.trim()
                    if(value.isNotEmpty() && value !in players && !value.contains('\n')){
                        vm.set("players",(players+value).joinToString("\n"));vm.set("player",value);go("home")
                    }
                }
            }
            "voice"->Page{
                Text(t("mic"));Action(t("listen"),true){mic=true}
                Setting(t("speak"),flag("speak")){set("speak",it);if(it)voice.say(t("intro"),locale)}
                commands.keys.forEach{Text("“"+t(it)+"”")}
            }
            "settings"->Page{
                LanguagePicker(t,tag){vm.set("language",it)}
                listOf("large","guide","relax","dark","contrast","motion","sound","music").forEach{k->
                    Setting(t(k),flag(k)){set(k,it)}
                }
                Setting(t("remind"),flag("remind")){on->protect{
                    if(on && Build.VERSION.SDK_INT>=33)notice.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else{set("remind",on);schedule(ctx,on,t("today"))}
                }}
            }
            "privacyTitle"->Page{
                Text(t("privacy"));Text(t("mic"));Text(t("warning"))
                Action(t("backup")){export.launch("Puzzlevado.pvz")}
                Action(t("import")){confirm={restore.launch(arrayOf("*/*"))}}
                Action(t("remove")){confirm={schedule(ctx,false,"");vm.erase();go("welcome")}}
            }
            "premium"->Page{
                Picture(vm,"1",Modifier.fillMaxWidth().height(240.dp),false)
                Heading("Puzzlevado Premium");Text(t("premium"));Text(t("free"))
                if(store.owned)Text("✓ Premium")
                else if(store.price.isNotBlank())Action(t("buy")+" · "+store.price,true){store.buy()}
                else if(store.message.isBlank())Text(t("storeUnavailable"))
                Action(t("restore")){store.restore()}
                if(store.message.isNotBlank())Text(t(store.message))
            }
        }}
        }
        if(chrome && !wide)nav()
    }}
    if(busy)Box(Modifier.fillMaxSize().background(navy.copy(.65f)).clickable{},contentAlignment=Alignment.Center){CircularProgressIndicator(color=gold)}
    if(mic && !voice.canListen())AlertDialog(onDismissRequest={mic=false},title={Text(t("voice"))},
        text={Text(t("noVoice"))},confirmButton={TextButton(onClick={mic=false}){Text(t("cancel"))}})
    else if(mic)AlertDialog(onDismissRequest={mic=false},title={Text(t("voice"))},text={Text(t("mic")+"\n\n"+commands.keys.joinToString("  ·  "){t(it)})},
        confirmButton={TextButton(onClick={mic=false;record.launch(Manifest.permission.RECORD_AUDIO)}){Text(t("listen"))}},
        dismissButton={TextButton(onClick={mic=false}){Text(t("cancel"))}})
    confirm?.let{action->AlertDialog(onDismissRequest={confirm=null},text={Text(t("confirm"))},
        confirmButton={TextButton(onClick={confirm=null;action()}){Text(t("continue"))}},dismissButton={TextButton(onClick={confirm=null}){Text(t("cancel"))}})}
    gate?.let{action->
        val a=remember{(13..39).random()};val b=remember{(12..47).random()}
        var answer by remember{mutableStateOf("")}
        AlertDialog(onDismissRequest={gate=null},title={Text(t("adult"))},text={OutlinedTextField(answer,{answer=it},label={Text(t.num(a)+" + "+t.num(b))})},
            confirmButton={TextButton(onClick={gate=null;if(answer.toIntOrNull()==a+b)action() else toast("wrong")}){Text(t("continue"))}})
    }
 }
 }
 }}
}

@Composable fun LanguagePicker(t:Words,tag:String,onSelect:(String)->Unit){
 var open by remember{mutableStateOf(false)}
 Box{
    Action(t("language")+" · "+if(tag.isBlank())t("auto") else tag){open=true}
    DropdownMenu(open,{open=false}){
        (listOf("")+languages).forEach{code->
            val l=Locale.forLanguageTag(code)
            DropdownMenuItem({Text(if(code=="")t("auto") else l.getDisplayName(l))},{onSelect(code);open=false})
        }
    }
 }
}
fun clockText(seconds:Int,l:Locale)=String.format(l,"%02d:%02d",seconds/60,seconds%60)
