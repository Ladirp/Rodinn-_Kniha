package cz.pridal.kniha.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cz.pridal.kniha.data.Osoba
import cz.pridal.kniha.data.Rodina
import kotlinx.coroutines.launch

private sealed class Strana(val nazev: String) {
    object Titul : Strana("Titulní strana")
    object Ty : Strana("Ty")
    class Generace(val g: Int) : Strana(Rodina.nadpisGenerace(g))
    object Strom : Strana("Strom")
    object Mista : Strana("Místa předků")
    object Hadanky : Strana("Co ještě nevíme")
}

@Composable
fun KnihaScreen(r: Rodina, id: String, onZpet: () -> Unit) {
    val gen = remember(r, id) { r.generace(id) }
    // Kniha ukazuje vždy i jednu generaci za posledním známým předkem, ať je vidět, co chybí.
    val pocetGeneraci = (gen.size).coerceAtMost(6)
    val strany = remember(r, id) {
        buildList {
            add(Strana.Titul); add(Strana.Ty)
            for (g in 1 until pocetGeneraci) add(Strana.Generace(g))
            add(Strana.Strom); add(Strana.Mista); add(Strana.Hadanky)
        }
    }
    val pager = rememberPagerState { strany.size }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onZpet) { Text("‹ Knihy") }
            Spacer(Modifier.weight(1f))
            Text(r.osoba(id)?.celeJmeno ?: "", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.weight(1f))
            Text("${pager.currentPage + 1}/${strany.size}", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(end = 12.dp))
        }
        HorizontalPager(pager, Modifier.weight(1f)) { i ->
            when (val s = strany[i]) {
                Strana.Titul -> TitulniStrana(r, id) { scope.launch { pager.animateScrollToPage(1) } }
                Strana.Ty -> StranaTy(r, id)
                is Strana.Generace -> StranaGenerace(r, gen, s.g)
                Strana.Strom -> StromStrana(r, gen)
                Strana.Mista -> StranaMista(r)
                Strana.Hadanky -> StranaHadanky(r, gen)
            }
        }
        Row(Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.Center) {
            repeat(strany.size) { i ->
                Box(
                    Modifier.padding(3.dp).size(if (i == pager.currentPage) 10.dp else 7.dp).background(
                        if (i == pager.currentPage) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        CircleShape,
                    )
                )
            }
        }
    }
}

@Composable
private fun Stranka(obsah: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = obsah,
    )
}

@Composable
private fun TitulniStrana(r: Rodina, id: String, onDal: () -> Unit) {
    val o = r.osoba(id) ?: return
    val hotovo = r.procentaHotovo(id)
    Column(
        Modifier.fillMaxSize().padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("KNIHA PŘEDKŮ", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))
        Text(o.celeJmeno, style = MaterialTheme.typography.displaySmall, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(r.vydani, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(32.dp))
        Text(
            "Tahle kniha začíná tebou a vede zpátky k lidem, bez kterých bys tu nebyl${if (o.muz) "" else "a"}. " +
                "Některé stránky jsou zatím prázdné. Kdo z rodiny něco ví, může je dopsat.",
            style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, fontStyle = FontStyle.Italic,
        )
        Spacer(Modifier.height(28.dp))
        Text("Kniha je dopsaná z $hotovo %", style = MaterialTheme.typography.titleMedium)
        LinearProgressIndicator(progress = { hotovo / 100f }, modifier = Modifier.fillMaxWidth(0.7f).padding(top = 8.dp))
        Spacer(Modifier.height(28.dp))
        OutlinedButton(onClick = onDal) { Text("Začít číst  ›") }
    }
}

