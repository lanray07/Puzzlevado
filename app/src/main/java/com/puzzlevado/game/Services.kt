package com.puzzlevado.game

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.media.*
import android.os.*
import android.speech.*
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.*
import androidx.work.*
import com.amazon.device.iap.*
import com.amazon.device.iap.model.*
import java.util.*
import java.util.concurrent.TimeUnit
import org.json.JSONObject

const val SKU="puzzlevado_premium_lifetime"
class Store(private val context:Context):PurchasingListener {
    private val cache=context.getSharedPreferences("store",Context.MODE_PRIVATE)
    private var user:String?=null
    var owned by mutableStateOf(cache.getBoolean("active",false))
        private set
    var price by mutableStateOf("")
    var message by mutableStateOf("")
    private var entitlement=false
    private var pending=false
    fun connect(){
        val supported=listOf("com.amazon.venezia","com.amazon.sdktestclient").any {
            runCatching{context.packageManager.getApplicationInfo(it,0)}.isSuccess
        }
        if(!supported)return
        runCatching{
            PurchasingService.registerListener(context.applicationContext,this)
            PurchasingService.getUserData()
            PurchasingService.getProductData(setOf(SKU))
        }.onFailure{message="error"}
    }
    fun buy(){
        if(price.isBlank() || user==null || pending){message="error";return}
        pending=true;message="loading"
        runCatching{PurchasingService.purchase(SKU)}.onFailure{pending=false;message="error"}
    }
    fun restore(){
        if(user==null){message="error";connect();return}
        entitlement=false;message="loading"
        runCatching{PurchasingService.getPurchaseUpdates(true)}.onFailure{message="error"}
    }
    private fun persist(active:Boolean){
        cache.edit().putString("account",user).putBoolean("active",active).apply()
        owned=active
    }
    override fun onUserDataResponse(r:UserDataResponse){
        if(r.requestStatus!=UserDataResponse.RequestStatus.SUCCESSFUL){message="error";return}
        user=r.userData.userId
        if(cache.getString("account",null)!=user)persist(false)
        restore()
    }
    override fun onProductDataResponse(r:ProductDataResponse){
        price=r.productData?.get(SKU)?.takeIf{it.productType==ProductType.ENTITLED}?.price.orEmpty()
    }
    private fun valid(receipt:Receipt)=receipt.sku==SKU && receipt.productType==ProductType.ENTITLED && !receipt.isCanceled
    override fun onPurchaseResponse(r:PurchaseResponse){
        pending=false
        when(r.requestStatus){
            PurchaseResponse.RequestStatus.SUCCESSFUL -> {
                if(user!=null && r.userData.userId==user && valid(r.receipt)){
                    persist(true);message="success"
                    PurchasingService.notifyFulfillment(r.receipt.receiptId,FulfillmentResult.FULFILLED)
                }else message="error"
            }
            PurchaseResponse.RequestStatus.ALREADY_PURCHASED -> restore()
            else -> message="error"
        }
    }
    override fun onPurchaseUpdatesResponse(r:PurchaseUpdatesResponse){
        if(r.requestStatus!=PurchaseUpdatesResponse.RequestStatus.SUCCESSFUL || user==null || r.userData.userId!=user){message="error";return}
        if(r.receipts.any(::valid))entitlement=true
        if(r.hasMore()){PurchasingService.getPurchaseUpdates(false);return}
        persist(entitlement);message=if(owned)"success" else ""
    }
}

