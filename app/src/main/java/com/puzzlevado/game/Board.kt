package com.puzzlevado.game

import android.graphics.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.gestures.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.semantics.*
import kotlin.math.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.ensureActive

private class Shape(g:Game,i:Int){
 val path=Path()
 val region=Region()
 init {
    val q=1000f
    val start=arrayOf(0f to 0f,q to 0f,q to q,0f to q)
    path.moveTo(0f,0f)
    g.edges(i).forEachIndexed{k,sign->
        val (x,y)=start[k];val (a,b)=start[(k+1)%4]
        val dx=a-x;val dy=b-y
        fun px(u:Float,v:Float)=x+dx*u+dy*v*sign
        fun py(u:Float,v:Float)=y+dy*u-dx*v*sign
        fun curve(u:Float,v:Float,s:Float,t:Float,m:Float,n:Float)=
            path.cubicTo(px(u,v),py(u,v),px(s,t),py(s,t),px(m,n),py(m,n))
        if(sign!=0){
            path.lineTo(px(.38f,0f),py(.38f,0f))
            curve(.49f,0f,.31f,.21f,.5f,.21f)
            curve(.69f,.21f,.51f,0f,.62f,0f)
        }
        path.lineTo(a,b)
    }
    path.close();region.setPath(path,Region(-250,-250,1250,1250))
 }
}
// One bounded texture for the board, including tabs and antialiased outlines.
// The live vector path remains available during preparation and when zoomed.
private class CutAtlas(val image:Bitmap,val sources:List<Rect>,val dest:RectF)

private suspend fun bakeCuts(g:Game,source:Bitmap,shapes:List<Shape>,locked:Boolean)=withContext(Dispatchers.Default){
    // Keep both seam styles under 15 MiB combined at 5–8 pieces per row.
    val tile=896/g.n
    val pad=ceil(tile*.26f).toInt()
    val stride=tile+2*pad
    val image=Bitmap.createBitmap(stride*g.n,stride*g.n,Bitmap.Config.ARGB_8888)
    val canvas=android.graphics.Canvas(image)
    val fill=Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    val shader=BitmapShader(source,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP)
    fill.shader=shader
    val border=Paint(Paint.ANTI_ALIAS_FLAG).apply{
        color=if(locked)0x559ac9c5 else Color.WHITE
        style=Paint.Style.STROKE;strokeWidth=13f
    }
    val src=g.ids.map{i->
        ensureActive()
        val x=i%g.n
        val y=i/g.n
        val l=x*stride
        val t=y*stride
        shader.setLocalMatrix(Matrix().apply{
            setScale(1000f*g.n/source.width,1000f*g.n/source.height)
            postTranslate(-1000f*x,-1000f*y)
        })
        canvas.save()
        canvas.translate((l+pad).toFloat(),(t+pad).toFloat())
        canvas.scale(tile/1000f,tile/1000f)
        canvas.drawPath(shapes[i].path,fill)
        canvas.drawPath(shapes[i].path,border)
        canvas.restore()
        Rect(l,t,l+stride,t+stride)
    }
    val margin=1000f*pad/tile
    image.prepareToDraw()
    CutAtlas(image,src,RectF(-margin,-margin,1000+margin,1000+margin))
}
private class BoardSprite(game:Game,top:List<Int>){
    private val anchor=top.firstOrNull()?.let{game.pieces[it]}
    val offset=mutableStateOf(if(anchor==null)Offset.Zero else Offset(anchor.x,anchor.y))
    val drag=mutableIntStateOf(-1)
    val visible=mutableStateOf(top.isNotEmpty())
    val members=mutableStateOf(top.ifEmpty{listOf(0)})
    val bounds=mutableStateOf(DragBounds(members.value,game.n))
    // Only dimensions invalidate measurement. Origins change at every pickup.
    val size=mutableStateOf(bounds.value.surfaceSize())
    fun lift(gesture:Game.Drag){
        gesture.raise()
        if(members.value!=gesture.group){
            members.value=gesture.group
            bounds.value=gesture.bounds
            size.value=gesture.bounds.surfaceSize()
        }
    }
    private fun DragBounds.surfaceSize()=androidx.compose.ui.geometry.Size(layerWidth,layerHeight)
}

