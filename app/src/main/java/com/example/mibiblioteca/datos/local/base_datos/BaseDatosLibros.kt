package com.example.mibiblioteca.datos.local.base_datos

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.mibiblioteca.datos.local.dao.LibroDao
import com.example.mibiblioteca.datos.local.entidades.LibroEntidad

//Base de datos Room de la aplicacion
@Database(
    entities = [LibroEntidad::class],
    version = 1,
    exportSchema = false
)
abstract class BaseDatosLibros : RoomDatabase() {

    abstract fun libroDao(): LibroDao

    companion object {
        private const val NOMBRE_BASE_DATOS = "mi_biblioteca.db"

        @Volatile
        private var instancia: BaseDatosLibros? = null


        //Funcion para instanciar a la base de datos
        fun obtenerInstancia(contexto: Context): BaseDatosLibros {
            return instancia ?: synchronized(this) {
                instancia ?: construirBaseDatos(contexto.applicationContext).also {
                    instancia = it
                }
            }
        }

        private fun construirBaseDatos(contexto: Context): BaseDatosLibros {
            return Room.databaseBuilder(
                contexto,
                BaseDatosLibros::class.java,
                NOMBRE_BASE_DATOS
            )
                // Solo para desarrollo; en producción usaríamos migraciones explícitas.
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
        }
    }
}
