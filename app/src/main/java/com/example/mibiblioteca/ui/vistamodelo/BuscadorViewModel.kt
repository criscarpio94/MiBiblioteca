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


//ViewModel orquestaodr de la pantalla de busqueda
class BuscadorViewModel(
    private val libroRepositorio: LibroRepositorio
) : ViewModel() {

    private val _consulta = MutableStateFlow("")
    val consulta: StateFlow<String> = _consulta.asStateFlow()

    private val _estadoBusqueda = MutableStateFlow<EstadoBusqueda>(EstadoBusqueda.Cargando)
    val estadoBusqueda: StateFlow<EstadoBusqueda> = _estadoBusqueda.asStateFlow()

    init {
        cargarLibrosSugeridos()
    }

    fun actualizarConsulta(texto: String) {
        _consulta.value = texto
    }


    //Catalogo inicial de libros al abrir la pantalla de busqueda
    fun cargarLibrosSugeridos() {
        viewModelScope.launch {
            _estadoBusqueda.value = EstadoBusqueda.Cargando
            when (val resultado = libroRepositorio.obtenerLibrosSugeridos()) {
                is ResultadoRed.Exito -> {
                    _estadoBusqueda.value = if (resultado.datos.isEmpty()) {
                        EstadoBusqueda.Inicial
                    } else {
                        EstadoBusqueda.Exito(
                            libros = resultado.datos,
                            esResultadoDeBusqueda = false
                        )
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

    fun buscarLibros() {
        val textoConsulta = _consulta.value.trim()
        if (textoConsulta.isEmpty()) {
            cargarLibrosSugeridos()
            return
        }

        viewModelScope.launch {
            _estadoBusqueda.value = EstadoBusqueda.Cargando

            when (val resultado = libroRepositorio.buscarLibrosEnRed(textoConsulta)) {
                is ResultadoRed.Exito -> {
                    _estadoBusqueda.value = if (resultado.datos.isEmpty()) {
                        EstadoBusqueda.Error("No se encontraron libros para \"$textoConsulta\".")
                    } else {
                        EstadoBusqueda.Exito(
                            libros = resultado.datos,
                            esResultadoDeBusqueda = true,
                            consultaMostrada = textoConsulta
                        )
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

    private fun actualizarFavoritoEnLista(idLibro: String, esFavorito: Boolean) {
        val estadoActual = _estadoBusqueda.value
        if (estadoActual is EstadoBusqueda.Exito) {
            _estadoBusqueda.value = estadoActual.copy(
                libros = estadoActual.libros.map { libro ->
                    if (libro.id == idLibro) libro.copy(esFavorito = esFavorito) else libro
                }
            )
        }
    }

    fun reiniciarBusqueda() {
        _consulta.value = ""
        cargarLibrosSugeridos()
    }
}
