package cz.pridal.kniha

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cz.pridal.kniha.data.Data
import cz.pridal.kniha.data.Doplneni
import cz.pridal.kniha.data.Rodina
import cz.pridal.kniha.data.Updater
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class KnihaViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("kniha", 0)

    private val _rodina = MutableStateFlow<Rodina?>(null)
    val rodina: StateFlow<Rodina?> = _rodina

    private val _aktualizace = MutableStateFlow<Updater.Info?>(null)
    val aktualizace: StateFlow<Updater.Info?> = _aktualizace

    private val _novaData = MutableStateFlow(false)
    val novaData: StateFlow<Boolean> = _novaData

    private val _kniha = MutableStateFlow(prefs.getString("kniha", null))
    val kniha: StateFlow<String?> = _kniha

    init {
        viewModelScope.launch {
            val r = Data.nacti(app)
            _rodina.value = r
            Data.stahni(app, r.verze)?.let { _rodina.value = it; _novaData.value = true }
        }
        viewModelScope.launch { _aktualizace.value = Updater.zkontroluj(app) }
        viewModelScope.launch { Doplneni.odesliCekajici(app) }
    }

    fun otevri(id: String?) {
        _kniha.value = id
        prefs.edit().putString("kniha", id).apply()
    }

    fun skryjNovaData() { _novaData.value = false }
}