@Composable
private fun StranaTy(r: Rodina, id: String) {
    val o = r.osoba(id) ?: return
    Stranka {
        item { OsobaKarta(o, null, r.kontakt) }
        val sourozenci = r.sourozenci(o)
        if (sourozenci.isNotEmpty()) item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(18.dp)) {
                    Text("Sourozenci", style = MaterialTheme.typography.titleMedium)
                    sourozenci.forEach { Text(it.celeJmeno, style = MaterialTheme.typography.bodyLarge) }
                }
            }
        }
        item {
            Text(
                "Listuj doprava. Na každé další stránce je o generaci starší část rodiny.",
                style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StranaGenerace(r: Rodina, gen: List<List<Osoba?>>, g: Int) {
    val radek = gen.getOrNull(g) ?: return
    Stranka {
        item {
            Text(Rodina.nadpisGenerace(g), style = MaterialTheme.typography.headlineMedium)
            Text(
                when (g) {
                    1 -> "Tvoji rodiče."
                    2 -> "Rodiče tvých rodičů."
                    else -> "${(1 shl g)} lidí, ${g}. generace před tebou."
                },
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        for (par in 0 until radek.size / 2) {
            val dite = gen.getOrNull(g - 1)?.getOrNull(par) ?: continue
            val otec = radek[par * 2]
            val matka = radek[par * 2 + 1]
            val kdo = popis(g - 1, par, dite)
            if (otec == null && matka == null) {
                item { PrazdnaKarta(if (g == 1) "Tvoji rodiče" else "Rodiče osoby: $kdo", "Jak se jmenovali, kdy a kde se narodili? Pomoz knihu dopsat.", r.kontakt) }
            } else {
                for ((k, o) in listOf(otec, matka).withIndex()) item {
                    val vztah = Rodina.vztah(g, par * 2 + k)
                    if (o != null) OsobaKarta(o, vztah, r.kontakt, puvod = if (g >= 2) "rodič osoby: $kdo" else null)
                    else PrazdnaKarta(
                        if (g == 1) vztah.replaceFirstChar { it.uppercase() } else "${vztah.replaceFirstChar { it.uppercase() }} (rodič osoby: $kdo)",
                        "Víš, jak se jmenoval${if (k == 1) "a" else ""}? Pomoz knihu dopsat.", r.kontakt,
                    )
                }
            }
        }
    }
}

/** Krátký popis osoby pro nadpisy: „děda Alois Přidal“, „ty“. */
private fun popis(g: Int, i: Int, o: Osoba): String =
    if (g == 0) "ty" else "${Rodina.vztah(g, i).substringBefore(" z ")} ${if (o.jmenoNeznamo) o.prijmeni else o.celeJmeno}"

@Composable
private fun StranaMista(r: Rodina) {
    Stranka {
        item {
            Text("Místa předků", style = MaterialTheme.typography.headlineMedium)
            Text("Kde naši předci žili, křtili děti a kde jsou pohřbení.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        r.mista.forEach { m ->
            item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(m.nazev, style = MaterialTheme.typography.titleLarge)
                        m.fakta.forEach { Text("•  $it", style = MaterialTheme.typography.bodyMedium) }
                    }
                }
            }
        }
        item { Text("Zdroj: Wikipedie", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
private fun StranaHadanky(r: Rodina, gen: List<List<Osoba?>>) {
    var obecne by remember { mutableStateOf(false) }
    val otazky = buildList {
        for (g in 1 until gen.size) {
            val radek = gen[g]
            for (par in 0 until radek.size / 2) {
                val dite = gen[g - 1].getOrNull(par) ?: continue
                val otec = radek[par * 2]
                val matka = radek[par * 2 + 1]
                for ((k, o) in listOf(otec, matka).withIndex()) {
                    val otazka = o?.otazka ?: continue
                    add(popis(g, par * 2 + k, o) to otazka)
                }
                if (g <= 3) {
                    val kdo = popis(g - 1, par, dite)
                    when {
                        otec == null && matka == null -> add("Rodiče osoby: $kdo" to "Jak se jmenovali, kdy a kde se narodili?")
                        otec == null -> add("Táta osoby: $kdo" to "Jak se jmenoval, kdy a kde se narodil?")
                        matka == null -> add("Máma osoby: $kdo" to "Jak se jmenovala, kdy a kde se narodila?")
                    }
                }
            }
        }
    }
    Stranka {
        item {
            Text("Co ještě nevíme", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Tohle je rodinné dobrodružství. Každá vyřešená hádanka dopíše do knihy kus příběhu. " +
                    "Zeptej se rodičů a prarodičů, prohlédni staré fotky, zajdi na hřbitov a přečti náhrobky.",
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        otazky.forEach { (kdo, otazka) ->
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(kdo.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleMedium)
                        Text(otazka, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        item {
            OutlinedButton(onClick = { obecne = true }, modifier = Modifier.fillMaxWidth()) { Text("Poslat vzpomínku nebo příběh") }
        }
    }
    if (obecne) DoplnitDialog(null, r.kontakt, "Vzpomínka do knihy") { obecne = false }
}
