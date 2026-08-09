package com.example.mibiblioteca.ui.pantallas

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mibiblioteca.R
import com.example.mibiblioteca.ui.vistamodelo.AjustesViewModel


//Pantalla de ajustes de la aplicacion
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAjustes(
    ajustesViewModel: AjustesViewModel,
    modifier: Modifier = Modifier
) {
    val modoOscuro by ajustesViewModel.modoOscuro.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.titulo_ajustes)) })
        }
    ) { rellenoInterno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(rellenoInterno)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = stringResource(R.string.ajustes_modo_oscuro),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )
                Switch(
                    checked = modoOscuro,
                    onCheckedChange = ajustesViewModel::cambiarModoOscuro
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            Text(
                text = stringResource(R.string.ajustes_info_app),
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
