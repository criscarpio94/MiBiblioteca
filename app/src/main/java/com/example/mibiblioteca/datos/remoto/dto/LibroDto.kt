package com.example.mibiblioteca.datos.remoto.dto

import com.google.gson.annotations.SerializedName


//DTO Objetos de transferencia de datos, en el repositorio se convierte el DTO al modelo de la api antes de llegar
// a la interfaz grafica
data class LibroDto(
    val id: String? = null,

    @SerializedName("volumeInfo")
    val informacionVolume: InformacionVolumeDto? = null
) {

    //Direccion de la portada para Coil se fuera para que google deuelva http
    fun obtenerUrlPortada(): String? {
        val url = informacionVolume?.enlacesImagen?.miniatura
        return url?.replace("http://", "https://")
    }
}


//Objeto para metadatos Json par libros
data class InformacionVolumeDto(
    @SerializedName("title")
    val titulo: String? = null,

    @SerializedName("authors")
    val autores: List<String>? = null,

    @SerializedName("description")
    val descripcion: String? = null,

    @SerializedName("imageLinks")
    val enlacesImagen: EnlacesImagenDto? = null
)


//Objeto para los links de imagenes
data class EnlacesImagenDto(
    @SerializedName("thumbnail")
    val miniatura: String? = null,

    @SerializedName("smallThumbnail")
    val miniaturaPequena: String? = null
)
