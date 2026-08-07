package com.example.mibiblioteca.datos.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.mibiblioteca.datos.local.entidades.LibroEntidad
import kotlinx.coroutines.flow.Flow

//Dao que permite el acceso a la tabla de datos libros
@Dao
interface LibroDao {


    //Insertar o reemplaar un libro
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarLibro(libro: LibroEntidad)

    //Insertar o reemplazar varios libros
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarLibros(libros: List<LibroEntidad>)

    //Actualizar los campos de un libro (reseña, favorito, foto, etc)
    @Update
    suspend fun actualizarLibro(libro: LibroEntidad)

    //Eliminar un registro de la bdd
    @Delete
    suspend fun eliminarLibro(libro: LibroEntidad)

    //Eliminar libro por id
    @Query("DELETE FROM libros WHERE id = :idLibro")
    suspend fun eliminarLibroPorId(idLibro: String)

    //Obtener libro, null si no esta guardado de manera local
    @Query("SELECT * FROM libros WHERE id = :idLibro LIMIT 1")
    suspend fun obtenerLibroPorId(idLibro: String): LibroEntidad?

    //Lista completa de libros, y flow actualiza de forma automatica la pantallafavoritos
    @Query("SELECT * FROM libros ORDER BY fecha_registro DESC")
    fun obtenerTodosLosLibros(): Flow<List<LibroEntidad>>

    //Libros marcados como favoritos en orden
    @Query("SELECT * FROM libros WHERE es_favorito = 1 ORDER BY fecha_registro DESC")
    fun obtenerFavoritos(): Flow<List<LibroEntidad>>

    //Libros que tienen texto de reseña
    @Query(
        """
        SELECT * FROM libros 
        WHERE texto_resena IS NOT NULL AND texto_resena != '' 
           OR ruta_foto_resena IS NOT NULL 
        ORDER BY fecha_registro DESC
        """
    )
    fun obtenerLibrosConResena(): Flow<List<LibroEntidad>>

    //Para comprobar si un libro ya esta guardado
    @Query("SELECT EXISTS(SELECT 1 FROM libros WHERE id = :idLibro)")
    suspend fun existeLibro(idLibro: String): Boolean
}
