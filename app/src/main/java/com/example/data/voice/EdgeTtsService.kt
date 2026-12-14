package com.example.data.voice
import android.media.MediaPlayer
import okhttp3.*
import okio.ByteString
import java.util.*
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
object EdgeTtsService {
 var speed = "1.0"
    var emotion: String = "soft"
 fun voiceId(name:String): String {
  val n=name.lowercase()
  return when {
    n.contains("ananya") -> "hi-IN-AnanyaNeural"
    n.contains("aarti") -> "hi-IN-AartiNeural"
    n.contains("kavya") -> "hi-IN-KavyaNeural"
    n.contains("diya") -> "hi-IN-DiyaNeural"
    n.contains("aashi") -> "hi-IN-AashiNeural"
    n.contains("neerja") -> "hi-IN-NeerjaNeural"
    else -> "hi-IN-AnanyaNeural"
  }
}
fun speak(text:String, voiceName:String="Ananya - Friendly", onDone:()->Unit){
  Thread{
   try{
    val clean=text.take(600).replace("&","aur").replace("<","").replace(">","")
    val voice=voiceId(voiceName)
    val speedRate=when(speed){"0.7"-> -30;"1.3"->30;"1.6"->60;else->0}
    val emoRate=when(emotion.lowercase()){"happy"->15;"excited"->20;"sad"-> -15;"angry"->10;"cute"->10;else->0}
    val totalRate=speedRate+emoRate
    val rate=if(totalRate>=0) "+"+totalRate.toString()+"%" else totalRate.toString()+"%"
    val pitch=when(emotion.lowercase()){"happy"->"+12Hz";"excited"->"+15Hz";"sad"->"-8Hz";"angry"->"+5Hz";"cute"->"+18Hz";else->"+5Hz"}
    val reqId=java.util.UUID.randomUUID().toString().replace("-","")
    val url="wss://speech.platform.bing.com/consumer/speech/synthesize/readaloud/edge/v1?TrustedClientToken=6A5AA1D4EAFF4E9FB9B37F5996D6E54"
    val client=OkHttpClient.Builder().readTimeout(30,TimeUnit.SECONDS).build()
    val req=Request.Builder().url(url).addHeader("User-Agent","Mozilla/5.0").build()
    val latch=CountDownLatch(1)
    val audio=mutableListOf<Byte>()
    val ws=client.newWebSocket(req, object:WebSocketListener(){
     override fun onOpen(ws:WebSocket,res:Response){
      val ts=java.text.SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss 'GMT'", java.util.Locale.US).apply{ timeZone=java.util.TimeZone.getTimeZone("GMT") }.format(java.util.Date())
      ws.send("X-Timestamp:"+ts+"\r\nContent-Type:application/json; charset=utf-8\r\nPath:speech.config\r\n\r\n{\"context\":{\"synthesis\":{\"audio\":{\"metadataEnabled\":false,\"outputFormat\":\"audio-24khz-48kbitrate-mono-mp3\"}}}}")
      ws.send("X-RequestId:"+reqId+"\r\nContent-Type:application/ssml+xml\r\nX-Timestamp:"+ts+"\r\nPath:ssml\r\n\r\n<speak version='1.0' xmlns='http://www.w3.org/2001/10/synthesis' xml:lang='hi-IN'><voice name='"+voice+"'><prosody rate='$rate' pitch='+12Hz'>"+clean+"</prosody></voice></speak>")
     }
     override fun onMessage(ws:WebSocket,bytes:ByteString){
      val b=bytes.toByteArray()
      if(b.size<2) return
      val hLen=((b[0].toInt() and 0xFF) shl 8) or (b[1].toInt() and 0xFF)
      if(b.size<2+hLen) return
      val h=String(b.copyOfRange(2,2+hLen))
      val body=b.copyOfRange(2+hLen,b.size)
      if(h.contains("Path:audio")) audio.addAll(body.toList())
      if(h.contains("Path:turn.end")){ ws.close(1000,null); latch.countDown() }
     }
     override fun onFailure(ws:WebSocket,t:Throwable,r:Response?){ latch.countDown() }
    })
    latch.await(20,TimeUnit.SECONDS)
    try{ ws.close(1000,null) }catch(e:Exception){}
    try{ java.io.File("/sdcard/Download/sufiya_log.txt").appendText("VOICE="+voiceName+" AUDIO="+audio.size.toString()+"\n") }catch(_:Exception){}
    if(audio.isNotEmpty()){
     val f=java.io.File.createTempFile("sufiya_edge", ".mp3"); f.writeBytes(audio.toByteArray())
     val mp=MediaPlayer(); mp.setDataSource(f.absolutePath); mp.setOnCompletionListener{ onDone(); mp.release() }; mp.prepare(); mp.start()
    } else {
     try{
      val q=java.net.URLEncoder.encode(clean.take(200),"UTF-8")
      val u2="https://translate.google.com/translate_tts?ie=UTF-8&client=tw-ob&q="+q+"&tl=hi&total=1&idx=0"
      val con=java.net.URL(u2).openConnection() as java.net.HttpURLConnection
      con.setRequestProperty("User-Agent","Mozilla/5.0")
      val bb=con.inputStream.readBytes()
      val f2=java.io.File.createTempFile("sufiya_goog", ".mp3"); f2.writeBytes(bb)
      val mp2=MediaPlayer(); mp2.setDataSource(f2.absolutePath); mp2.setOnCompletionListener{ onDone(); mp2.release() }; mp2.prepare(); mp2.start()
     }catch(e:Exception){ try{ java.io.File("/sdcard/Download/sufiya_log.txt").appendText("ERR: "+e.toString()+" voice="+voiceName+"\n") }catch(_:Exception){}; onDone() }
    }
   }catch(e:Exception){ try{ java.io.File("/sdcard/Download/sufiya_log.txt").appendText("ERR: "+e.toString()+" voice="+voiceName+"\n") }catch(_:Exception){}; onDone() }
  }.start()
 }
}
