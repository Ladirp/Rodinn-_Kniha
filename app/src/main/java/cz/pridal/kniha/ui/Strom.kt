package cz.pridal.kniha.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cz.pridal.kniha.data.Osoba
import cz.pridal.kniha.data.Rodina

/** Vývod předků: sloupec = generace, zleva ty, doprava starší předci. */
@Composable
fun StromStrana(r: Rodina, gen: List<List<Osoba?>>) {
    val sloupcu = gen.size.coerceAtMost(5)
    val radku = 1 shl (sloupcu - 1)
    val vyska = (radku * 66).coerceAtLeast(360)
    Column(Modifier.fillMaxSize()) {
        Text(
            "Posouvej do stran i nahoru a dolů. Tátova strana je nahoře, mámina dole.",
            style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
        )
        Box(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).horizontalScroll(rememberScrollState())) {
            Row(Modifier.height(vyska.dp).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (g in 0 until sloupcu) {
                    val radek = gen[g]
                    Column(Modifier.width(150.dp).fillMaxSize()) {
                        radek.forEachIndexed { i, o ->
                            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                val ditekZname = g == 0 || gen[g - 1].getOrNull(i / 2) != null
                                if (o != null || ditekZname) Policko(o, if (g == 0) "ty" else Rodina.vztah(g, i).substringBefore(" z "))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Policko(o: Osoba?, vztah: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (o == null) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp, shadowElevation = if (o == null) 0.dp else 1.dp,
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
    ) {
        Column(Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text(vztah, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1)
            Text(
                o?.let { if (it.jmenoNeznamo) "? ${it.prijmeni}" else it.celeJmeno } ?: "?",
                style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis,
            )
            o?.roky?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}
