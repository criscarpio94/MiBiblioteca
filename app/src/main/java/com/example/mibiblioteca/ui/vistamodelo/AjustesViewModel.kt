package com.example.mibiblioteca.ui.vistamodelo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mibiblioteca.datos.local.preferencias.PreferenciasUsuario
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


//ViewModel para pantalla de ajustes
class AjustesViewModel(
    private val preferenciasUsuario: PreferenciasUsuario
) : ViewModel() {

    val modoOscuro: StateFlow<Boolean> = preferenciasUsuario
        .modoOscuro
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    fun cambiarModoOscuro(activado: Boolean) {
        viewModelScope.launch {
            preferenciasUsuario.guardarModoOscuro(activado)
        }
    }
}
