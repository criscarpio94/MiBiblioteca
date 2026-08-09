package com.example.mibiblioteca.ui.vistamodelo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mibiblioteca.dominio.modelo.Libro
import com.example.mibiblioteca.dominio.repositorio.LibroRepositorio
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


//ViewModel para la pantalla favoritos
class FavoritosViewModel(
    private val libroRepositorio: LibroRepositorio
) : ViewModel() {

    val favoritos: StateFlow<List<Libro>> = libroRepositorio
        .obtenerFavoritos()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun eliminarFavorito(libro: Libro) {
        viewModelScope.launch {
            libroRepositorio.quitarFavorito(libro.id)
        }
    }
}
