package com.example.mibiblioteca.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mibiblioteca.R
import com.example.mibiblioteca.ui.componentes.TarjetaLibro
import com.example.mibiblioteca.ui.vistamodelo.FavoritosViewModel


//Pantalla para libros favoritos que estan en room, de manera local
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaFavoritos(
    favoritosViewModel: FavoritosViewModel,
    onLibroClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val favoritos by favoritosViewModel.favoritos.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.titulo_favoritos)) })
        }
    ) { rellenoInterno ->
        if (favoritos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(rellenoInterno),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.mensaje_sin_favoritos),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(32.dp)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(rellenoInterno)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favoritos, key = { it.id }) { libro ->
                    TarjetaLibro(
                        libro = libro,
                        onClick = { onLibroClick(libro.id) },
                        onFavoritoClick = { favoritosViewModel.eliminarFavorito(libro) }
                    )
                }
            }
        }
    }
}
