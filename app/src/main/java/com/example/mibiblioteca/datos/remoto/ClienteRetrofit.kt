package com.example.mibiblioteca.datos.remoto

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


//Patron singleton de retrofit con ok http para google books
object ClienteRetrofit {

    private const val URL_BASE = "https://www.googleapis.com/books/v1/"

    private val instanciaRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(URL_BASE)
            .client(ClienteHttp.crear())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiGoogleBooks: ApiGoogleBooks by lazy {
        instanciaRetrofit.create(ApiGoogleBooks::class.java)
    }
}
