package com.example.mibiblioteca.datos.remoto

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


//Para que retrofit construya una sola vez por cada proceso.
object ClienteRetrofit {

    private const val URL_BASE = "https://www.googleapis.com/books/v1/"

    private val instanciaRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(URL_BASE)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    //Instanciar lista para el repositorio
    val apiGoogleBooks: ApiGoogleBooks by lazy {
        instanciaRetrofit.create(ApiGoogleBooks::class.java)
    }
}
