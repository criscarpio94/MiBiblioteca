package com.example.mibiblioteca.ui.pantallas

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.example.mibiblioteca.R
import com.example.mibiblioteca.ui.vistamodelo.DetalleViewModel
import com.example.mibiblioteca.ui.vistamodelo.EstadoDetalle


//Pantalla para detalle de un libro
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetalle(
    detalleViewModel: DetalleViewModel,
    onVolverAtras: () -> Unit,
    modifier: Modifier = Modifier
) {
    val estadoDetalle by detalleViewModel.estadoDetalle.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.titulo_detalle)) },
                navigationIcon = {
                    IconButton(onClick = onVolverAtras) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.desc_volver)
                        )
                    }
                }
            )
        }
    ) { rellenoInterno ->
        when (val estado = estadoDetalle) {
            is EstadoDetalle.Cargando -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(rellenoInterno),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is EstadoDetalle.Error -> {
                Text(
                    text = estado.mensaje,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(rellenoInterno)
                        .padding(24.dp),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.error
                )
            }
            is EstadoDetalle.Exito -> {
                val libro = estado.libro
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(rellenoInterno)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SubcomposeAsyncImage(
                        model = libro.urlPortada,
                        contentDescription = libro.titulo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp),
                        contentScale = ContentScale.Fit,
                        error = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(280.dp)
                                    .padding(64.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        success = { SubcomposeAsyncImageContent() }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = libro.titulo,
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = libro.autores,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    FilledTonalButton(onClick = detalleViewModel::alternarFavorito) {
                        Icon(
                            imageVector = if (libro.esFavorito) {
                                Icons.Filled.Favorite
                            } else {
                                Icons.Outlined.FavoriteBorder
                            },
                            contentDescription = null
                        )
                        Text(
                            text = if (libro.esFavorito) {
                                stringResource(R.string.quitar_favorito)
                            } else {
                                stringResource(R.string.agregar_favorito)
                            },
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    if (libro.descripcion.isNotBlank()) {
                        Text(
                            text = stringResource(R.string.label_descripcion),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = libro.descripcion,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    if (!libro.textoResena.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = stringResource(R.string.label_resena),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = libro.textoResena,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}
