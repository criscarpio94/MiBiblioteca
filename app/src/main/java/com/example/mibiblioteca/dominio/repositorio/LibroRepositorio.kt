package com.example.mibiblioteca.dominio.repositorio

import com.example.mibiblioteca.dominio.modelo.Libro
import com.example.mibiblioteca.dominio.modelo.ResultadoRed
import kotlinx.coroutines.flow.Flow

//Repositorio
interface LibroRepositorio {


    //Para buscar libros en la api de google books
    suspend fun buscarLibrosEnRed(consulta: String): ResultadoRed<List<Libro>>


    //Mostrar Catalogo precargado de libros al abrir pantalla de busqueda
    suspend fun obtenerLibrosSugeridos(): ResultadoRed<List<Libro>>


    //Obtener detalle de un libro desde la red por medio de su ID
    suspend fun obtenerLibroDeRed(idLibro: String): ResultadoRed<Libro>


    //Para ver favoritos en room
    fun obtenerFavoritos(): Flow<List<Libro>>


    //Marcar o guardar libro como favorito
    suspend fun guardarComoFavorito(libro: Libro)


    //Quitar libro de favoritos
    suspend fun quitarFavorito(idLibro: String)


    //Actualizar la reseña de un libro
    suspend fun actualizarResena(
        idLibro: String,
        textoResena: String?,
        rutaFotoResena: String? = null
    )


    //Guardar y actualizar foto en room
    suspend fun guardarResenaLocal(
        libro: Libro,
        textoResena: String?,
        rutaFotoResena: String?
    )


    //Para ver si el libro esta marcado como favorito
    suspend fun esFavorito(idLibro: String): Boolean

    
    //Recuperar un libro guardado en local
    suspend fun obtenerLibroLocal(idLibro: String): Libro?
}
