package com.example.mibiblioteca.datos.remoto

import com.example.mibiblioteca.datos.remoto.dto.LibroDto
import com.example.mibiblioteca.datos.remoto.dto.RespuestaLibrosDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query


//Interface para que retrofit se conecte con google books
//Documentación: https://developers.google.com/books/docs/v1/using
//Base URL: https://www.googleapis.com/books/v1/
interface ApiGoogleBooks {

    //Para buscar libros por titulo, autor o palabra clave
    @GET("volumes")
    suspend fun buscarLibros(
        @Query("q") consulta: String,
        @Query("maxResults") maxResultados: Int = 20,
        @Query("startIndex") indiceInicio: Int = 0
    ): RespuestaLibrosDto

    //Se obtiene el detalle de un libro por medio de ID
    @GET("volumes/{idLibro}")
    suspend fun obtenerLibroPorId(
        @Path("idLibro") idLibro: String
    ): LibroDto
}
