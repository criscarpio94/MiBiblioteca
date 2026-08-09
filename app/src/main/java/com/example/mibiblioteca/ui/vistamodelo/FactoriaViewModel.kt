package com.example.mibiblioteca.ui.vistamodelo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mibiblioteca.datos.ContenedorDependencias


//Donde se fabrican los viewmodels
class FactoriaViewModel(
    private val contenedor: ContenedorDependencias
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(BuscadorViewModel::class.java) -> {
                BuscadorViewModel(contenedor.libroRepositorio) as T
            }
            modelClass.isAssignableFrom(FavoritosViewModel::class.java) -> {
                FavoritosViewModel(contenedor.libroRepositorio) as T
            }
            modelClass.isAssignableFrom(AjustesViewModel::class.java) -> {
                AjustesViewModel(contenedor.preferenciasUsuario) as T
            }
            else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
        }
    }
}
