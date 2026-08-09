package com.example.mibiblioteca.ui.vistamodelo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mibiblioteca.dominio.modelo.ResultadoRed
import com.example.mibiblioteca.dominio.modelo.Libro
import com.example.mibiblioteca.dominio.repositorio.LibroRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


//VewModel para mostrar estado de la busqueda y la consulta
class BuscadorViewModel(
    private val libroRepositorio: LibroRepositorio
) : ViewModel() {

    private val _consulta = MutableStateFlow("")
    val consulta: StateFlow<String> = _consulta.asStateFlow()

    private val _estadoBusqueda = MutableStateFlow<EstadoBusqueda>(EstadoBusqueda.Inicial)
    val estadoBusqueda: StateFlow<EstadoBusqueda> = _estadoBusqueda.asStateFlow()

    fun actualizarConsulta(texto: String) {
        _consulta.value = texto
    }


    //Busqueda de libro en google bolks dentro de viewmodels
    fun buscarLibros() {
        val textoConsulta = _consulta.value.trim()
        if (textoConsulta.isEmpty()) return

        viewModelScope.launch {
            _estadoBusqueda.value = EstadoBusqueda.Cargando

            when (val resultado = libroRepositorio.buscarLibrosEnRed(textoConsulta)) {
                is ResultadoRed.Exito -> {
                    _estadoBusqueda.value = if (resultado.datos.isEmpty()) {
                        EstadoBusqueda.Error("No se encontraron libros para \"$textoConsulta\".")
                    } else {
                        EstadoBusqueda.Exito(resultado.datos)
                    }
                }
                is ResultadoRed.Error -> {
                    _estadoBusqueda.value = EstadoBusqueda.Error(resultado.mensaje)
                }
                is ResultadoRed.Carga -> {
                    _estadoBusqueda.value = EstadoBusqueda.Cargando
                }
            }
        }
    }


    //Funcion alterna para libro favorito
    fun alternarFavorito(libro: Libro) {
        viewModelScope.launch {
            if (libro.esFavorito) {
                libroRepositorio.quitarFavorito(libro.id)
            } else {
                libroRepositorio.guardarComoFavorito(libro.copy(esFavorito = true))
            }
            actualizarFavoritoEnLista(libro.id, !libro.esFavorito)
        }
    }

    
    //Actualizador de icono de favorito
    private fun actualizarFavoritoEnLista(idLibro: String, esFavorito: Boolean) {
        val estadoActual = _estadoBusqueda.value
        if (estadoActual is EstadoBusqueda.Exito) {
            _estadoBusqueda.value = EstadoBusqueda.Exito(
                estadoActual.libros.map { libro ->
                    if (libro.id == idLibro) libro.copy(esFavorito = esFavorito) else libro
                }
            )
        }
    }

    fun reiniciarBusqueda() {
        _consulta.value = ""
        _estadoBusqueda.value = EstadoBusqueda.Inicial
    }
}
