package com.example.mibiblioteca.ui.vistamodelo

import com.example.mibiblioteca.dominio.modelo.Libro

//Estados para la pantalla de busqueda
sealed class EstadoBusqueda {
    data object Inicial : EstadoBusqueda()
    data object Cargando : EstadoBusqueda()
    data class Exito(val libros: List<Libro>) : EstadoBusqueda()
    data class Error(val mensaje: String) : EstadoBusqueda()
}
