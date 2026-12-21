package cz.pridal.kniha.data

import android.content.Context
import cz.pridal.kniha.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Doplnění od rodiny. Uloží se v telefonu a odešle jako „issue“ do repozitáře na GitHubu,
 * kde ho Claude s Alešem ověří a zapíše do knihy. Bez internetu čeká a odešle se později.
 */
object Doplneni {
    data class Zaznam(val cas: String, val oKom: String, val text: String, val odeslano: Boolean)

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("doplneni", 0)
    val zapnuto: Boolean get() = BuildConfig.DOPLNENI_TOKEN.isNotBlank()

    fun autor(ctx: Context): String = prefs(ctx).getString("autor", "") ?: ""

    fun seznam(ctx: Context): List<Zaznam> {
        val a = JSONArray(prefs(ctx).getString("seznam", "[]"))
        return (0 until a.length()).map { a.getJSONObject(it) }.map {
            Zaznam(it.optString("cas"), it.optString("oKom"), it.optString("text"), it.optBoolean("odeslano"))
        }.reversed()
    }

    private fun uloz(ctx: Context, a: JSONArray) = prefs(ctx).edit().putString("seznam", a.toString()).apply()

    /** Uloží doplnění a zkusí ho hned odeslat. Vrátí true, když se odeslalo. */
    suspend fun pridej(ctx: Context, o: Osoba?, nadpis: String?, autor: String, text: String): Boolean {
        prefs(ctx).edit().putString("autor", autor).apply()
        val oKom = o?.let { "${it.celeJmeno.ifBlank { it.prijmeni }} [${it.id}]" } ?: nadpis ?: "obecně"
        val a = JSONArray(prefs(ctx).getString("seznam", "[]"))
        a.put(JSONObject().put("cas", SimpleDateFormat("d. M. yyyy H:mm", Locale("cs")).format(Date()))
            .put("oKom", oKom).put("autor", autor).put("text", text).put("odeslano", false))
        uloz(ctx, a)
        odesliCekajici(ctx)
        return seznam(ctx).firstOrNull()?.odeslano == true
    }

    suspend fun odesliCekajici(ctx: Context) = withContext(Dispatchers.IO) {
        if (!zapnuto) return@withContext
        val a = JSONArray(prefs(ctx).getString("seznam", "[]"))
        var zmena = false
        for (i in 0 until a.length()) {
            val z = a.getJSONObject(i)
            if (z.optBoolean("odeslano")) continue
            if (runCatching { posli(z) }.getOrDefault(false)) { z.put("odeslano", true); zmena = true }
        }
        if (zmena) uloz(ctx, a)
    }

    private fun posli(z: JSONObject): Boolean {
        val telo = JSONObject()
            .put("title", "Doplnění: ${z.optString("oKom")}")
            .put("body", "**O kom:** ${z.optString("oKom")}\n**Od:** ${z.optString("autor").ifBlank { "neuvedeno" }}\n**Kdy:** ${z.optString("cas")}\n\n${z.optString("text")}\n\n_Odesláno z aplikace Rodinná kniha, čeká na ověření._")
        val c = (URL("https://api.github.com/repos/${BuildConfig.REPO}/issues").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"; doOutput = true
            connectTimeout = 8000; readTimeout = 15000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("Authorization", "Bearer " + BuildConfig.DOPLNENI_TOKEN.trim())
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("User-Agent", "RodinnaKniha")
        }
        c.outputStream.use { it.write(telo.toString().toByteArray(Charsets.UTF_8)) }
        return c.responseCode == 201
    }
}
