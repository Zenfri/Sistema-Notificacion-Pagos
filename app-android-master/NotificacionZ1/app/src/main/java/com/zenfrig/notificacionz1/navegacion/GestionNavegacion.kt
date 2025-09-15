package com.zenfrig.notificacionz1.navegacion

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.zenfrig.notificacionz1.pantallas.PantallaInciio
import com.zenfrig.notificacionz1.pantallas.PantallaPago
import com.zenfrig.notificacionz1.pantallas.PantallaScanQR
import com.zenfrig.notificacionz1.pantallas.PantallaEncargado

@Composable
fun GestionNavegacion(){
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Pantalla.Inicio.route){
        composable(route = Pantalla.Inicio.route) {
            PantallaInciio(
                navegarAPago = { navController.navigate(Pantalla.Pago.route) },
                navegarAEncargados = { navController.navigate(Pantalla.Encargado.route) }
            )
        }
        composable(route = Pantalla.Pago.route) {
            PantallaPago(
                /*navegarAtras = {
                    navController.navigate(Pantalla.Inicio.route) {
                        popUpTo(Pantalla.Inicio.route) {
                            inclusive = false
                        }
                    }
                }*/
                navegarAtras = {
                    // ✅ Usa popBackStack() en lugar de navigate()
                    navController.popBackStack()
                }
            )
        }
        composable(route = Pantalla.Encargado.route) {
            PantallaEncargado(
                navegarAtras = {
                    // ✅ Usa popBackStack() en lugar de navigate()
                    navController.popBackStack()
                },
                /*navegarAtras = {
                    navController.navigate(Pantalla.Inicio.route) {
                        popUpTo(Pantalla.Inicio.route) {
                            inclusive = false
                        }
                    }
                },*/
                navegarAScanQR = { nombre, telefono ->
                    navController.navigate("${Pantalla.ScanQR.route}/$nombre/$telefono")
                }
            )
        }

        composable(
            route = "${Pantalla.ScanQR.route}/{nombre}/{telefono}",
            arguments = listOf(
                navArgument("nombre") { type = NavType.StringType },
                navArgument("telefono") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val nombre = backStackEntry.arguments?.getString("nombre") ?: ""
            val telefono = backStackEntry.arguments?.getString("telefono") ?: ""
            PantallaScanQR(
                navegarAtras = {
                    // ✅ Usa popBackStack() para regresar a la pantalla anterior
                    navController.popBackStack()
                },
                /*
                navegarAtras = {
                    navController.navigate(Pantalla.Encargado.route) {
                        popUpTo(Pantalla.Encargado.route) {
                            inclusive = false
                        }
                    }
                },*/
                /*navegarAX = {
                    // ✅ Si quieres ir específicamente a Encargado y limpiar el stack:
                    navController.popBackStack(
                        route = Pantalla.Encargado.route,
                        inclusive = false
                    )
                },*/
                navegarAX = {
                    navController.navigate(Pantalla.Encargado.route) {
                        popUpTo(Pantalla.Encargado.route) {
                            inclusive = true
                        }
                    }
                },
                nombreEncargado = nombre,
                telefonoEncargado = telefono
            )
        }
    }
}