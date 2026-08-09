package com.example.mibiblioteca.datos.remoto

import com.example.mibiblioteca.dominio.modelo.ResultadoRed


//Para evitar repetir el manejo de excepciones en el repositorio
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
        ResultadoRed.Error(
            mensaje = "Error del servidor (${e.code()}). Intenta más tarde.",
            causa = e
        )
    } catch (e: Exception) {
        ResultadoRed.Error(
            mensaje = "Ocurrió un error inesperado: ${e.localizedMessage ?: "desconocido"}",
            causa = e
        )
    }
}
