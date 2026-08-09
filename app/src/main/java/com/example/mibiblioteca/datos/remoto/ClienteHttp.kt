package com.example.mibiblioteca.datos.remoto

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import java.util.concurrent.TimeUnit


//Clilente http para subsanar el error 429 que se presento en pruebas
object ClienteHttp {

    fun crear(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor { cadena ->
                val peticion = cadena.request().newBuilder()
                    .header("User-Agent", "MiBiblioteca/1.0 (Android; App-Academica)")
                    .build()
                cadena.proceed(peticion)
            }
            .addInterceptor(InterceptorReintentos429())
            .build()
    }

    private class InterceptorReintentos429 : Interceptor {
        override fun intercept(cadena: Interceptor.Chain): Response {
            val peticion = cadena.request()
            var respuesta = cadena.proceed(peticion)
            var intento = 0

            while (respuesta.code == 429 && intento < 3) {
                respuesta.close()
                Thread.sleep(2000L * (intento + 1))
                respuesta = cadena.proceed(peticion)
                intento++
            }
            return respuesta
        }
    }
}
