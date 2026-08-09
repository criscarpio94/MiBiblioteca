package com.example.mibiblioteca.ui.componentes

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.mibiblioteca.R
import com.example.mibiblioteca.datos.local.camara.GestorArchivosCamara
import com.example.mibiblioteca.ui.vistamodelo.DetalleViewModel
import java.io.File


//Apartado para la reseña local con fotografia tomada desde la camara
@Composable
fun SeccionResenaConCamara(
    detalleViewModel: DetalleViewModel,
    textoResena: String,
    rutaFotoResena: String?,
    modifier: Modifier = Modifier
) {
    val contexto = LocalContext.current
    var rutaFotoPendiente by remember { mutableStateOf<String?>(null) }
    var mostrarDialogoPermiso by remember { mutableStateOf(false) }
    var mostrarDialogoRacional by remember { mutableStateOf(false) }

    val mensajePermiso by detalleViewModel.mensajePermisoCamara.collectAsStateWithLifecycle()

    //Estado para la cámara y guardar la foto en el URI preparado
    val lanzadorCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { exito ->
        if (exito && rutaFotoPendiente != null) {
            detalleViewModel.adjuntarFotoCapturada(rutaFotoPendiente!!)
        }
        rutaFotoPendiente = null
    }

    //Funcion para solicitar permiso CAMERA en runtime (Android 6+)
    val lanzadorPermiso = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            val parFoto = GestorArchivosCamara.crearUriParaFoto(contexto)
            rutaFotoPendiente = parFoto.rutaAbsoluta
            lanzadorCamara.launch(parFoto.uri)
        } else {
            detalleViewModel.mostrarMensajePermisoDenegado(
                contexto.getString(R.string.error_permiso_camara_denegado)
            )
            mostrarDialogoPermiso = true
        }
    }

    fun iniciarCapturaFoto() {
        when {
            ContextCompat.checkSelfPermission(
                contexto,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                val parFoto = GestorArchivosCamara.crearUriParaFoto(contexto)
                rutaFotoPendiente = parFoto.rutaAbsoluta
                lanzadorCamara.launch(parFoto.uri)
            }
            else -> {
                val actividad = contexto as? ComponentActivity
                if (actividad?.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) == true) {
                    mostrarDialogoRacional = true
                } else {
                    lanzadorPermiso.launch(Manifest.permission.CAMERA)
                }
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.titulo_seccion_resena),
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = textoResena,
            onValueChange = detalleViewModel::actualizarTextoResena,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.hint_resena)) },
            minLines = 3,
            maxLines = 6
        )

        Spacer(modifier = Modifier.height(12.dp))

        FilledTonalButton(
            onClick = { iniciarCapturaFoto() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = stringResource(R.string.desc_tomar_foto)
            )
            Text(
                text = stringResource(R.string.boton_tomar_foto),
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        if (!rutaFotoResena.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.label_foto_resena),
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(modifier = Modifier.height(4.dp))
            AsyncImage(
                model = File(rutaFotoResena),
                contentDescription = stringResource(R.string.desc_foto_resena),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = detalleViewModel::guardarResena,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Save,
                contentDescription = null
            )
            Text(
                text = stringResource(R.string.boton_guardar_resena),
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }

    if (mostrarDialogoRacional) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoRacional = false },
            title = { Text(stringResource(R.string.titulo_permiso_camara)) },
            text = { Text(stringResource(R.string.mensaje_permiso_camara_racional)) },
            confirmButton = {
                TextButton(onClick = {
                    mostrarDialogoRacional = false
                    lanzadorPermiso.launch(Manifest.permission.CAMERA)
                }) {
                    Text(stringResource(R.string.boton_conceder_permiso))
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoRacional = false }) {
                    Text(stringResource(R.string.boton_cancelar))
                }
            }
        )
    }

    if (mostrarDialogoPermiso || mensajePermiso != null) {
        AlertDialog(
            onDismissRequest = {
                mostrarDialogoPermiso = false
                detalleViewModel.limpiarMensajePermisoCamara()
            },
            title = { Text(stringResource(R.string.titulo_permiso_denegado)) },
            text = {
                Text(mensajePermiso ?: stringResource(R.string.error_permiso_camara_denegado))
            },
            confirmButton = {
                TextButton(onClick = {
                    mostrarDialogoPermiso = false
                    detalleViewModel.limpiarMensajePermisoCamara()
                }) {
                    Text(stringResource(R.string.boton_entendido))
                }
            }
        )
    }
}
