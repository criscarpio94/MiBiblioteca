package com.example.mibiblioteca.datos

import android.content.Context
import com.example.mibiblioteca.datos.local.base_datos.BaseDatosLibros
import com.example.mibiblioteca.datos.local.preferencias.PreferenciasUsuario
import com.example.mibiblioteca.datos.remoto.ClienteRetrofit
import com.example.mibiblioteca.datos.repositorio.LibroRepositorioImpl
import com.example.mibiblioteca.dominio.repositorio.LibroRepositorio


//Contenedor de dependencias, construye al instancia de cada servicio
class ContenedorDependencias(contexto: Context) {

    private val contextoAplicacion = contexto.applicationContext

    private val baseDatos by lazy {
        BaseDatosLibros.obtenerInstancia(contextoAplicacion)
    }

    val preferenciasUsuario: PreferenciasUsuario by lazy {
        PreferenciasUsuario(contextoAplicacion)
    }

    val libroRepositorio: LibroRepositorio by lazy {
        LibroRepositorioImpl(
            apiGoogleBooks = ClienteRetrofit.apiGoogleBooks,
            libroDao = baseDatos.libroDao()
        )
    }
}
