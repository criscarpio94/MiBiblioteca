package com.example.mibiblioteca.ui.componentes

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.mibiblioteca.R
import com.example.mibiblioteca.ui.navegacion.DestinosNavegacion


//Barra inferior para navegar entre pantallas
@Composable
fun BarraNavegacionInferior(
    rutaActual: String,
    onNavegar: (String) -> Unit
) {
    val items = listOf(
        Triple(DestinosNavegacion.BUSQUEDA, Icons.Default.Search, R.string.nav_busqueda),
        Triple(DestinosNavegacion.FAVORITOS, Icons.Default.Favorite, R.string.nav_favoritos),
        Triple(DestinosNavegacion.AJUSTES, Icons.Default.Settings, R.string.nav_ajustes)
    )

    NavigationBar {
        items.forEach { (ruta, icono, etiquetaResId) ->
            NavigationBarItem(
                selected = rutaActual == ruta,
                onClick = { onNavegar(ruta) },
                icon = { Icon(icono, contentDescription = null) },
                label = { Text(stringResource(etiquetaResId)) }
            )
        }
    }
}
