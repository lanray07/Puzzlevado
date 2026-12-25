package com.puzzlevado.game
import org.junit.Test
import org.junit.Assert.*

class EngineTest {
 @Test fun preparingPickupLeavesGameUntouchedUntilDrag(){
    val g=Game(Mode.CUT,8,13)
    val saved=g.encode()
    val pending=requireNotNull(g.prepareDrag(7))
    assertEquals(saved,g.encode())
    pending.raise()
    assertEquals(7,g.order.last())
    assertEquals(0,g.moves)
    assertNull(g.prepareDrag(-1))
 }
 @Test fun switchingBetweenSinglesAndPairsReusesMeasuredLayer(){
    val single=DragBounds(listOf(63),8)
    for(ids in listOf(listOf(0,1),listOf(0,8),listOf(9,10,17,18))){
        val bounds=DragBounds(ids,8)
        assertEquals(single.layerWidth,bounds.layerWidth,0f)
        assertEquals(single.layerHeight,bounds.layerHeight,0f)
        assertTrue(bounds.width<=bounds.layerWidth && bounds.height<=bounds.layerHeight)
    }
    val row=DragBounds((0..7).toList(),8)
    assertEquals(row.width,row.layerWidth,0f)
 }
 @Test fun snapChecksGridNeighboursInOrderWithoutWrapping(){
    val g=Game(Mode.CUT,4,19)
    g.pieces.forEach{it.x=-1f;it.y=-1f}
    // Index 3 is adjacent in storage but lies on the opposite board edge.
    for(id in listOf(3,4,5,8))g.pieces[id].apply{x=1f;y=1f}
    g.drop(4)
    assertEquals(5,g.pieces[4].group)
    val first=g.beginDrag(4)!!
    val before=g.order.toList()
    assertEquals(first.group,g.beginDrag(5)!!.group)
    assertEquals(before,g.order)
    g.drop(5)
    assertEquals(8,g.pieces[4].group)
    assertEquals(8,g.pieces[5].group)
 }
 @Test fun restoredSpritePreservesStackingAndPosition(){
    val g=Game(Mode.CUT,8,17)
    assertEquals(listOf(63),g.topSprite())
    g.pieces[63].group=-1
    assertEquals(listOf(62),g.topSprite())
    g.pieces[62].group=60
    g.pieces[62].x=g.pieces[60].x
    g.pieces[62].y=g.pieces[60].y
    assertTrue(g.topSprite().isEmpty())
    g.beginDrag(60)
    val saved=g.encode()
    val restored=Game.decode(saved)
    assertEquals(listOf(60,62),restored.topSprite())
    assertEquals(saved,restored.encode())
    restored.pieces[62].x+=.5f
    assertTrue(restored.topSprite().isEmpty())
    restored.pieces.forEach{it.group=-1}
    assertTrue(restored.topSprite().isEmpty())
    assertTrue(Game(Mode.SHIFT,3,17).topSprite().isEmpty())
 }
 @Test fun freeDropPreservesSpriteUntilJoinOrLock(){
    val game=Game(Mode.CUT,8,17)
    val first=game.pieces[0]
    val neighbour=game.pieces[1]
    first.x=2f;first.y=2f
    neighbour.x=3f;neighbour.y=3f
    game.pieces[8].apply{x=0f;y=0f}
    val before=first.group
    requireNotNull(game.beginDrag(0)).shift(.5f,.5f)
    game.drop(0)
    assertEquals(before,first.group)
    assertEquals(2.5f,first.x,0f)
    assertEquals(2.5f,first.y,0f)
    assertEquals(0,game.order.last())
    game.move(0,.5f,.5f)
    game.drop(0)
    assertNotEquals(before,first.group)
    assertEquals(neighbour.group,first.group)
    game.move(1,-3f,-3f)
    game.drop(1)
    assertEquals(-1,first.group)
 }
 @Test fun trayTracksGroupLockAndUndo(){
    val game=Game(Mode.CUT,8,17)
    game.pieces[1].group=0
    val before=game.encode()
    assertEquals(28,game.trayIds(true).size)
    game.move(0,-20f,-20f)
    game.drop(0)
    assertEquals((2..63).toList(),game.trayIds(false))
    assertEquals(26,game.trayIds(true).size)
    game.restore(before)
    assertEquals(game.ids,game.trayIds(false))
    assertEquals(28,game.trayIds(true).size)
 }
 @Test fun snapshotsStayCompatibleWithExistingSaves(){
    for(mode in Mode.entries){
        val g=Game(mode,8,-1742)
        if(mode==Mode.CUT)g.move(3,.34f,-.65f) else g.tap(0)
        val legacy=listOf("1",g.mode.name,g.n,g.seed,g.rotation,g.moves,g.seconds,g.hints,g.first,g.second,
            g.tiles.joinToString(","),g.found.joinToString(","),g.route.joinToString(","),g.order.joinToString(","),
            g.pieces.joinToString(";"){"${it.x},${it.y},${it.group},${it.turns}"}).joinToString("|")
        assertEquals(legacy,g.encode())
        assertEquals(legacy,Game.decode(legacy).encode())
    }
 }
 @Test fun spriteSizeIsIndependentOfOrigin(){
    for(n in 2..20){
        for(i in 0 until n*n){
            val bounds=DragBounds(listOf(i),n)
            assertEquals(1.52f,bounds.width,0f)
            assertEquals(1.52f,bounds.height,0f)
            if(i%n<n-1 && i/n<n-1){
                val corner=DragBounds(listOf(i,i+1,i+n),n)
                assertEquals(2.52f,corner.width,0f)
                assertEquals(2.52f,corner.height,0f)
            }
        }
    }
 }
 @Test fun dragLayerCoversOnlyTheGroupAndItsTabs(){
    val single=DragBounds(listOf(63),8)
    assertEquals(1.52f,single.width,.001f)
    assertEquals(1.52f,single.height,.001f)
    val group=DragBounds(listOf(10,11,18,26),8)
    assertEquals(1.74f,group.left,.001f)
    assertEquals(.74f,group.top,.001f)
    assertEquals(2.52f,group.width,.001f)
    assertEquals(3.52f,group.height,.001f)
 }
 @Test fun continuousGroupDrag(){
    val g=Game(Mode.CUT,8,42)
    g.pieces[1].group=0
    val gesture=requireNotNull(g.beginDrag(1))
    repeat(300){gesture.shift(.1f,.1f)}
    assertEquals(6f,g.pieces[1].x,0f)
    assertEquals(7f,g.pieces[0].y,0f)
    assertEquals(g.pieces[0],g.pieces[1])
    assertEquals(listOf(0,1),g.order.takeLast(2))
    assertEquals(64,g.order.distinct().size)
    gesture.shift(-20f,-20f)
    g.drop(1)
    assertNull(g.beginDrag(0))
    assertEquals(1,g.moves)
 }
 @Test fun geometry(){
    for(n in 2..20) for(seed in 1..12){
        val g=Game(Mode.CUT,n,seed)
        assertEquals(n*n,g.pieces.size)
        for(i in g.ids){
            val e=g.edges(i)
            assertEquals(if(i%n==0)0 else -g.edges(i-1)[1],e[3])
            assertEquals(if(i<n)0 else -g.edges(i-n)[2],e[0])
            if(i%n==n-1)assertEquals(0,e[1])
            if(i/n==n-1)assertEquals(0,e[2])
        }
    }
 }
 @Test fun joinAndSnap(){
    val g=Game(Mode.CUT,3,42,true)
    g.pieces.forEach{it.turns=0}
    g.pieces[0].apply{x=.9f;y=0f}
    g.pieces[1].apply{x=1f;y=0f}
    g.drop(0)
    assertEquals(1,g.pieces[0].group)
    g.move(0,-.84f,0f);g.drop(1)
    assertEquals(-1,g.pieces[0].group)
    g.pieces[2].apply{x=0f;y=0f;turns=1}
    g.drop(2);assertNotEquals(-1,g.pieces[2].group)
    repeat(3){g.tap(2)}
    for(i in g.ids){g.move(i,-g.pieces[i].x,-g.pieces[i].y);g.drop(i)}
    assertTrue(g.solved)
 }
 @Test fun legalSlideReversal(){
    for(n in 2..6) for(seed in 1..100){
        val g=Game(Mode.SHIFT,n,seed)
        assertFalse(g.solved)
        assertFalse(g.tap(g.tiles.indexOf(g.count-1)))
        var budget=n*n*10
        while(!g.solved){assertTrue(budget-->0); assertTrue(g.tap(g.hint()))}
        assertFalse(g.tap(0))
    }
 }
 @Test fun pairs(){
    val g=Game(Mode.PAIRS,6,6)
    assertTrue(g.tiles.groupingBy{it}.eachCount().values.all{it==2})
    g.tap(0);assertFalse(g.tap(0))
    g.tap(g.tiles.indexOfFirst{it!=g.tiles[0]});assertFalse(g.tap(3))
    g.conceal()
    repeat(36){assertTrue(g.tap(g.hint()))}
    assertTrue(g.solved);assertFalse(g.tap(0))
 }
 @Test fun reveal(){
    val g=Game(Mode.FIND,5,2)
    g.tap(g.tiles.indexOf(1));assertTrue(g.found.isEmpty())
    repeat(12){g.tap(g.hint())}
    val h=Game.decode(g.encode())
    repeat(13){h.tap(h.hint())}
    assertTrue(h.solved)
 }
 @Test fun duplicateRewardGuard(){
    for(mode in Mode.entries){
        val g=Game(mode,2,42)
        when(mode){
            Mode.CUT->for(i in g.ids){g.move(i,-g.pieces[i].x,-g.pieces[i].y);g.drop(i)}
            else -> repeat(100){if(!g.solved)g.tap(g.hint())}
        }
        assertTrue(g.solved)
        val saved=g.encode()
        val resumed=Game.decode(saved)
        assertTrue(resumed.solved)
        for(i in resumed.ids){assertFalse(resumed.tap(i));resumed.drop(i)}
        assertEquals(saved,resumed.encode())
    }
 }
 @Test fun undoPreservesTime(){
    val g=Game(Mode.SHIFT,4,456)
    val start=g.encode();val before=g.tiles.toList()
    g.tap(g.hint());g.seconds=5;g.restore(start)
    assertEquals(before,g.tiles);assertEquals(5,g.seconds);assertEquals(2,g.moves)
 }
 @Test fun wrongPlacement(){
    val g=Game(Mode.CUT,6,16)
    assertEquals(36,g.pieces.size)
    g.pieces[0].apply{x=2.4f;y=3.4f}
    g.drop(0)
    assertEquals(0,g.pieces[0].group)
    val restored=Game.decode(g.encode())
    assertEquals(g.pieces,restored.pieces)
 }
 @Test fun pairs16(){
    val g=Game(Mode.PAIRS,4,10)
    assertEquals(8,g.tiles.toSet().size)
    repeat(8){i->assertEquals(2,g.tiles.count{it==i})}
 }
 @Test fun deterministic(){
    for(m in Mode.entries){
        val g=Game(m,4,10)
        assertEquals(g.encode(),Game(m,4,10).encode())
        g.tap(0);assertEquals(g.encode(),Game.decode(g.encode()).encode())
        assertTrue(runCatching{Game.decode(g.encode().dropLast(4))}.isFailure)
    }
 }
}
