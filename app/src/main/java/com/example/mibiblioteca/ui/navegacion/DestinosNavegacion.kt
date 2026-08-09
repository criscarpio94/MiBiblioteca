package com.example.mibiblioteca.ui.navegacion


//Rutas del navhost para navegacion
object DestinosNavegacion {

    const val BIENVENIDA = "bienvenida"
    const val BUSQUEDA = "busqueda"
    const val FAVORITOS = "favoritos"
    const val AJUSTES = "ajustes"
    const val DETALLE = "detalle/{idLibro}"

    /** Construye la ruta concreta para navegar al detalle de un libro. */
    fun rutaDetalle(idLibro: String): String = "detalle/$idLibro"

    const val ARG_ID_LIBRO = "idLibro"
}
