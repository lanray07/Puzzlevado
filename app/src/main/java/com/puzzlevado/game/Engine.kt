package com.puzzlevado.game

import kotlin.math.*
import kotlin.random.Random

enum class Mode(val key:String,val help:String) {
    CUT("jigsaw","jhelp"), PAIRS("memory","mhelp"), SHIFT("slide","shelp"), FIND("reveal","rhelp")
}

data class Piece(var x:Float,var y:Float,var group:Int,var turns:Int)
// Cell coordinates include room for tabs and the active outline on every edge.
internal class DragBounds(group:List<Int>, n:Int){
    val left=group.minOf{it%n}-.26f
    val top=group.minOf{it/n}-.26f
    // Derive the size from integer spans. Subtracting the padded origin
    // introduced subpixel differences between equally sized groups.
    val width=(group.maxOf{it%n}-group.minOf{it%n})+1.52f
    val height=(group.maxOf{it/n}-group.minOf{it/n})+1.52f
    // Share one measured layer across singles, pairs and compact groups.
    // Extra room extends right/down only, leaving the origin unchanged.
    val layerWidth=maxOf(width,2.52f)
    val layerHeight=maxOf(height,2.52f)
}
class Game(val mode:Mode, val n:Int, val seed:Int, val rotation:Boolean=false) {
    init { require(n in 2..20 && (mode!=Mode.PAIRS || n%2==0)) }
    val count=n*n
    val ids=(0 until count).toList()
    private val rng=Random(seed)
    val tiles=when(mode){
        Mode.PAIRS -> ids.map{it/2}.shuffled(rng)
        Mode.FIND -> ids.shuffled(rng)
        else -> ids
    }.toMutableList()
    val pieces=ids.shuffled(rng).mapIndexed { i,p ->
        Piece((p%n-i%n).toFloat(),(p/n-i/n).toFloat(),i,if(rotation) rng.nextInt(4) else 0)
    }
    val order=ids.toMutableList()
    val route=mutableListOf<Int>()
    var moves=0
    var seconds=0
    var hints=0
    var first=-1
    var second=-1
    val found=mutableSetOf<Int>()
    var wrong=-1
    val solved get()=when(mode){
        Mode.CUT -> pieces.all{it.group==-1}
        Mode.SHIFT -> tiles==ids
        else -> found.size==count
    }
    fun neighbours(i:Int)=listOf(i-1,i+1,i-n,i+n).filter{it in ids && abs(it%n-i%n)+abs(it/n-i/n)==1}.distinct()
    init {
        if(mode==Mode.SHIFT){
            repeat(10*count){
                val empty=tiles.indexOf(count-1)
                shift((neighbours(empty)-route.takeLast(1).toSet()).random(rng))
            }
            if(solved) shift(count-2)
            moves=0
        }
    }
    private fun shift(i:Int):Boolean {
        val empty=tiles.indexOf(count-1)
        if(i !in neighbours(empty)) return false
        if(route.lastOrNull()==i) route.removeAt(route.lastIndex) else route.add(empty)
        tiles[empty]=tiles[i]; tiles[i]=count-1
        moves++
        if(tiles==ids) route.clear()
        return true
    }
    fun tap(i:Int):Boolean {
        if(solved || i !in ids) return false
        when(mode){
            Mode.SHIFT -> return shift(i)
            Mode.PAIRS -> {
                if(i in found || first==i || second>=0) return false
                if(first<0) first=i else {
                    moves++
                    if(tiles[first]==tiles[i]) { found.add(first);found.add(i);first=-1 }
                    else second=i
                }
            }
            Mode.FIND -> {
                if(i in found) return false
                moves++;wrong=if(tiles[i]==found.size){found.add(i);-1}else i
            }
            Mode.CUT -> {
                val p=pieces[i]
                if(!rotation || p.group<0 || members(i).size>1) return false
                p.turns=(p.turns+1)%4
                moves++
            }
        }
        return true
    }
    fun conceal(){first=-1;second=-1}
    fun hint():Int = when(mode){
        Mode.SHIFT -> route.lastOrNull()?:-1
        Mode.PAIRS -> ids.firstOrNull{it !in found && (first<0 || (it!=first && tiles[it]==tiles[first]))}?:-1
        Mode.FIND -> tiles.indexOf(found.size)
        Mode.CUT -> ids.firstOrNull{pieces[it].group>=0}?:-1
    }
    // Sign is the outward normal relative to the clockwise boundary traversal.
    fun edges(i:Int):List<Int>{
        fun sign(k:Int)=if(Random(seed xor (k*7919)).nextBoolean()) 1 else -1
        return listOf(if(i<n) 0 else -sign(2*(i-n)),if(i%n==n-1) 0 else sign(2*i+1),
            if(i>=count-n) 0 else sign(2*i),if(i%n==0) 0 else -sign(2*i-1))
    }
    fun members(i:Int)=ids.filter{pieces[it].group==pieces[i].group}
    // Only peel off a complete, contiguous top group. A just-merged group
    // can straddle another piece in the saved stacking order.
    internal fun topSprite():List<Int>{
        if(mode!=Mode.CUT)return emptyList()
        val top=order.lastOrNull{pieces[it].group>=0}?:return emptyList()
        val anchor=pieces[top]
        val group=members(top)
        if(group.any{pieces[it].x!=anchor.x || pieces[it].y!=anchor.y})return emptyList()
        return if(order.filter{pieces[it].group>=0}.takeLast(group.size)==group)group else emptyList()
    }
    internal fun trayIds(edgesOnly:Boolean)=ids.filter{
        pieces[it].group>=0 && (!edgesOnly || edges(it).contains(0))
    }
    // A group's membership and travel limits stay fixed until drop.
    inner class Drag internal constructor(internal val group:List<Int>){
        internal val bounds=DragBounds(group,n)
        // Prepare on down, but leave the saved stacking order untouched
        // until movement crosses touch slop. A tap or pinch may follow.
        internal fun raise(){
            val start=order.size-group.size
            if(group.indices.any{order[start+it]!=group[it]}){
                order.removeAll(group.toSet())
                order.addAll(group)
            }
        }
        private val left=-group.minOf{it%n}.toFloat()
        private val right=(n-1-group.maxOf{it%n}).toFloat()
        private val top=-group.minOf{it/n}.toFloat()
        private val bottom=(n-1-group.maxOf{it/n}).toFloat()
        fun shift(dx:Float,dy:Float){
            val p=pieces[group.first()]
            val x=(p.x+dx).coerceIn(left,right)
            val y=(p.y+dy).coerceIn(top,bottom)
            for(k in group.indices){
                val piece=pieces[group[k]]
                piece.x=x
                piece.y=y
            }
        }
    }
    internal fun prepareDrag(i:Int):Drag?{
        if(mode!=Mode.CUT || i !in pieces.indices || pieces[i].group<0)return null
        return Drag(members(i))
    }
    internal fun beginDrag(i:Int)=prepareDrag(i)?.also{it.raise()}
    fun move(i:Int,dx:Float,dy:Float){
        beginDrag(i)?.shift(dx,dy)
    }
    fun drop(i:Int,tolerance:Float=.22f){
        if(mode!=Mode.CUT || i !in ids || pieces[i].group<0)return
        moves++
        val p=pieces[i]
        if(p.turns!=0)return
        val set=members(i)
        fun close(x:Float,y:Float)=hypot(p.x-x,p.y-y)<=tolerance
        if(close(0f,0f)){
            set.forEach{pieces[it].apply{x=0f;y=0f;group=-1}}
            return
        }
        // Preserve the original left/right/up/down snap priority without
        // building a list of every neighbour for the whole group.
        fun match(index:Int):Piece?{
            val candidate=pieces[index]
            return candidate.takeIf{it.group>=0 && it.group!=p.group && it.turns==0 && close(it.x,it.y)}
        }
        for(id in set){
            val target=(if(id%n>0)match(id-1) else null)
                ?: (if(id%n<n-1)match(id+1) else null)
                ?: (if(id>=n)match(id-n) else null)
                ?: (if(id<count-n)match(id+n) else null)
                ?: continue
            set.forEach{pieces[it].apply{x=target.x;y=target.y;group=target.group}}
            return
        }
    }
    fun restore(previous:String){
        val before=decode(previous)
        require(before.mode==mode && before.seed==seed && before.n==n)
        tiles.clear();tiles.addAll(before.tiles)
        order.clear();order.addAll(before.order)
        route.clear();route.addAll(before.route)
        found.clear();found.addAll(before.found)
        first=before.first;second=before.second;wrong=before.wrong
        pieces.forEachIndexed{i,p->
            val old=before.pieces[i]
            p.x=old.x;p.y=old.y;p.group=old.group;p.turns=old.turns
        }
        moves++
    }
    // Keep the v1 wire format. Build a single immutable snapshot for both
    // Undo and Room without allocating per-piece strings on the UI thread.
    fun encode()=buildString(64+count*24){
        append("1|").append(mode.name).append('|').append(n).append('|').append(seed)
        append('|').append(rotation).append('|').append(moves).append('|').append(seconds)
        append('|').append(hints).append('|').append(first).append('|').append(second)
        fun numbers(values:Collection<Int>){
            append('|')
            var separator=false
            for(value in values){
                if(separator)append(',')
                append(value)
                separator=true
            }
        }
        numbers(tiles);numbers(found);numbers(route);numbers(order)
        append('|')
        pieces.forEachIndexed{i,p->
            if(i>0)append(';')
            append(p.x).append(',').append(p.y).append(',').append(p.group).append(',').append(p.turns)
        }
    }
    companion object {
        fun decode(s:String):Game {
            val a=s.split("|")
            require(a.size==15 && a[0]=="1")
            fun list(k:Int)=if(a[k].isEmpty())emptyList() else a[k].split(",").map{it.toInt()}
            return Game(Mode.valueOf(a[1]),a[2].toInt(),a[3].toInt(),a[4].toBooleanStrict()).apply {
                moves=a[5].toInt();seconds=a[6].toInt();hints=a[7].toInt();first=a[8].toInt();second=a[9].toInt()
                require(first in -1 until count && second in -1 until count)
                require(list(10).sorted()==tiles.sorted() && list(13).sorted()==ids)
                tiles.clear();tiles.addAll(list(10));found.addAll(list(11))
                route.clear();route.addAll(list(12));order.clear();order.addAll(list(13))
                require((route+found).all{it in ids})
                val rows=a[14].split(";")
                require(rows.size==count)
                rows.forEachIndexed{i,row->
                    val v=row.split(",")
                    pieces[i].apply{
                        x=v[0].toFloat();y=v[1].toFloat();group=v[2].toInt();turns=v[3].toInt()
                        require(abs(x)<=n && abs(y)<=n && group in -1 until count && turns in 0..3)
                    }
                }
            }
        }
    }
}