@Composable fun Board(game:Game, bitmap:Bitmap,revision:Int,boardRevision:IntState,preview:Boolean,guide:Boolean,edges:Boolean,
    selection:Int,onSelect:(Int)->Unit,hint:Int,accessible:String,locale:java.util.Locale,modifier:Modifier,changed:(Boolean)->Unit){
 val g=game
 val shapes=remember(g){g.ids.map{Shape(g,it)}}
 var atlas by remember(g,bitmap){mutableStateOf<CutAtlas?>(null)}
 var fixedAtlas by remember(g,bitmap){mutableStateOf<CutAtlas?>(null)}
 LaunchedEffect(g,bitmap){
    if(g.mode==Mode.CUT && g.n in 5..8 && !g.solved){
        atlas=bakeCuts(g,bitmap,shapes,false)
        fixedAtlas=bakeCuts(g,bitmap,shapes,true)
    }
 }
 val paint=remember{Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)}
 val tileRect=remember{RectF()}
 var selected by remember(g,selection){mutableIntStateOf(selection)}
 val choose by rememberUpdatedState(onSelect)
 var zoom by remember(g){mutableFloatStateOf(1f)}
 var pan by remember(g){mutableStateOf(Offset.Zero)}
 // Prepare the saved top group with the board. The first touch can
 // reuse its measured layer and the stationary pieces' display list.
 val sprite=remember(g,revision,edges,preview){
    BoardSprite(g,if(edges || preview)emptyList() else g.topSprite())
 }
 var displacement by sprite.offset
 var drag by sprite.drag
 val isolated=sprite.visible
 val group by sprite.members
 val layerBounds by sprite.bounds
 val spriteSize by sprite.size
 val update by rememberUpdatedState(changed)
 val show:(Int)->Boolean={i-> !edges || i%g.n==0 || i%g.n==g.n-1 || i/g.n==0 || i/g.n==g.n-1 || g.pieces[i].group<0}
 // An ordinary drag changes neither the set of actions nor their labels.
 val positions=remember(g,locale){g.ids.map{i->
    String.format(locale,"%d × %d",i/g.n+1,i%g.n+1)
 }}
 val cutTitles=remember(g,locale){if(g.mode==Mode.CUT)g.ids.map{i->
    String.format(locale,"%d · %s",i+1,positions[i])
 } else emptyList()}
 val control=Modifier.pointerInput(sprite,selection){
    if(preview)return@pointerInput
    awaitEachGesture {
        val down=awaitFirstDown();down.consume()
        val cell=zoom*min(size.width,size.height).toFloat()/(g.n+.52f)
        fun at(p:Offset)=Offset((p.x-pan.x-size.width/2)/cell+g.n/2f,(p.y-pan.y-size.height/2)/cell+g.n/2f)
        val start=at(down.position)
        val jigsaw=g.mode==Mode.CUT
        val hit=if(jigsaw) g.order.asReversed().firstOrNull{i->
            val p=g.pieces[i]
            var x=start.x-i%g.n-p.x-.5f;var y=start.y-i/g.n-p.y-.5f
            repeat(p.turns){val t=x;x=y;y=-t}
            p.group>=0 && show(i) && shapes[i].region.contains(((x+.5f)*1000).toInt(),((y+.5f)*1000).toInt())
        }?:-1 else -1
        var moved=false
        val gesture=g.prepareDrag(hit)
        var lifted=false
        var last=down.position
        while(true){
            val event=awaitPointerEvent()
            if(event.changes.size>1){
                zoom=(zoom*event.calculateZoom()).coerceIn(1f,3f)
                val maxPan=min(size.width,size.height)*(zoom-1)/2f
                val shift=pan+event.calculatePan()
                pan=Offset(shift.x.coerceIn(-maxPan,maxPan),shift.y.coerceIn(-maxPan,maxPan))
                event.changes.forEach{it.consume()};drag=-1;isolated.value=false
                if(event.changes.none{it.pressed})return@awaitEachGesture
                moved=true
                continue
            }
            if(zoom*min(size.width,size.height)/(g.n+.52f)!=cell)return@awaitEachGesture
            val e=event.changes.firstOrNull{it.id==down.id}?:break
            if(!e.pressed)break
            if((e.position-down.position).getDistance()>viewConfiguration.touchSlop) moved=true
            if(moved && gesture!=null){
                val d=(e.position-last)/cell
                if(!lifted){
                    sprite.lift(gesture)
                    lifted=true
                }
                gesture.shift(d.x,d.y)
                displacement=Offset(g.pieces[hit].x,g.pieces[hit].y)
                isolated.value=true
                drag=hit;last=e.position
            }
            e.consume()
        }
        if(jigsaw){
            if(hit>=0 && moved){
                val before=g.pieces[hit].group
                g.drop(hit)
                if(g.pieces[hit].group!=before)isolated.value=false
                selected=-1;update(true)
            }
            else if(!moved && hit>=0 && (selected<0 || selected==hit)){
                isolated.value=false
                if(selected==hit && g.rotation){g.tap(hit);update(true)}
                selected=hit;g.move(hit,0f,0f);update(false)
            }else if(!moved && selected>=0){
                isolated.value=false
                val i=selected;val p=g.pieces[i]
                g.move(i,floor(start.x)-i%g.n-p.x,floor(start.y)-i/g.n-p.y)
                g.drop(i);selected=-1;update(true)
            }
            drag=-1;choose(selected)
        }else if(!moved && start.x>=0 && start.y>=0 && start.x<g.n && start.y<g.n){
            if(g.tap(start.y.toInt()*g.n+start.x.toInt()))update(true)
        }
    }
 }
 Box(modifier.clipToBounds().then(control).semantics{
    contentDescription=accessible
    if(!preview && !g.solved){
        customActions=g.ids.filter{i->
            when(g.mode){
                Mode.CUT -> selected>=0 || (g.pieces[i].group>=0 && show(i))
                Mode.SHIFT -> i in g.neighbours(g.tiles.indexOf(g.count-1))
                else -> i !in g.found
            }
        }.map{i->
            val pos=positions[i]
            val number=when(g.mode){
                Mode.CUT -> if(selected<0)i+1 else null
                Mode.PAIRS -> if(i==g.first || i==g.second)g.tiles[i]+1 else null
                else -> g.tiles[i]+1
            }
            val title=when{
                number==null -> pos
                g.mode==Mode.CUT -> cutTitles[i]
                else -> String.format(locale,"%d · %s",number,pos)
            }
            CustomAccessibilityAction(title){
                isolated.value=false
                if(g.mode!=Mode.CUT){
                    val legal=g.tap(i);if(legal)update(true);legal
                }else if(selected<0){
                    choose(i);g.move(i,0f,0f);update(false);true
                }else{
                    val pick=selected;val p=g.pieces[pick]
                    if(g.rotation && i==pick && p.turns!=0)g.tap(pick)
                    else {g.move(pick,(i%g.n-pick%g.n)-p.x,(i/g.n-pick/g.n)-p.y);g.drop(pick);choose(-1)}
                    update(true);true
                }
            }
        }
    }
 }){
   // Keep a measured sprite between drags. Pickup and release invalidate
   // drawing and layer properties without changing the composition tree.
   repeat(if(g.mode==Mode.CUT && !preview && !g.solved)2 else 1){layer->
    val overlay=layer==1
    val base=Modifier.matchParentSize()
    val surface=when {
        !overlay -> base.graphicsLayer()
        else -> base.layout { child, constraints ->
            val w=constraints.maxWidth
            val h=constraints.maxHeight
            val cell=zoom*min(w,h)/(g.n+.52f)
            val width=ceil(cell*spriteSize.width).toInt()
            val height=ceil(cell*spriteSize.height).toInt()
            val sprite=child.measure(Constraints.fixed(width,height))
            layout(w,h){
                sprite.placeWithLayer(0,0){
                    val bounds=layerBounds
                    alpha=if(isolated.value)1f else 0f
                    val delta=displacement
                    translationX=w/2f+pan.x+(bounds.left+delta.x-g.n/2f)*cell
                    translationY=h/2f+pan.y+(bounds.top+delta.y-g.n/2f)*cell
                    // Small groups can use their atlas tiles directly. Only
                    // composite a group when the intermediate fits the board.
                    if(group.size>4 && width.toLong()*height <= w.toLong()*h && max(width,height)<=2048)
                        compositingStrategy=CompositingStrategy.Offscreen
                }
            }
        }
    }
    Canvas(surface){
    val moving=if(!isolated.value || preview || g.solved)emptyList() else group
    // The stationary layer needs a new display list only when membership
    // or board state changes. Only the sprite observes the drag highlight.
    if(moving.isEmpty()){
        @Suppress("UNUSED_VARIABLE") val version=revision+boardRevision.intValue
    }
    if(overlay && moving.isEmpty())return@Canvas
    val c=drawContext.canvas.nativeCanvas
    c.save()
    c.clipRect(0f,0f,size.width,size.height)
    val step=if(overlay){
        val bounds=layerBounds
        val unit=min(size.width/bounds.layerWidth,size.height/bounds.layerHeight)
        c.translate(-bounds.left*unit,-bounds.top*unit)
        unit
    }else{
        val unit=(if(preview || g.solved)1f else zoom)*size.minDimension/(g.n+.52f)
        if(!preview && !g.solved)c.translate(pan.x,pan.y)
        c.translate((size.width-unit*g.n)/2,(size.height-unit*g.n)/2)
        unit
    }
    c.scale(step/1000f,step/1000f)
    val side=g.n*1000f
    val board=RectF(0f,0f,side,side)
    val p=paint
    p.style=Paint.Style.FILL;p.color=0xff112939.toInt()
    if(!overlay)c.drawRoundRect(board,36f,36f,p)
    if(preview || g.solved)c.drawBitmap(bitmap,null,board,p)
    else {
        if(!overlay && guide && g.mode==Mode.CUT){p.alpha=80;c.drawBitmap(bitmap,null,board,p);p.alpha=255}
        val order=when{
            overlay -> moving
            g.mode==Mode.CUT -> g.order
            else -> g.ids
        }
        val liftedGroup=if(moving.isEmpty())null else g.pieces[moving.first()].group
        val useAtlas=zoom==1f && g.mode==Mode.CUT
        // Read Compose state once per display list, not for each tile.
        val loose=if(useAtlas)atlas else null
        val fixed=if(useAtlas && !overlay)fixedAtlas else null
        val selectionId=selected
        val dragId=if(overlay)drag else -1
        // Stable two-pass traversal: locked pieces below loose pieces. Avoid
        // allocating a filtered list and sorting it on every pickup and drop.
        val layered=g.mode==Mode.CUT && !overlay
        for(pass in 0..(if(layered)1 else 0)) for(i in order){
            val x=i%g.n;val y=i/g.n
            val piece=g.pieces[i]
            if(layered && ((piece.group<0)!=(pass==0) || piece.group==liftedGroup))continue
            val cut=g.mode==Mode.CUT
            if(cut && !show(i))continue
            val texture=if(piece.group<0)fixed else loose
            val active=i==selectionId || i==dragId || i==hint
            // Stationary atlas tiles already contain the seam. Position them
            // directly, without a save, transform and restore for each tile.
            if(texture!=null && !active && !overlay && piece.turns==0){
                tileRect.set(texture.dest)
                tileRect.offset((x+piece.x)*1000f,(y+piece.y)*1000f)
                p.alpha=255
                c.drawBitmap(texture.image,texture.sources[i],tileRect,p)
                continue
            }
            c.save()
            c.translate(x*1000f,y*1000f)
            if(cut){
                if(!overlay)c.translate(piece.x*1000,piece.y*1000)
                c.rotate(90f*piece.turns,500f,500f)
            }
            val tile=g.tiles[i]
            val face=when(g.mode){
                Mode.CUT -> i
                Mode.SHIFT -> if(tile==g.count-1)-2 else tile
                Mode.PAIRS -> if(i in g.found || i==g.first || i==g.second)tile else -1
                Mode.FIND -> if(i in g.found)i else -1
            }
            p.style=Paint.Style.FILL
            val box=RectF(20f,20f,980f,980f)
            fun number(value:Int){
                p.textSize=390f;p.typeface=Typeface.DEFAULT_BOLD;p.textAlign=Paint.Align.CENTER
                p.color=Color.WHITE
                c.drawText(String.format(locale,"%d",value),500f,500f-(p.ascent()+p.descent())/2,p)
            }
            if(texture!=null){
                p.alpha=255
                c.drawBitmap(texture.image,texture.sources[i],texture.dest,p)
            }else if(face>=0){
                p.alpha=255
                c.save()
                if(cut)c.clipPath(shapes[i].path) else c.clipRect(box)
                val fy=if(g.mode==Mode.PAIRS)face/g.n*2 else face/g.n
                val l=-(face%g.n)*1000f;val t=-fy*1000f
                c.drawBitmap(bitmap,null,RectF(l,t,l+side,t+side),p);c.restore()
                if(g.mode==Mode.PAIRS){
                    p.color=0x88132d44.toInt();c.drawCircle(500f,500f,310f,p);number(tile+1)
                }
            }else if(face==-1){
                p.color=if(g.wrong==i)0xffaf4231.toInt() else 0xff246274.toInt()
                c.drawRoundRect(box,76f,76f,p)
                if(g.mode==Mode.FIND) number(tile+1)
                else {
                    p.color=0xffedc98d.toInt()
                    c.save();c.rotate(45f,500f,500f);c.drawRoundRect(300f,300f,700f,700f,55f,55f,p)
                    p.color=0xff246274.toInt();c.drawCircle(500f,500f,105f,p);c.restore()
                }
            }
            p.style=Paint.Style.STROKE
            p.color=if(active)0xffffcd54.toInt() else if(cut && piece.group>=0)Color.WHITE else 0x559ac9c5
            p.strokeWidth=if(active)48f else 13f
            if(cut){
                if(active || texture==null)c.drawPath(shapes[i].path,p)
            } else if(active)c.drawRoundRect(box,65f,65f,p)
            c.restore()
        }
        if(!overlay && g.mode==Mode.CUT && hint>=0){
            val l=hint%g.n*1000f;val t=hint/g.n*1000f
            p.color=Color.YELLOW;p.style=Paint.Style.STROKE;p.strokeWidth=30f
            c.drawRect(l,t,l+1000,t+1000,p)
        }
    }
    c.restore()
    }
   }
 }
}
