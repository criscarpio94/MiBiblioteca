package com.example.mibiblioteca.datos.remoto

import com.example.mibiblioteca.datos.remoto.dto.LibroDto
import com.example.mibiblioteca.datos.remoto.dto.RespuestaLibrosDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query


//Interfaz con consultas o querys para google books
interface ApiGoogleBooks {

    @GET("volumes")
    suspend fun buscarLibros(
        @Query("q") consulta: String,
        @Query("maxResults") maxResultados: Int = 20,
        @Query("startIndex") indiceInicio: Int = 0,
        @Query("langRestrict") idioma: String? = null,
        @Query("orderBy") orden: String? = null,
        @Query("key") claveApi: String? = null
    ): RespuestaLibrosDto

    @GET("volumes/{idLibro}")
    suspend fun obtenerLibroPorId(
        @Path("idLibro") idLibro: String,
        @Query("key") claveApi: String? = null
    ): LibroDto
}
