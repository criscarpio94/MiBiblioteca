package com.example.mibiblioteca

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mibiblioteca.ui.navegacion.GrafoNavegacion
import com.example.mibiblioteca.ui.theme.MiBibliotecaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val contenedor = (application as MiBibliotecaApplication).contenedor

        setContent {
            // Modo oscuro reactivo desde DataStore; afecta a todo el árbol Compose
            val modoOscuro by contenedor.preferenciasUsuario.modoOscuro
                .collectAsStateWithLifecycle(initialValue = false)

            MiBibliotecaTheme(darkTheme = modoOscuro) {
                GrafoNavegacion(contenedor = contenedor)
            }
        }
    }
}
