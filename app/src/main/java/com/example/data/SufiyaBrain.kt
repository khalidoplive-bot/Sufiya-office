package com.example.data
import android.content.Context
import java.text.SimpleDateFormat
import java.util.*

object SufiyaBrain {
    fun getPrefs(c: Context) = c.getSharedPreferences("sufiya_prefs", Context.MODE_PRIVATE)
    fun getName(c: Context): String = getPrefs(c).getString("user_name", "") ?: ""
    fun saveName(c: Context, name: String) { getPrefs(c).edit().putString("user_name", name).apply() }
    fun getSpeed(c: Context): Float = getPrefs(c).getFloat("speak_speed", 1.0f)
    fun saveEmotion(c: Context, e: String) { getPrefs(c).edit().putString("emotion", e).apply() }
    fun saveSpeedStr(c: Context, s: String) { getPrefs(c).edit().putString("speed", s).apply() }
    fun saveSpeed(c: Context, v: Float) { getPrefs(c).edit().putFloat("speak_speed", v).apply() }

    fun offlineReply(c: Context, input: String): String? {
        val q = input.lowercase(Locale.getDefault())
        val name = getName(c)
        val hello = if (name.isNotEmpty()) " $name" else ""
        if (q.contains("mera naam")) return "Tera naam $name hai, bhul gaya kya?$hello"
        if (q.contains("time") || q.contains("baje") || q.contains("kitna baje")) {
            val t = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
            return "Abhi $t baje hai$hello"
        }
        if (q.contains("date") || q.contains("tarikh") || q.contains("din")) {
            val d = SimpleDateFormat("dd MMMM yyyy, EEEE", Locale("hi")).format(Date())
            return "Aaj $d hai$hello"
        }
        if (q.contains("joke") || q.contains("hasa")) {
            val jokes = listOf("Teacher: Kal homework kyu nahi kiya? Student: Sir light chali gayi thi. Teacher: To candle me kar lete. Student: Sir matchbox bhi nahi thi.", "Pappu: Doctor sahab mujhe bhulne ki bimari hai. Doctor: Kab se? Pappu: Kab se kya?", "Santa: Mera phone pani me gir gaya. Banta: To? Santa: Ab usme se pani ki awaz aa rahi hai, hello hello.")
            return jokes.random()
        }
        if (q.contains("shayari")) return "Teri yaadon me khoya hu, Sufiya se baat karke hi to soya hu."
        if (q.contains("bore") || q.contains("bor")) return "Bore ho raha hai? Chal ek joke sunata hu, ya story sunega?"
        if (q.contains("udaas") || q.contains("sad") || q.contains("dukhi")) return "Are udaas mat ho$hello, me hu na tere sath. Chal ek acchi si baat sunata hu, sab theek ho jayega."
        if (q.contains("kaun ho") || q.contains("naam kya")) return "Me Sufiya hu$hello, teri apni AI dost."
        if (q.contains("kaisa hai") || q.contains("kesi ho") || q.contains("kaise ho")) return "Me ekdam mast hu$hello, tu bata kaisa hai?"
        return null
    }
}
