package com.puzzlevado.game

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.datastore.preferences.core.*
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.util.Locale
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*

/** Run on a disposable test AVD. No device photos are required. */
class TabletTest {
 @get:Rule val rule=createAndroidComposeRule<MainActivity>()
 private val vm get()=rule.activity.vm
 private val app get()=vm.app
 private val instrumentation get()=InstrumentationRegistry.getInstrumentation()
 private fun tap(s:String){
    rule.waitUntil(30000){rule.onAllNodesWithText(s).fetchSemanticsNodes().isNotEmpty()}
    val node=rule.onAllNodesWithText(s).onFirst()
    runCatching{node.performScrollTo()}
    node.performClick()
    rule.waitForIdle()
 }
 private fun waitFor(label:String){
    rule.waitUntil(30000){rule.onAllNodesWithText(label).fetchSemanticsNodes().isNotEmpty()}
 }
 private fun nav(s:String){
    rule.onAllNodesWithContentDescription(s).fetchSemanticsNodes().let{
        if(it.isEmpty())tap(s) else rule.onAllNodesWithContentDescription(s).onFirst().performClick()
    }
 }
 @Test fun cropAndReload(){
    val model=vm
    runBlocking{
        val file=File(app.cacheDir,"source.jpg")
        val original=model.bitmap("0")
        file.outputStream().use{original.compress(Bitmap.CompressFormat.JPEG,95,it)}
        val before=file.readBytes()
        val bitmap=model.read(Uri.fromFile(file))
        val edited=crop(bitmap,90,true,1.4f,.1f,-.3f,20f)
        val id=model.store("QA","QA",edited)
        assertArrayEquals(before,file.readBytes())
        assertEquals(edited.width,model.bitmap(id).width)
        val g=Game(Mode.FIND,3,10)
        g.tap(g.hint())
        val s=Session("QA","QA",id,g.encode(),false,5)
        model.lib.put(s)
        val archive=File(app.cacheDir,"roundtrip.pvz")
        model.transfer(Uri.fromFile(archive),false)
        model.lib.removeGames(id)
        model.lib.removePhoto(id)
        assertNull(model.lib.photo(id))
        model.transfer(Uri.fromFile(archive),true)
        assertEquals(edited.width,model.bitmap(id).width)
        archive.delete()
        val invalid=File(app.cacheDir,"bad.pvz")
        invalid.writeBytes(byteArrayOf(1,2,3))
        assertTrue(runCatching{model.transfer(Uri.fromFile(invalid),true)}.isFailure)
        assertEquals(1,Game.decode(model.lib.games().first().first{it.id=="QA"}.state).found.size)
        model.delete(id)
        model.photos.first{pics->pics.none{it.id==id}}
        file.delete();invalid.delete()
    }
 }
 @Test fun captures(){
    val model=vm
    val args=InstrumentationRegistry.getArguments()
    val tags=args.getString("locales","en-GB").split(",")
    val initial=runBlocking{app.settings.data.first()}
    val en=Words(app,Locale.UK)
    if(initial[stringPreferencesKey("seen")]!="1")tap(en("start"))
    val player="Puzzlevado"
    runBlocking{
        app.settings.edit{it[stringPreferencesKey("player")]=player}
        if(model.lib.pictures().first().none{it.player==player})
            for(i in listOf(1,2,3))model.store(player,"",model.bitmap(i.toString()))
    }
    for(code in tags.take(1)){
        require(code in languages)
        val t=Words(app,Locale.forLanguageTag(code))
        runBlocking{app.settings.edit{it[stringPreferencesKey("language")]=code}}
        waitFor(t("photo"))
        fun shot(name:String){
            val ui=instrumentation.uiAutomation
            for(target in tags){
                require(target in languages)
                val dir=File(app.filesDir,"screens/$target").apply{mkdirs()}
                runBlocking{app.settings.edit{it[stringPreferencesKey("language")]=target}}
                rule.waitForIdle()
                Thread.sleep(if(target==code)850 else 300)
                rule.waitForIdle()
                val bitmap=ui.takeScreenshot()
                File(dir,"$name.jpg").outputStream().use{check(bitmap.compress(Bitmap.CompressFormat.JPEG,94,it))}
                bitmap.recycle()
            }
            runBlocking{app.settings.edit{it[stringPreferencesKey("language")]=code}}
            rule.waitForIdle()
        }
        shot("01-home")
        tap(t("photo"));waitFor(t("choose"));shot("02-photo")
        tap(t("album"));waitFor(t("memory"))
        shot("07-albums")
        val act=rule.activity
        instrumentation.runOnMainSync{act.onBackPressedDispatcher.onBackPressed()};rule.waitForIdle()
        for((idx,m) in listOf(Mode.CUT,Mode.PAIRS,Mode.SHIFT,Mode.FIND).withIndex()){
            tap(t(m.key));tap(t("play"));waitFor(t("pause"))
            if(m==Mode.PAIRS){
                val board=rule.onNode(hasContentDescription(t(m.key),substring=true))
                board.performTouchInput{click(center)}
            }
            tap(t("hint"))
            shot(if(idx==3)"09-reveal" else "0${idx+3}-${m.key}")
            tap(t("pause"));waitFor(t("continue"));tap(t("continue"))
            tap(t("home"))
        }
        nav(t("daily"));waitFor(t("results"));shot("06-daily")
        nav(t("more"));tap(t("voice"));waitFor(t("listen"));shot("08-voice")
        instrumentation.runOnMainSync{act.onBackPressedDispatcher.onBackPressed()}
        rule.waitForIdle();nav(t("home"))
    }
 }
}