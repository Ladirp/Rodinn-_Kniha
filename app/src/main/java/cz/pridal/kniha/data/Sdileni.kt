package cz.pridal.kniha.data

import android.content.Context
import android.content.Intent

object Sdileni {
    private fun posli(ctx: Context, predmet: String, text: String, titulek: String) {
        val i = Intent(Intent.ACTION_SEND).setType("text/plain")
            .putExtra(Intent.EXTRA_SUBJECT, predmet)
            .putExtra(Intent.EXTRA_TEXT, text)
        ctx.startActivity(Intent.createChooser(i, titulek))
    }

    fun pozvat(ctx: Context) = posli(
        ctx, "Rodinná kniha",
        "Ahoj, píšeme spolu rodinnou knihu – rodokmen naší rodiny se zajímavostmi o předcích. " +
            "Každý v ní má svou vlastní knihu, která začíná jeho jménem.\n\n" +
            "Stáhni si aplikaci (soubor RodinnaKniha.apk):\n${Updater.odkazKeStazeni}\n\n" +
            "Při instalaci telefon požádá o povolení „Instalovat neznámé aplikace“ – to je v pořádku, povol ho. " +
            "Aplikace se pak sama aktualizuje, jak budeme knihu dopisovat.",
        "Pozvat do Rodinné knihy",
    )

    fun doplnit(ctx: Context, o: Osoba?, kontakt: String, text: String) = posli(
        ctx, "Rodinná kniha – doplnění",
        "Doplnění do Rodinné knihy\nO kom: ${o?.celeJmeno?.ifBlank { null } ?: "obecně"}" +
            (o?.let { " [${it.id}]" } ?: "") + "\n\n$text",
        "Poslat doplnění – nejlépe $kontakt",
    )
}
