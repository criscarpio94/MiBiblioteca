package com.example.mibiblioteca.ui.navegacion

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mibiblioteca.datos.ContenedorDependencias
import com.example.mibiblioteca.ui.componentes.BarraNavegacionInferior
import com.example.mibiblioteca.ui.pantallas.PantallaAjustes
import com.example.mibiblioteca.ui.pantallas.PantallaBienvenida
import com.example.mibiblioteca.ui.pantallas.PantallaBusqueda
import com.example.mibiblioteca.ui.pantallas.PantallaDetalle
import com.example.mibiblioteca.ui.pantallas.PantallaFavoritos
import com.example.mibiblioteca.ui.vistamodelo.AjustesViewModel
import com.example.mibiblioteca.ui.vistamodelo.BuscadorViewModel
import com.example.mibiblioteca.ui.vistamodelo.DetalleViewModel
import com.example.mibiblioteca.ui.vistamodelo.FactoriaDetalleViewModel
import com.example.mibiblioteca.ui.vistamodelo.FactoriaViewModel
import com.example.mibiblioteca.ui.vistamodelo.FavoritosViewModel


//Navegacion principal de la app
@Composable
fun GrafoNavegacion(
    contenedor: ContenedorDependencias,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val factoriaViewModel = FactoriaViewModel(contenedor)

    val entradaPila by navController.currentBackStackEntryAsState()
    val rutaActual = entradaPila?.destination?.route ?: DestinosNavegacion.BIENVENIDA

    val mostrarBarraInferior = rutaActual in listOf(
        DestinosNavegacion.BUSQUEDA,
        DestinosNavegacion.FAVORITOS,
        DestinosNavegacion.AJUSTES
    )

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (mostrarBarraInferior) {
                BarraNavegacionInferior(
                    rutaActual = rutaActual,
                    onNavegar = { destino ->
                        navController.navigate(destino) {
                            // Búsqueda actúa como raíz tras salir de Bienvenida
                            popUpTo(DestinosNavegacion.BUSQUEDA) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { rellenoInterno ->
        NavHost(
            navController = navController,
            startDestination = DestinosNavegacion.BIENVENIDA,
            modifier = Modifier.padding(rellenoInterno)
        ) {
            composable(DestinosNavegacion.BIENVENIDA) {
                PantallaBienvenida(
                    onComenzarClick = {
                        navController.navigate(DestinosNavegacion.BUSQUEDA) {
                            popUpTo(DestinosNavegacion.BIENVENIDA) { inclusive = true }
                        }
                    }
                )
            }

            composable(DestinosNavegacion.BUSQUEDA) {
                val buscadorViewModel: BuscadorViewModel = viewModel(factory = factoriaViewModel)
                PantallaBusqueda(
                    buscadorViewModel = buscadorViewModel,
                    onLibroClick = { idLibro ->
                        navController.navigate(DestinosNavegacion.rutaDetalle(idLibro))
                    }
                )
            }

            composable(DestinosNavegacion.FAVORITOS) {
                val favoritosViewModel: FavoritosViewModel = viewModel(factory = factoriaViewModel)
                PantallaFavoritos(
                    favoritosViewModel = favoritosViewModel,
                    onLibroClick = { idLibro ->
                        navController.navigate(DestinosNavegacion.rutaDetalle(idLibro))
                    }
                )
            }

            composable(DestinosNavegacion.AJUSTES) {
                val ajustesViewModel: AjustesViewModel = viewModel(factory = factoriaViewModel)
                PantallaAjustes(ajustesViewModel = ajustesViewModel)
            }

            composable(
                route = DestinosNavegacion.DETALLE,
                arguments = listOf(
                    navArgument(DestinosNavegacion.ARG_ID_LIBRO) {
                        type = NavType.StringType
                    }
                )
            ) { entrada ->
                val idLibro = entrada.arguments?.getString(DestinosNavegacion.ARG_ID_LIBRO)
                    ?: return@composable

                val detalleViewModel: DetalleViewModel = viewModel(
                    factory = FactoriaDetalleViewModel(contenedor, idLibro)
                )
                PantallaDetalle(
                    detalleViewModel = detalleViewModel,
                    onVolverAtras = { navController.popBackStack() }
                )
            }
        }
    }
}
