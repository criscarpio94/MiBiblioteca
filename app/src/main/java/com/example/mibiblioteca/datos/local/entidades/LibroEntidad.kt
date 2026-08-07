package com.example.mibiblioteca.datos.local.entidades

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

//Entidad para ibro que se guarda de manera local
@Entity(tableName = "libros")
data class LibroEntidad(

    //Identificador único del libro en Google Books
    @PrimaryKey
    val id: String,

    val titulo: String,

    //Autores
    val autores: String = "",

    val descripcion: String = "",

    //URL de la portada; Coil la cargará en las pantallas de lista y detalle
    @ColumnInfo(name = "url_portada")
    val urlPortada: String? = null,

    //Estado para guardar favoritos
    @ColumnInfo(name = "es_favorito")
    val esFavorito: Boolean = false,

    //Texto para reseñas
    @ColumnInfo(name = "texto_resena")
    val textoResena: String? = null,

    //Ruta de la imagen local para la foto de la reseña
    @ColumnInfo(name = "ruta_foto_resena")
    val rutaFotoResena: String? = null,

    //Tiempo para guardar la primera vez
    @ColumnInfo(name = "fecha_registro")
    val fechaRegistro: Long = System.currentTimeMillis()
)