class Audio(private val context:Context){
    private val pool=SoundPool.Builder().setMaxStreams(2).build()
    private val snap=pool.load(context,R.raw.snap,1)
    private val win=pool.load(context,R.raw.win,1)
    private var player:MediaPlayer?=null
    fun play(done:Boolean){pool.play(if(done)win else snap,.6f,.6f,1,0,1f)}
    fun music(on:Boolean){
        if(!on){player?.release();player=null}
        else if(player==null)player=MediaPlayer.create(context,R.raw.drift)?.apply{isLooping=true;setVolume(.34f,.34f);start()}
    }
    fun close(){music(false);pool.release()}
}
class Voice(private val context:Context):RecognitionListener {
    private var engine:TextToSpeech?=null
    private var ready=false
    private var recognizer:SpeechRecognizer?=null
    var onWords:(List<String>)->Unit={}
    fun say(text:String,locale:Locale){
        if(engine==null){
            engine=TextToSpeech(context){ready=it==TextToSpeech.SUCCESS;if(ready)say(text,locale)}
        }else if(ready && (engine?.setLanguage(locale)?:-1)>=0)
            engine?.speak(text,TextToSpeech.QUEUE_FLUSH,null,"game")
    }
    fun canListen()=runCatching{
        context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_MICROPHONE) &&
            SpeechRecognizer.isRecognitionAvailable(context)
    }.getOrDefault(false)
    fun listen(locale:Locale){
        runCatching{
            check(canListen())
            recognizer?.destroy()
            recognizer=SpeechRecognizer.createSpeechRecognizer(context).apply{
                setRecognitionListener(this@Voice)
                startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE,locale.toLanguageTag())
                    .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,true)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM))
            }
        }.onFailure{onWords(emptyList())}
    }
    fun close(){recognizer?.destroy();engine?.shutdown()}
    override fun onResults(results:Bundle){onWords(results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty())}
    override fun onError(error:Int){onWords(emptyList())}
    override fun onReadyForSpeech(params:Bundle?) {}
    override fun onBeginningOfSpeech(){}
    override fun onRmsChanged(rmsdB:Float){}
    override fun onBufferReceived(buffer:ByteArray?){}
    override fun onEndOfSpeech(){}
    override fun onPartialResults(partialResults:Bundle?){}
    override fun onEvent(eventType:Int,params:Bundle?){}
}

class Reminder(c:Context,p:WorkerParameters):Worker(c,p){
    override fun doWork():Result{
        val c=applicationContext
        if(Build.VERSION.SDK_INT>=33 && c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return Result.success()
        val nm=c.getSystemService(NotificationManager::class.java)
        val text=inputData.getString("label")?:return Result.failure()
        nm.createNotificationChannel(NotificationChannel("daily",text,NotificationManager.IMPORTANCE_LOW))
        nm.notify(1,Notification.Builder(c,"daily").setSmallIcon(R.drawable.emblem).setContentTitle("Puzzlevado")
            .setContentText(text).setAutoCancel(true).setContentIntent(PendingIntent.getActivity(c,1,
                Intent(c,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE)).build())
        return Result.success()
    }
}
fun schedule(context:Context,on:Boolean,label:String){
    val wm=WorkManager.getInstance(context)
    if(!on)wm.cancelUniqueWork("daily")
    else wm.enqueueUniquePeriodicWork("daily",ExistingPeriodicWorkPolicy.UPDATE,
        PeriodicWorkRequestBuilder<Reminder>(24,TimeUnit.HOURS).setInitialDelay(24,TimeUnit.HOURS)
            .setInputData(workDataOf("label" to label)).build())
}

val languages="en-GB en-US en-AU es-ES es-419 fr-FR fr-CA de-DE it-IT pt-BR pt-PT nl-NL pl-PL sv-SE ja-JP hi-IN ar tr-TR id-ID ko-KR zh-CN zh-TW".split(" ")
class Words(private val context:Context,val locale:Locale){
    private fun load(tag:String)=context.assets.open("$tag.json").bufferedReader().use{JSONObject(it.readText())}
    private val en=load("en")
    private val local=runCatching{load(locale.toLanguageTag())}.recoverCatching{load(when(locale.language){"in"->"id";"zh"->if(locale.country=="TW")"zh-TW" else "zh";else->locale.language})}.getOrDefault(en)
    operator fun invoke(key:String)=local.optString(key).ifBlank{en.optString(key,"Puzzlevado")}
    fun num(n:Int)=String.format(locale,"%d",n)
}
