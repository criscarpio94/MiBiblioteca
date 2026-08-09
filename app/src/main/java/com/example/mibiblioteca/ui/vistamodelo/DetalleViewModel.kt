package com.example.mibiblioteca.ui.vistamodelo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mibiblioteca.dominio.modelo.Libro
import com.example.mibiblioteca.dominio.modelo.ResultadoRed
import com.example.mibiblioteca.dominio.repositorio.LibroRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


//ViewModel para la pantalla de detalle
class DetalleViewModel(
    private val libroRepositorio: LibroRepositorio,
    private val idLibro: String
) : ViewModel() {

    private val _estadoDetalle = MutableStateFlow<EstadoDetalle>(EstadoDetalle.Cargando)
    val estadoDetalle: StateFlow<EstadoDetalle> = _estadoDetalle.asStateFlow()

    init {
        cargarLibro()
    }

    fun cargarLibro() {
        viewModelScope.launch {
            _estadoDetalle.value = EstadoDetalle.Cargando
            when (val resultado = libroRepositorio.obtenerLibroDeRed(idLibro)) {
                is ResultadoRed.Exito -> {
                    _estadoDetalle.value = EstadoDetalle.Exito(resultado.datos)
                }
                is ResultadoRed.Error -> {
                    _estadoDetalle.value = EstadoDetalle.Error(resultado.mensaje)
                }
                is ResultadoRed.Carga -> {
                    _estadoDetalle.value = EstadoDetalle.Cargando
                }
            }
        }
    }

    fun alternarFavorito() {
        val estadoActual = _estadoDetalle.value
        if (estadoActual !is EstadoDetalle.Exito) return

        viewModelScope.launch {
            val libro = estadoActual.libro
            if (libro.esFavorito) {
                libroRepositorio.quitarFavorito(libro.id)
            } else {
                libroRepositorio.guardarComoFavorito(libro.copy(esFavorito = true))
            }
            _estadoDetalle.value = EstadoDetalle.Exito(
                libro.copy(esFavorito = !libro.esFavorito)
            )
        }
    }
}
