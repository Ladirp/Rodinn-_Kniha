package cz.pridal.kniha.data

import org.json.JSONArray
import org.json.JSONObject

data class Udalost(val rok: String?, val datum: String?, val misto: String?) {
    val text: String? get() = listOfNotNull(datum ?: rok, misto?.let { "($it)" }).joinToString(" ").ifBlank { null }
}

data class Odkaz(val text: String, val url: String)

data class Pribeh(val nadpis: String, val text: String, val zdroj: String?, val overeno: Boolean)

data class Osoba(
    val id: String,
    val jmeno: String,
    val prijmeni: String,
    val rodne: String?,
    val muz: Boolean,
    val zije: Boolean,
    val narozeni: Udalost?,
    val umrti: Udalost?,
    val pohrben: String?,
    val bydliste: String?,
    val povolani: String?,
    val otec: String?,
    val matka: String?,
    val poznamka: String?,
    val nejiste: String?,
    val otazka: String?,
    val pribehy: List<Pribeh>,
    val odkazy: List<Odkaz> = emptyList(),
) {
    val celeJmeno: String
        get() = listOf(jmeno, prijmeni).filter { it.isNotBlank() }.joinToString(" ")
    val jmenoNeznamo: Boolean get() = jmeno.isBlank()
    val roky: String?
        get() {
            val n = narozeni?.datum ?: narozeni?.rok
            val u = umrti?.datum ?: umrti?.rok
            return when {
                n != null && u != null -> "$n – $u"
                n != null -> "* $n"
                u != null -> "† $u"
                else -> null
            }
        }
}

data class Misto(val nazev: String, val fakta: List<String>)

data class Rodina(
    val verze: Int,
    val vydani: String,
    val kontakt: String,
    val knihy: List<String>,
    val osoby: Map<String, Osoba>,
    val mista: List<Misto>,
) {
    fun osoba(id: String?): Osoba? = id?.let { osoby[it] }

    fun deti(id: String): List<Osoba> = osoby.values.filter { it.otec == id || it.matka == id }

    fun sourozenci(o: Osoba): List<Osoba> = osoby.values.filter {
        it.id != o.id && ((o.otec != null && it.otec == o.otec) || (o.matka != null && it.matka == o.matka))
    }

    /** Generace předků: 0 = osoba sama, 1 = rodiče, 2 = prarodiče… Neznámí předci jsou null. */
    fun generace(id: String, max: Int = 6): List<List<Osoba?>> {
        val out = mutableListOf<List<Osoba?>>(listOf(osoba(id)))
        while (out.size < max) {
            val dalsi = out.last().flatMap { o -> listOf(osoba(o?.otec), osoba(o?.matka)) }
            if (dalsi.all { it == null }) break
            out += dalsi
        }
        return out
    }

    /** Kolik procent předků (rodiče až praprarodiče) už v knize známe. */
    fun procentaHotovo(id: String): Int {
        val gen = generace(id, 4).drop(1)
        var slotu = 0; var body = 0.0
        for (g in 1..3) {
            val radek = gen.getOrNull(g - 1)
            val pocet = 1 shl g
            slotu += pocet
            for (i in 0 until pocet) {
                val o = radek?.getOrNull(i) ?: continue
                body += if (o.jmenoNeznamo) 0.5 else 1.0
            }
        }
        return (body * 100 / slotu).toInt()
    }

    companion object {
        fun nadpisGenerace(g: Int): String = when (g) {
            0 -> "Ty"
            1 -> "Rodiče"
            2 -> "Prarodiče"
            else -> "Pra".repeat(g - 2) + "prarodiče"
        }

        /** Vztah předka k majiteli knihy: g = generace, i = pořadí v generaci (sudé = muž). */
        fun vztah(g: Int, i: Int): String {
            val zena = i % 2 == 1
            val strana = if (g >= 2) (if ((i shr (g - 1)) and 1 == 0) " z tátovy strany" else " z máminy strany") else ""
            val zaklad = when (g) {
                1 -> if (zena) "máma" else "táta"
                2 -> if (zena) "babička" else "děda"
                else -> "pra".repeat(g - 2) + if (zena) "babička" else "dědeček"
            }
            return zaklad + strana
        }

        fun parse(text: String): Rodina {
            val j = JSONObject(text)
            val osoby = j.getJSONArray("osoby").objects().map { parseOsoba(it) }.associateBy { it.id }
            return Rodina(
                verze = j.optInt("verze", 0),
                vydani = j.optString("vydani"),
                kontakt = j.optString("kontakt", "Aleš"),
                knihy = j.optJSONArray("knihy")?.strings() ?: emptyList(),
                osoby = osoby,
                mista = j.optJSONArray("mista")?.objects()?.map {
                    Misto(it.getString("nazev"), it.optJSONArray("fakta")?.strings() ?: emptyList())
                } ?: emptyList(),
            )
        }

        private fun parseOsoba(o: JSONObject) = Osoba(
            id = o.getString("id"),
            jmeno = o.optString("jmeno"),
            prijmeni = o.optString("prijmeni"),
            rodne = o.str("rodne"),
            muz = o.optString("pohlavi", "M") == "M",
            zije = o.optBoolean("zije", false),
            narozeni = o.optJSONObject("narozeni")?.let { udalost(it) },
            umrti = o.optJSONObject("umrti")?.let { udalost(it) },
            pohrben = o.str("pohrben"),
            bydliste = o.str("bydliste"),
            povolani = o.str("povolani"),
            otec = o.str("otec"),
            matka = o.str("matka"),
            poznamka = o.str("poznamka"),
            nejiste = o.str("nejiste"),
            otazka = o.str("otazka"),
            pribehy = o.optJSONArray("pribehy")?.objects()?.map {
                Pribeh(it.getString("nadpis"), it.getString("text"), it.str("zdroj"), it.optBoolean("overeno", false))
            } ?: emptyList(),
            odkazy = o.optJSONArray("odkazy")?.objects()?.mapNotNull {
                val url = it.optString("url")
                if (url.startsWith("https://")) Odkaz(it.optString("text").ifBlank { url }, url) else null
            } ?: emptyList(),
        )

        private fun udalost(o: JSONObject) = Udalost(o.str("rok"), o.str("datum"), o.str("misto"))
        private fun JSONObject.str(k: String): String? = if (has(k) && !isNull(k)) optString(k).ifBlank { null } else null
        private fun JSONArray.objects() = (0 until length()).map { getJSONObject(it) }
        private fun JSONArray.strings() = (0 until length()).map { getString(it) }
    }
}
