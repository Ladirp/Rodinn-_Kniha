package cz.pridal.kniha

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import cz.pridal.kniha.ui.DomovScreen
import cz.pridal.kniha.ui.KnihaScreen
import cz.pridal.kniha.ui.KnihaTheme

class MainActivity : ComponentActivity() {
    private val vm: KnihaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KnihaTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val rodina by vm.rodina.collectAsState()
                    val kniha by vm.kniha.collectAsState()
                    val r = rodina
                    if (r == null) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    } else {
                        val id = kniha?.takeIf { r.osoby.containsKey(it) }
                        if (id == null) {
                            DomovScreen(vm, r)
                        } else {
                            BackHandler { vm.otevri(null) }
                            KnihaScreen(r, id, onZpet = { vm.otevri(null) })
                        }
                    }
                }
            }
        }
    }
}
