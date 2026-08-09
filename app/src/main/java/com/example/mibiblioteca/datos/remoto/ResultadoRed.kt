package com.example.mibiblioteca.datos.remoto


//Controlar estados de una peticion, se usa sealed class para conexion con el ViewModel
sealed class ResultadoRed<out T> {

   //Estado inicial mientras Retrofit espera la respuesta del servidor
    data object Carga : ResultadoRed<Nothing>()


    //Peticion con datos validos
    data class Exito<T>(val datos: T) : ResultadoRed<T>()


    //Error en caso de no haber una respuesa exitosa
    data class Error(
        val mensaje: String,
        val causa: Throwable? = null
    ) : ResultadoRed<Nothing>()
}

//Ejecucion de retrofit suspend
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
