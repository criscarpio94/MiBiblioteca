package com.example.mibiblioteca.ui.vistamodelo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mibiblioteca.dominio.modelo.ResultadoRed
import com.example.mibiblioteca.dominio.repositorio.LibroRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


//ViewMOdel de la pantala Detalle
class DetalleViewModel(
    private val libroRepositorio: LibroRepositorio,
    private val idLibro: String
) : ViewModel() {

    private val _estadoDetalle = MutableStateFlow<EstadoDetalle>(EstadoDetalle.Cargando)
    val estadoDetalle: StateFlow<EstadoDetalle> = _estadoDetalle.asStateFlow()


    //Texto que se puede editar para las reseñas de los libros
    private val _textoResena = MutableStateFlow("")
    val textoResena: StateFlow<String> = _textoResena.asStateFlow()


    //Mensaje para el permiso de la camara
    private val _mensajePermisoCamara = MutableStateFlow<String?>(null)
    val mensajePermisoCamara: StateFlow<String?> = _mensajePermisoCamara.asStateFlow()

    init {
        cargarLibro()
    }

    fun cargarLibro() {
        viewModelScope.launch {
            _estadoDetalle.value = EstadoDetalle.Cargando
            when (val resultado = libroRepositorio.obtenerLibroDeRed(idLibro)) {
                is ResultadoRed.Exito -> {
                    _textoResena.value = resultado.datos.textoResena.orEmpty()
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

    fun actualizarTextoResena(texto: String) {
        _textoResena.value = texto
    }


    //Persistencia de la reseña en room
    fun guardarResena() {
        val estadoActual = _estadoDetalle.value
        if (estadoActual !is EstadoDetalle.Exito) return

        viewModelScope.launch {
            val texto = _textoResena.value.trim().ifBlank { null }
            val libro = estadoActual.libro
            libroRepositorio.guardarResenaLocal(
                libro = libro,
                textoResena = texto,
                rutaFotoResena = libro.rutaFotoResena
            )
            _estadoDetalle.value = EstadoDetalle.Exito(
                libro.copy(textoResena = texto)
            )
        }
    }

    
    //Funcion para guardar la ruta de la foto tomada con la camara
    fun adjuntarFotoCapturada(rutaAbsoluta: String) {
        val estadoActual = _estadoDetalle.value
        if (estadoActual !is EstadoDetalle.Exito) return

        viewModelScope.launch {
            val libro = estadoActual.libro
            val texto = _textoResena.value.trim().ifBlank { null } ?: libro.textoResena
            libroRepositorio.guardarResenaLocal(
                libro = libro,
                textoResena = texto,
                rutaFotoResena = rutaAbsoluta
            )
            _estadoDetalle.value = EstadoDetalle.Exito(
                libro.copy(
                    textoResena = texto,
                    rutaFotoResena = rutaAbsoluta
                )
            )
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

    fun mostrarMensajePermisoDenegado(mensaje: String) {
        _mensajePermisoCamara.value = mensaje
    }

    fun limpiarMensajePermisoCamara() {
        _mensajePermisoCamara.value = null
    }
}
