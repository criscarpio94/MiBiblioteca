package com.example.mibiblioteca

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.mibiblioteca.ui.pantallas.PantallaBienvenida
import com.example.mibiblioteca.ui.theme.MiBibliotecaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MiBibliotecaTheme {
                // Paso 1: mostramos la pantalla de bienvenida.
                //Luego se reemplaza por el NavHost de navegación.
                PantallaBienvenida(
                    onComenzarClick = {
                        Toast.makeText(
                            this,
                            getString(R.string.bienvenida_mensaje_proximo_paso),
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
