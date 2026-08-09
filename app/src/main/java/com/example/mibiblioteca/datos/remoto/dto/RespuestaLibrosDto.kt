package com.example.mibiblioteca.datos.remoto.dto

import com.google.gson.annotations.SerializedName


//Data class para devolver un objeto para items
data class RespuestaLibrosDto(
    @SerializedName("totalItems")
    val totalElementos: Int = 0,

    @SerializedName("items")
    val libros: List<LibroDto>? = null
)
