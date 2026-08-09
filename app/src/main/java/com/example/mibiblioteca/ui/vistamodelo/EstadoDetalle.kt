package com.example.mibiblioteca.ui.vistamodelo

import com.example.mibiblioteca.dominio.modelo.Libro


//Estado para la pantalla Detalle cuando se cargue un libro desde la red
sealed class EstadoDetalle {
    data object Cargando : EstadoDetalle()
    data class Exito(val libro: Libro) : EstadoDetalle()
    data class Error(val mensaje: String) : EstadoDetalle()
}
