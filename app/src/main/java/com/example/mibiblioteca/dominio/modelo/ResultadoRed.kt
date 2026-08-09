package com.example.mibiblioteca.dominio.modelo

//Para los estados de red, para que utilice ViewModel
sealed class ResultadoRed<out T> {

    data object Carga : ResultadoRed<Nothing>()

    data class Exito<T>(val datos: T) : ResultadoRed<T>()

    data class Error(
        val mensaje: String,
        val causa: Throwable? = null
    ) : ResultadoRed<Nothing>()
}
