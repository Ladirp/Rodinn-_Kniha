package cz.pridal.kniha.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.platform.LocalUriHandler
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cz.pridal.kniha.data.Doplneni
import cz.pridal.kniha.data.Osoba
import cz.pridal.kniha.data.Sdileni
import cz.pridal.kniha.data.Updater
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun Stitek(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        shape = RoundedCornerShape(50),
    ) {
        Text(text, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
    }
}

/** Karta jedné osoby v knize. */
@Composable
fun OsobaKarta(o: Osoba, vztah: String?, kontakt: String, modifier: Modifier = Modifier, puvod: String? = null) {
    var doplnit by remember { mutableStateOf(false) }
    Card(
        modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            vztah?.let { Text(it.uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary) }
            puvod?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            Text(
                if (o.jmenoNeznamo) "${o.prijmeni} (křestní jméno zatím neznáme)" else o.celeJmeno,
                style = MaterialTheme.typography.titleLarge,
            )
            o.rodne?.let { Text("rozená $it", style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic) }
            o.roky?.let { Text(it, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            o.narozeni?.misto?.let { Udaj("Narozen${if (o.muz) "" else "a"}", it) }
            o.bydliste?.let { Udaj("Bydliště", it) }
            o.povolani?.let { Udaj("Povolání", it) }
            o.pohrben?.let { Udaj("Pohřben${if (o.muz) "" else "a"}", it) }
            o.poznamka?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            if (o.odkazy.isNotEmpty()) {
                val uri = LocalUriHandler.current
                o.odkazy.forEach { od ->
                    TextButton(onClick = { runCatching { uri.openUri(od.url) } }, contentPadding = PaddingValues(0.dp)) {
                        Text("🔗 ${od.text}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            o.nejiste?.let {
                Spacer(Modifier.height(2.dp)); Stitek("zatím neověřeno")
                Text(it, style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic)
            }
            o.pribehy.forEach { p ->
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp), modifier = Modifier.padding(top = 6.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(p.nadpis, style = MaterialTheme.typography.titleMedium)
                        Text(p.text, style = MaterialTheme.typography.bodyLarge)
                        if (!p.overeno) Stitek("rodinné vyprávění, zatím neověřeno")
                        p.zdroj?.let { Text("Zdroj: $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                }
            }
            o.otazka?.let {
                Text("Hádanku k této osobě najdeš na konci knihy.", style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedButton(onClick = { doplnit = true }, modifier = Modifier.padding(top = 4.dp)) { Text("Vím něco víc") }
        }
    }
    if (doplnit) DoplnitDialog(o, kontakt) { doplnit = false }
}

@Composable
private fun Udaj(nazev: String, hodnota: String) {
    Row { Text("$nazev: ", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold); Text(hodnota, style = MaterialTheme.typography.bodyMedium) }
}

/** Karta pro předka (nebo pár předků), o kterém zatím nevíme nic. */
@Composable
fun PrazdnaKarta(nadpis: String, vyzva: String, kontakt: String) {
    var doplnit by remember { mutableStateOf(false) }
    Card(
        Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(nadpis, style = MaterialTheme.typography.titleMedium)
            Text("Tady kniha zatím mlčí… $vyzva", style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic)
            OutlinedButton(onClick = { doplnit = true }) { Text("Vím něco víc") }
        }
    }
    if (doplnit) DoplnitDialog(null, kontakt, nadpis = nadpis) { doplnit = false }
}

@Composable
fun DoplnitDialog(o: Osoba?, kontakt: String, nadpis: String? = null, onHotovo: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var autor by remember { mutableStateOf(Doplneni.autor(ctx)) }
    var text by remember { mutableStateOf("") }
    var ukladam by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = { if (!ukladam) onHotovo() },
        title = { Text(o?.celeJmeno?.ifBlank { null } ?: nadpis ?: "Doplnit knihu") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Napiš, co víš: jména, data, místa, historky. Uloží se to a $kontakt to ověří a dopíše do knihy.")
                OutlinedTextField(autor, { autor = it }, label = { Text("Kdo píše") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(text, { text = it }, label = { Text("Co víš") }, minLines = 4, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(enabled = text.isNotBlank() && !ukladam, onClick = {
                if (!Doplneni.zapnuto) {
                    Sdileni.doplnit(ctx, o, kontakt, (if (autor.isNotBlank()) "Od: ${autor.trim()}\n" else "") + text.trim())
                    onHotovo(); return@Button
                }
                ukladam = true
                scope.launch {
                    val ok = Doplneni.pridej(ctx, o, nadpis, autor.trim(), text.trim())
                    Toast.makeText(
                        ctx,
                        if (ok) "Uloženo a odesláno. Po ověření se to objeví v knize." else "Uloženo v telefonu. Odešle se, až bude internet.",
                        Toast.LENGTH_LONG,
                    ).show()
                    ukladam = false
                    onHotovo()
                }
            }) { Text(if (ukladam) "Ukládám…" else "Uložit") }
        },
        dismissButton = { TextButton(enabled = !ukladam, onClick = onHotovo) { Text("Zrušit") } },
    )
}

/** Nabídka nové verze aplikace. */
@Composable
fun AktualizacePanel(i: Updater.Info) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var prubeh by remember { mutableStateOf<Int?>(null) }
    var soubor by remember { mutableStateOf<File?>(null) }
    Card(
        Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Je tu nová verze aplikace", style = MaterialTheme.typography.titleMedium)
            Text(i.nazev, style = MaterialTheme.typography.bodyMedium)
            Button(enabled = prubeh == null, onClick = {
                scope.launch {
                    val f = soubor ?: runCatching {
                        prubeh = 0
                        Updater.stahni(ctx, i) { prubeh = it }
                    }.getOrNull().also { prubeh = null }
                    if (f == null) {
                        Toast.makeText(ctx, "Stažení se nepovedlo, zkus to znovu", Toast.LENGTH_LONG).show(); return@launch
                    }
                    soubor = f
                    if (!Updater.instaluj(ctx, f)) Toast.makeText(ctx, "Povol instalaci a klepni znovu na Aktualizovat", Toast.LENGTH_LONG).show()
                }
            }) { Text(prubeh?.let { "Stahuji… $it %" } ?: "Aktualizovat") }
        }
    }
}
