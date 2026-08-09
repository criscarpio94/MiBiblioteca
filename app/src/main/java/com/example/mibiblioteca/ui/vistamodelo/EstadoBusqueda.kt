package com.example.mibiblioteca.ui.vistamodelo

import com.example.mibiblioteca.dominio.modelo.Libro

//Estados para la pantalla de busqueda
sealed class EstadoBusqueda {
    data object Inicial : EstadoBusqueda()
    data object Cargando : EstadoBusqueda()
    data class Exito(
        val libros: List<Libro>,

        //Si se realiza la busqueda muestra los resultados, caso contrario muestra libros sugeridos
        val esResultadoDeBusqueda: Boolean = true,
        val consultaMostrada: String? = null
    ) : EstadoBusqueda()
    data class Error(val mensaje: String) : EstadoBusqueda()
}
