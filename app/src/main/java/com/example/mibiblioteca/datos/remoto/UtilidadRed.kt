package com.example.mibiblioteca.datos.remoto

import com.example.mibiblioteca.dominio.modelo.ResultadoRed


//Para solicitar peticions retrofi con manejo de errores en la red
suspend fun <T> ejecutarPeticionRed(bloque: suspend () -> T): ResultadoRed<T> {
    return try {
        ResultadoRed.Exito(bloque())
    } catch (e: java.net.UnknownHostException) {
        ResultadoRed.Error(
            mensaje = "Sin conexión a internet. Verifica tu red e intenta de nuevo.",
            causa = e
        )
    } catch (e: java.net.SocketTimeoutException) {
        ResultadoRed.Error(
            mensaje = "La solicitud tardó demasiado. Intenta de nuevo.",
            causa = e
        )
    } catch (e: retrofit2.HttpException) {
        val mensaje = when (e.code()) {
            429 -> "Google Books limitó las peticiones (429). Espera unos segundos e intenta de nuevo. " +
                "Si persiste, añade GOOGLE_BOOKS_API_KEY en local.properties (clave gratis en Google Cloud)."
            403 -> "Acceso denegado a la API (403). Verifica tu API Key en local.properties."
            400 -> "Búsqueda no válida. Prueba con otro término."
            else -> "Error del servidor (${e.code()}). Intenta más tarde."
        }
        ResultadoRed.Error(mensaje = mensaje, causa = e)
    } catch (e: Exception) {
        ResultadoRed.Error(
            mensaje = "Ocurrió un error inesperado: ${e.localizedMessage ?: "desconocido"}",
            causa = e
        )
    }
}
