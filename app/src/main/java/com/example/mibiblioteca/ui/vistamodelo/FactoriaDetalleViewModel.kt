package com.example.mibiblioteca.ui.vistamodelo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mibiblioteca.datos.ContenedorDependencias


//Clase para fabrica de viewmodel donde el id de un libre se recibe como argumento para navegacion
class FactoriaDetalleViewModel(
    private val contenedor: ContenedorDependencias,
    private val idLibro: String
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DetalleViewModel::class.java)) {
            return DetalleViewModel(contenedor.libroRepositorio, idLibro) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}
