package com.example.mibiblioteca.datos.local.camara

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File


//Funciones para crear archivos temporales llamadas uris, para la camara
object GestorArchivosCamara {

    private const val CARPETA_FOTOS = "fotos_resenas"


    //Para crear un archivo jpg y retornar una uri para la camara
    fun crearUriParaFoto(contexto: Context): ParUriFoto {
        val directorio = File(contexto.filesDir, CARPETA_FOTOS).apply {
            if (!exists()) mkdirs()
        }
        val archivo = File(directorio, "resena_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            contexto,
            "${contexto.packageName}.proveedorarchivos",
            archivo
        )
        return ParUriFoto(uri = uri, rutaAbsoluta = archivo.absolutePath)
    }
}


//Uri para la camara y ruta en el almacenamiento local
data class ParUriFoto(
    val uri: Uri,
    val rutaAbsoluta: String
)
