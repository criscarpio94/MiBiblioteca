package com.example.mibiblioteca.datos.local.preferencias

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


//Creacion de DataStore para aplicacion
private val Context.almacenPreferencias: DataStore<Preferences> by preferencesDataStore(
    name = "preferencias_usuario"
)

//Capa para los datos locales para las preferencias de usuario
//Se conectara con el ViewModel quien recibira datos
class PreferenciasUsuario(
    private val contexto: Context
) {

    companion object {
        //Clave para persistencia si se activa modo oscuro
        private val CLAVE_MODO_OSCURO = booleanPreferencesKey("modo_oscuro")
    }

    //Estado actual de modo
    val modoOscuro: Flow<Boolean> = contexto.almacenPreferencias.data
        .map { preferencias ->
            preferencias[CLAVE_MODO_OSCURO] ?: false
        }

    //Funcion para guardar la preferencia del modo oscuro
    suspend fun guardarModoOscuro(activado: Boolean) {
        contexto.almacenPreferencias.edit { preferencias ->
            preferencias[CLAVE_MODO_OSCURO] = activado
        }
    }
}
