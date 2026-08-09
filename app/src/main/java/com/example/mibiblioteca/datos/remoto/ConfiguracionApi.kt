package com.example.mibiblioteca.datos.remoto

import com.example.mibiblioteca.BuildConfig


//Parametros de manera globar para realizar petidicones a google books
object ConfiguracionApi {

    val claveGoogleBooks: String? = BuildConfig.GOOGLE_BOOKS_API_KEY
        .takeIf { it.isNotBlank() }

    /** Consulta amplia en español para poblar la pantalla al abrirla. */
    const val CONSULTA_LIBROS_SUGERIDOS = "libros clásicos literatura"

    const val IDIOMA_POR_DEFECTO = "es"
    const val MAX_RESULTADOS_BUSQUEDA = 20
    const val MAX_RESULTADOS_SUGERIDOS = 15
}
