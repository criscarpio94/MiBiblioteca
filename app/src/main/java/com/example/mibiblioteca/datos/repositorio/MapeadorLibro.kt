package com.example.mibiblioteca.datos.repositorio

import com.example.mibiblioteca.datos.local.entidades.LibroEntidad
import com.example.mibiblioteca.datos.remoto.dto.LibroDto
import com.example.mibiblioteca.dominio.modelo.Libro


//Mapeo entre capas de datos, convierte un DTO en libro
fun LibroDto.aDominio(esFavorito: Boolean = false): Libro? {
    val idLibro = id ?: return null
    val info = informacionVolume

    return Libro(
        id = idLibro,
        titulo = info?.titulo ?: "Sin título",
        autores = info?.autores?.joinToString(", ") ?: "Autor desconocido",
        descripcion = info?.descripcion ?: "",
        urlPortada = obtenerUrlPortada(),
        esFavorito = esFavorito
    )
}


//Para convertir una fila de room a un libro
fun LibroEntidad.aDominio(): Libro {
    return Libro(
        id = id,
        titulo = titulo,
        autores = autores,
        descripcion = descripcion,
        urlPortada = urlPortada,
        esFavorito = esFavorito,
        textoResena = textoResena,
        rutaFotoResena = rutaFotoResena,
        fechaRegistro = fechaRegistro
    )
}


//Convertir libre de dominio a entidad o tabla en room
fun Libro.aEntidad(): LibroEntidad {
    return LibroEntidad(
        id = id,
        titulo = titulo,
        autores = autores,
        descripcion = descripcion,
        urlPortada = urlPortada,
        esFavorito = esFavorito,
        textoResena = textoResena,
        rutaFotoResena = rutaFotoResena,
        fechaRegistro = fechaRegistro
    )
}
