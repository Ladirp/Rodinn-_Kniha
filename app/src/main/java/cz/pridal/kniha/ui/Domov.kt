package cz.pridal.kniha.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cz.pridal.kniha.KnihaViewModel
import cz.pridal.kniha.data.Doplneni
import cz.pridal.kniha.data.Rodina
import cz.pridal.kniha.data.Sdileni
import cz.pridal.kniha.data.Updater

@Composable
fun DomovScreen(vm: KnihaViewModel, r: Rodina) {
    val ctx = LocalContext.current
    val aktualizace by vm.aktualizace.collectAsState()
    val novaData by vm.novaData.collectAsState()
    LazyColumn(
        Modifier.fillMaxSize().safeDrawingPadding(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 8.dp)) {
                Text("Rodinná kniha", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
                Text(r.vydani, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Každý z nás tu má svou vlastní knihu. Začíná jeho jménem a vede zpátky přes rodiče a prarodiče, " +
                        "tak daleko, kam až jsme zatím došli. Kniha ještě není dopsaná – píšeme ji spolu.",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        aktualizace?.let { i -> item { AktualizacePanel(i) } }
        if (novaData) item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary)) {
                Text(
                    "Kniha se právě dopsala o nové údaje.",
                    color = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.padding(16.dp).clickable { vm.skryjNovaData() },
                )
            }
        }
        item { Text("Čí knihu otevřeme?", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 8.dp)) }
        items(r.knihy.mapNotNull { r.osoba(it) }) { o ->
            Card(
                Modifier.fillMaxWidth().clickable { vm.otevri(o.id) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text(o.celeJmeno, style = MaterialTheme.typography.headlineSmall)
                    Text("Kniha předků · ${r.procentaHotovo(o.id)} % dopsáno", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        val moje = Doplneni.seznam(ctx)
        if (moje.isNotEmpty()) item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Tvoje doplnění", style = MaterialTheme.typography.titleMedium)
                    moje.take(10).forEach { z ->
                        Text(
                            "${z.cas} · ${z.oKom.substringBefore(" [")} – " + if (z.odeslano) "čeká na ověření" else "čeká na odeslání",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
        item {
            FilledTonalButton(onClick = { Sdileni.pozvat(ctx) }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                Text("Pozvat další z rodiny")
            }
        }
        item {
            Text(
                "Verze aplikace ${Updater.verze(ctx)} · data verze ${r.verze}",
                style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
