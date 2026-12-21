package com.puzzlevado.game

import android.app.Application
import android.content.Context
import android.graphics.*
import android.net.Uri
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.*
import java.io.*
import java.security.MessageDigest
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlin.math.*

@Entity data class Session(@PrimaryKey val id:String,val player:String,val image:String,val state:String,val finished:Boolean,val updated:Long)
@Entity data class Photo(@PrimaryKey val id:String,val player:String,val album:String,val bytes:ByteArray)
data class Item(val id:String,val player:String,val album:String)
@Dao interface Library {
 @Query("SELECT * FROM Session ORDER BY updated DESC") fun games():Flow<List<Session>>
 @Query("SELECT id,player,album FROM Photo ORDER BY rowid DESC") fun pictures():Flow<List<Item>>
 @Query("SELECT * FROM Photo WHERE id=:id") suspend fun photo(id:String):Photo?
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun put(s:Session)
 @Insert suspend fun add(p:Photo)
 @Query("DELETE FROM Session WHERE image=:id OR id=:id OR instr(image,:id)>0") suspend fun removeGames(id:String)
 @Query("DELETE FROM Photo WHERE id=:id") suspend fun removePhoto(id:String)
 @Query("DELETE FROM Photo") suspend fun clearPhotos()
 @Query("DELETE FROM Session") suspend fun clearGames()
}
@Database(entities=[Session::class,Photo::class],version=1)
abstract class PuzzleDB:RoomDatabase(){abstract fun library():Library}
val Context.settings by preferencesDataStore("settings")
class Model(val app:Application):AndroidViewModel(app){
 private val db=Room.databaseBuilder(app,PuzzleDB::class.java,"puzzles").build()
 val lib=db.library()
 val prefs=app.settings.data.stateIn(viewModelScope,SharingStarted.Eagerly,null)
 val games=lib.games().stateIn(viewModelScope,SharingStarted.Eagerly,emptyList())
 val photos=lib.pictures().stateIn(viewModelScope,SharingStarted.Eagerly,emptyList())
 fun set(k:String,v:String){viewModelScope.launch{app.settings.edit{it[stringPreferencesKey(k)]=v}}}
 fun save(s:Session){viewModelScope.launch{lib.put(s)}}
 fun delete(id:String){viewModelScope.launch{db.withTransaction{lib.removeGames(id);lib.removePhoto(id)}}}
 fun erase(){viewModelScope.launch{db.withTransaction{lib.clearGames();lib.clearPhotos()};app.settings.edit{it.clear()}}}
 suspend fun bitmap(id:String,small:Boolean=false):Bitmap=withContext(Dispatchers.IO){
    if('+' in id){
        val sources=id.split('+')
        require(sources.size in listOf(2,8))
        val n=if(sources.size==2)2 else 4
        val w=if(small)64 else 256
        val combined=Bitmap.createBitmap(n*w,n*w,Bitmap.Config.ARGB_8888)
        val canvas=Canvas(combined)
        sources.forEachIndexed{i,source->
            val tile=bitmap(source,true)
            val x=i%n*w;val y=i/n*2*w
            repeat(2){row->canvas.drawBitmap(tile,null,Rect(x,y+row*w,x+w,y+(row+1)*w),null)}
        }
        return@withContext combined
    }
    val opts=BitmapFactory.Options().apply{inSampleSize=if(small)4 else 1}
    requireNotNull(if(id.toIntOrNull() in 0..219) app.assets.open("$id.webp").use{BitmapFactory.decodeStream(it,null,opts)}
       else lib.photo(id)?.bytes?.let{BitmapFactory.decodeByteArray(it,0,it.size,opts)})
 }
 suspend fun read(uri:Uri):Bitmap=withContext(Dispatchers.IO){
    fun input()=requireNotNull(app.contentResolver.openInputStream(uri))
    val opts=BitmapFactory.Options().apply{inJustDecodeBounds=true;inSampleSize=1}
    input().use{BitmapFactory.decodeStream(it,null,opts)}
    require(opts.outWidth>0 && opts.outHeight>0)
    while(max(opts.outWidth,opts.outHeight)/opts.inSampleSize>2304)opts.inSampleSize*=2
    opts.inJustDecodeBounds=false
    val orientation=runCatching{input().use{android.media.ExifInterface(it).getAttributeInt("Orientation",1)}}.getOrDefault(1)
    val raw=requireNotNull(input().use{BitmapFactory.decodeStream(it,null,opts)})
    val m=Matrix().apply{
        postRotate(when(orientation){3,4->180f;5,6->90f;7,8->270f;else->0f})
        if(orientation in listOf(2,4,5,7))postScale(-1f,1f)
    }
    Bitmap.createBitmap(raw,0,0,raw.width,raw.height,m,true)
 }
 suspend fun store(player:String,album:String,bmp:Bitmap):String=withContext(Dispatchers.IO){
    val id=UUID.randomUUID().toString()
    val bytes=ByteArrayOutputStream().also{check(bmp.compress(Bitmap.CompressFormat.JPEG,89,it))}.toByteArray()
    require(bytes.size<=1800000)
    lib.add(Photo(id,player,album.trim().take(48),bytes))
    id
 }
 suspend fun transfer(uri:Uri,restore:Boolean)=withContext(Dispatchers.IO){
    val resolver=app.contentResolver
    if(!restore){
        DataOutputStream(BufferedOutputStream(requireNotNull(resolver.openOutputStream(uri,"wt")))).use{out->
            db.withTransaction{
                out.writeUTF("PUZZLEVADO1")
                val pics=lib.pictures().first()
                out.writeInt(pics.size)
                for(item in pics){
                    val p=checkNotNull(lib.photo(item.id))
                    out.writeUTF(p.id);out.writeUTF(p.player);out.writeUTF(p.album)
                    out.writeInt(p.bytes.size);out.write(p.bytes)
                    out.write(MessageDigest.getInstance("SHA-256").digest(p.bytes))
                }
                val sessions=lib.games().first()
                out.writeInt(sessions.size)
                for(s in sessions){
                    out.writeUTF(s.id);out.writeUTF(s.player);out.writeUTF(s.image);out.writeUTF(s.state);out.writeLong(s.updated)
                }
                out.writeUTF("END")
            }
        }
    } else DataInputStream(BufferedInputStream(requireNotNull(resolver.openInputStream(uri)))).use{input->
        require(input.readUTF()=="PUZZLEVADO1")
        db.withTransaction {
            lib.clearGames();lib.clearPhotos()
            val ids=mutableSetOf<String>()
            fun label()=input.readUTF().also{require(it.length<=64)}
            repeat(input.readInt().also{require(it in 0..5000)}){
                val id=UUID.fromString(label()).toString();val player=label();val album=label()
                val data=ByteArray(input.readInt().also{require(it in 1..1800000)})
                input.readFully(data)
                require(MessageDigest.getInstance("SHA-256").digest(data).contentEquals(ByteArray(32).also{input.readFully(it)}))
                val opts=BitmapFactory.Options().apply{inJustDecodeBounds=true;inSampleSize=1}
                BitmapFactory.decodeByteArray(data,0,data.size,opts)
                require(opts.outWidth in 1..1280 && opts.outWidth==opts.outHeight && opts.outMimeType=="image/jpeg")
                lib.add(Photo(id,player,album,data));ids.add(id)
            }
            repeat(input.readInt().also{require(it in 0..50000)}){
                val id=input.readUTF();val player=label();val image=input.readUTF()
                require(id.length<=128 && (image in ids || image.toIntOrNull() in 0..219 || (image.split('+').size in listOf(2,8) && image.split('+').all{it in ids})))
                val game=Game.decode(input.readUTF())
                lib.put(Session(id,player,image,game.encode(),game.solved,input.readLong()))
            }
            require(input.readUTF()=="END")
        }
    }
 }
}

fun crop(src:Bitmap,angle:Int,mirror:Boolean,zoom:Float,x:Float,y:Float,light:Float):Bitmap {
 val side=min(1280,min(src.width,src.height))
 val result=Bitmap.createBitmap(side,side,Bitmap.Config.ARGB_8888)
 val scale=side.toFloat()/min(src.width,src.height)*zoom
 val m=Matrix().apply{
    postTranslate(-src.width/2f,-src.height/2f)
    postScale(if(mirror)-scale else scale,scale)
    postRotate(angle.toFloat())
    val w=if(angle%180==0)src.width else src.height
    val h=if(angle%180==0)src.height else src.width
    postTranslate(side/2f+x*(w*scale-side)/2,side/2f+y*(h*scale-side)/2)
 }
 val p=Paint(Paint.FILTER_BITMAP_FLAG).apply{
    colorFilter=ColorMatrixColorFilter(floatArrayOf(1f,0f,0f,0f,light,0f,1f,0f,0f,light,0f,0f,1f,0f,light,0f,0f,0f,1f,0f))
 }
 Canvas(result).drawBitmap(src,m,p)
 return result
}