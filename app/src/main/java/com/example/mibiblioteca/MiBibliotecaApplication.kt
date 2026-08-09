package com.example.mibiblioteca

import android.app.Application
import com.example.mibiblioteca.datos.ContenedorDependencias


//Clase aplicacion muestra el contenedor de dependencias de toda la app
class MiBibliotecaApplication : Application() {

    lateinit var contenedor: ContenedorDependencias
        private set

    override fun onCreate() {
        super.onCreate()
        contenedor = ContenedorDependencias(this)
    }
}
