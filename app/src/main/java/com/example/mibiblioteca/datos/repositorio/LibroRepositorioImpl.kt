package com.example.mibiblioteca.datos.repositorio

import com.example.mibiblioteca.datos.local.dao.LibroDao
import com.example.mibiblioteca.datos.remoto.ApiGoogleBooks
import com.example.mibiblioteca.datos.remoto.ConfiguracionApi
import com.example.mibiblioteca.datos.remoto.dto.RespuestaLibrosDto
import com.example.mibiblioteca.datos.remoto.ejecutarPeticionRed
import com.example.mibiblioteca.dominio.modelo.Libro
import com.example.mibiblioteca.dominio.modelo.ResultadoRed
import com.example.mibiblioteca.dominio.repositorio.LibroRepositorio
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


//Implementacion del repositorio, aqui se delega la logica para que el viewmodel sepa que elegir
class LibroRepositorioImpl(
    private val apiGoogleBooks: ApiGoogleBooks,
    private val libroDao: LibroDao
) : LibroRepositorio {

    override suspend fun buscarLibrosEnRed(consulta: String): ResultadoRed<List<Libro>> {
        val consultas = UtilidadConsultaBusqueda.generarConsultas(consulta)
        if (consultas.isEmpty()) {
            return ResultadoRed.Exito(emptyList())
        }

        var ultimoError: ResultadoRed.Error? = null

        for (textoConsulta in consultas) {
            when (val resultado = ejecutarPeticionApi(textoConsulta, ConfiguracionApi.MAX_RESULTADOS_BUSQUEDA)) {
                is ResultadoRed.Exito -> {
                    if (resultado.datos.isNotEmpty()) {
                        return ResultadoRed.Exito(resultado.datos)
                    }
                }
                is ResultadoRed.Error -> {
                    ultimoError = resultado
                    // Si es 429 u otro error de red, no seguir intentando variantes
                    if (resultado.causa is retrofit2.HttpException) {
                        return resultado
                    }
                }
                is ResultadoRed.Carga -> Unit
            }
        }

        return ultimoError ?: ResultadoRed.Exito(emptyList())
    }

    override suspend fun obtenerLibrosSugeridos(): ResultadoRed<List<Libro>> {
        return ejecutarPeticionApi(
            consulta = ConfiguracionApi.CONSULTA_LIBROS_SUGERIDOS,
            maxResultados = ConfiguracionApi.MAX_RESULTADOS_SUGERIDOS,
            orden = "relevance"
        )
    }


    //LLamada a la clave API de google books, en español y con mapeo de datos
    private suspend fun ejecutarPeticionApi(
        consulta: String,
        maxResultados: Int,
        orden: String? = null
    ): ResultadoRed<List<Libro>> {
        return when (val resultado = ejecutarPeticionRed {
            apiGoogleBooks.buscarLibros(
                consulta = consulta,
                maxResultados = maxResultados,
                idioma = ConfiguracionApi.IDIOMA_POR_DEFECTO,
                orden = orden,
                claveApi = ConfiguracionApi.claveGoogleBooks
            )
        }) {
            is ResultadoRed.Exito -> {
                ResultadoRed.Exito(mapearRespuesta(resultado.datos))
            }
            is ResultadoRed.Error -> resultado
            is ResultadoRed.Carga -> resultado
        }
    }

    private suspend fun mapearRespuesta(respuesta: RespuestaLibrosDto): List<Libro> {
        return respuesta.libros
            .orEmpty()
            .mapNotNull { dto -> dto.aDominio(esFavorito = esFavoritoLocal(dto.id)) }
    }

    override suspend fun obtenerLibroDeRed(idLibro: String): ResultadoRed<Libro> {
        return when (val resultado = ejecutarPeticionRed {
            apiGoogleBooks.obtenerLibroPorId(
                idLibro = idLibro,
                claveApi = ConfiguracionApi.claveGoogleBooks
            )
        }) {
            is ResultadoRed.Exito -> {
                val libro = resultado.datos.aDominio(esFavorito = esFavoritoLocal(idLibro))
                    ?: return ResultadoRed.Error("El libro recibido no tiene un ID válido.")
                // Fusionar datos locales (reseña, foto) si el usuario ya lo había guardado
                val local = obtenerLibroLocal(idLibro)
                ResultadoRed.Exito(
                    libro.copy(
                        esFavorito = local?.esFavorito ?: libro.esFavorito,
                        textoResena = local?.textoResena,
                        rutaFotoResena = local?.rutaFotoResena,
                        fechaRegistro = local?.fechaRegistro ?: libro.fechaRegistro
                    )
                )
            }
            is ResultadoRed.Error -> resultado
            is ResultadoRed.Carga -> resultado
        }
    }

    override fun obtenerFavoritos(): Flow<List<Libro>> {
        return libroDao.obtenerFavoritos().map { entidades ->
            entidades.map { it.aDominio() }
        }
    }

    override suspend fun guardarComoFavorito(libro: Libro) {
        val existente = libroDao.obtenerLibroPorId(libro.id)
        val entidad = libro.aEntidad().copy(
            esFavorito = true,
            textoResena = existente?.textoResena ?: libro.textoResena,
            rutaFotoResena = existente?.rutaFotoResena ?: libro.rutaFotoResena,
            fechaRegistro = existente?.fechaRegistro ?: System.currentTimeMillis()
        )
        libroDao.insertarLibro(entidad)
    }

    override suspend fun quitarFavorito(idLibro: String) {
        val existente = libroDao.obtenerLibroPorId(idLibro) ?: return
        val tieneResena = !existente.textoResena.isNullOrBlank() || existente.rutaFotoResena != null

        if (tieneResena) {
            // Conservar el registro si tiene reseña, solo desmarcar favorito
            libroDao.insertarLibro(existente.copy(esFavorito = false))
        } else {
            libroDao.eliminarLibroPorId(idLibro)
        }
    }

    override suspend fun actualizarResena(
        idLibro: String,
        textoResena: String?,
        rutaFotoResena: String?
    ) {
        val existente = libroDao.obtenerLibroPorId(idLibro)
        if (existente != null) {
            libroDao.insertarLibro(
                existente.copy(
                    textoResena = textoResena,
                    rutaFotoResena = rutaFotoResena ?: existente.rutaFotoResena
                )
            )
        }
    }

    override suspend fun guardarResenaLocal(
        libro: Libro,
        textoResena: String?,
        rutaFotoResena: String?
    ) {
        val existente = libroDao.obtenerLibroPorId(libro.id)
        val entidad = libro.aEntidad().copy(
            esFavorito = existente?.esFavorito ?: libro.esFavorito,
            textoResena = textoResena,
            rutaFotoResena = rutaFotoResena ?: existente?.rutaFotoResena,
            fechaRegistro = existente?.fechaRegistro ?: System.currentTimeMillis()
        )
        libroDao.insertarLibro(entidad)
    }

    override suspend fun esFavorito(idLibro: String): Boolean {
        return libroDao.obtenerLibroPorId(idLibro)?.esFavorito == true
    }

    override suspend fun obtenerLibroLocal(idLibro: String): Libro? {
        return libroDao.obtenerLibroPorId(idLibro)?.aDominio()
    }


    //Consultar a room para saber si un id o libro esta marcado como favorito
    private suspend fun esFavoritoLocal(idLibro: String?): Boolean {
        if (idLibro == null) return false
        return esFavorito(idLibro)
    }
}
