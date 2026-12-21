package cz.pridal.kniha.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import cz.pridal.kniha.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** Aktualizace aplikace z vydání „Latest&Greatest“ na GitHubu. */
object Updater {
    const val TAG = "Latest&Greatest"
    val odkazKeStazeni get() = "https://github.com/${BuildConfig.REPO}/releases/latest"

    data class Info(val versionCode: Int, val nazev: String, val apkUrl: String)

    fun nainstalovano(ctx: Context): Long {
        val pi = ctx.packageManager.getPackageInfo(ctx.packageName, 0)
        return if (Build.VERSION.SDK_INT >= 28) pi.longVersionCode else @Suppress("DEPRECATION") pi.versionCode.toLong()
    }

    fun verze(ctx: Context): String = ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: "?"

    private fun spojeni(url: String): HttpURLConnection = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 6000; readTimeout = 30000; useCaches = false
        setRequestProperty("Accept", "application/vnd.github+json")
        setRequestProperty("User-Agent", "RodinnaKniha")
    }

    suspend fun zkontroluj(ctx: Context): Info? = withContext(Dispatchers.IO) {
        runCatching {
            val c = spojeni("https://api.github.com/repos/${BuildConfig.REPO}/releases/tags/" + Uri.encode(TAG))
            if (c.responseCode != 200) return@runCatching null
            val j = c.inputStream.bufferedReader().use { JSONObject(it.readText()) }
            val code = Regex("versionCode:\\s*(\\d+)").find(j.optString("body"))?.groupValues?.get(1)?.toInt()
                ?: return@runCatching null
            val assets = j.getJSONArray("assets")
            val apk = (0 until assets.length()).map { assets.getJSONObject(it) }
                .firstOrNull { it.getString("name").endsWith(".apk") } ?: return@runCatching null
            Info(code, j.optString("name"), apk.getString("browser_download_url"))
        }.getOrNull()?.takeIf { it.versionCode > nainstalovano(ctx) }
    }

    suspend fun stahni(ctx: Context, info: Info, prubeh: (Int) -> Unit): File = withContext(Dispatchers.IO) {
        val dir = File(ctx.cacheDir, "update").apply { mkdirs() }
        val f = File(dir, "RodinnaKniha-${info.versionCode}.apk")
        val c = (URL(info.apkUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 6000; readTimeout = 30000; instanceFollowRedirects = true
        }
        if (c.responseCode != 200) error("HTTP ${c.responseCode}")
        val celkem = c.contentLengthLong
        c.inputStream.use { inp ->
            f.outputStream().use { out ->
                val buf = ByteArray(64 * 1024)
                var hotovo = 0L
                while (true) {
                    val n = inp.read(buf); if (n < 0) break
                    out.write(buf, 0, n); hotovo += n
                    if (celkem > 0) prubeh((hotovo * 100 / celkem).toInt())
                }
            }
        }
        f
    }

    /** True = otevřena instalace; false = nejdřív je potřeba povolit instalaci z této aplikace. */
    fun instaluj(ctx: Context, apk: File): Boolean {
        if (!ctx.packageManager.canRequestPackageInstalls()) {
            ctx.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + ctx.packageName))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            return false
        }
        val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".files", apk)
        ctx.startActivity(
            Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        return true
    }
}
