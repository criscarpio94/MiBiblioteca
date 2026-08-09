package com.example.mibiblioteca.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mibiblioteca.R
import com.example.mibiblioteca.ui.componentes.TarjetaLibro
import com.example.mibiblioteca.ui.vistamodelo.BuscadorViewModel
import com.example.mibiblioteca.ui.vistamodelo.EstadoBusqueda


//Pantalla de busqueda de libros con api de google books
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaBusqueda(
    buscadorViewModel: BuscadorViewModel,
    onLibroClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val consulta by buscadorViewModel.consulta.collectAsStateWithLifecycle()
    val estadoBusqueda by buscadorViewModel.estadoBusqueda.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.titulo_busqueda)) })
        }
    ) { rellenoInterno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(rellenoInterno)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = consulta,
                onValueChange = buscadorViewModel::actualizarConsulta,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.hint_busqueda)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { buscadorViewModel.buscarLibros() }),
                trailingIcon = {
                    IconButton(onClick = buscadorViewModel::buscarLibros) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = stringResource(R.string.desc_buscar)
                        )
                    }
                }
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 16.dp)
            ) {
                when (val estado = estadoBusqueda) {
                    is EstadoBusqueda.Inicial -> {
                        Text(
                            text = stringResource(R.string.mensaje_busqueda_inicial),
                            modifier = Modifier.align(Alignment.Center),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    is EstadoBusqueda.Cargando -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                    is EstadoBusqueda.Error -> {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = estado.mensaje,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.error
                            )
                            OutlinedButton(
                                onClick = buscadorViewModel::cargarLibrosSugeridos,
                                modifier = Modifier.padding(top = 16.dp)
                            ) {
                                Text(stringResource(R.string.boton_reintentar))
                            }
                        }
                    }
                    is EstadoBusqueda.Exito -> {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Text(
                                    text = if (estado.esResultadoDeBusqueda) {
                                        stringResource(
                                            R.string.subtitulo_resultados,
                                            estado.consultaMostrada ?: ""
                                        )
                                    } else {
                                        stringResource(R.string.subtitulo_libros_sugeridos)
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                            items(estado.libros, key = { it.id }) { libro ->
                                TarjetaLibro(
                                    libro = libro,
                                    onClick = { onLibroClick(libro.id) },
                                    onFavoritoClick = { buscadorViewModel.alternarFavorito(libro) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
