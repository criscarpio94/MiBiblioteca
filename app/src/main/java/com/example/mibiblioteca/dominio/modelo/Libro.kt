package com.example.mibiblioteca.dominio.modelo

//Data class de modelo
data class Libro(
    val id: String,
    val titulo: String,
    val autores: String,
    val descripcion: String,
    val urlPortada: String?,
    val esFavorito: Boolean = false,
    val textoResena: String? = null,
    val rutaFotoResena: String? = null,
    val fechaRegistro: Long = System.currentTimeMillis()
)
