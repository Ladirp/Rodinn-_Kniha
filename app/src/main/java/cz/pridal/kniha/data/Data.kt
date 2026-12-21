package cz.pridal.kniha.data

import android.content.Context
import cz.pridal.kniha.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Data rodokmenu: vestavěná v aplikaci, a navíc se při spuštění stáhne novější verze
 * z GitHubu. Kniha se tak může „dopisovat“ i bez instalace nové aplikace.
 */
object Data {
    private const val SOUBOR = "rodina.json"
    private fun cache(ctx: Context) = File(ctx.filesDir, SOUBOR)

    suspend fun nacti(ctx: Context): Rodina = withContext(Dispatchers.IO) {
        val vestavena = Rodina.parse(ctx.assets.open(SOUBOR).bufferedReader().use { it.readText() })
        val ulozena = runCatching { Rodina.parse(cache(ctx).readText()) }.getOrNull()
        if (ulozena != null && ulozena.verze >= vestavena.verze) ulozena else vestavena
    }

    /** Vrátí novější data z internetu, nebo null. */
    suspend fun stahni(ctx: Context, aktualni: Int): Rodina? = withContext(Dispatchers.IO) {
        runCatching {
            val url = "https://raw.githubusercontent.com/${BuildConfig.REPO}/main/app/src/main/assets/$SOUBOR"
            val c = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 6000; readTimeout = 15000; useCaches = false
                setRequestProperty("Cache-Control", "no-cache")
            }
            if (c.responseCode != 200) return@runCatching null
            val text = c.inputStream.bufferedReader().use { it.readText() }
            val r = Rodina.parse(text)
            if (r.verze > aktualni) { cache(ctx).writeText(text); r } else null
        }.getOrNull()
    }
}
