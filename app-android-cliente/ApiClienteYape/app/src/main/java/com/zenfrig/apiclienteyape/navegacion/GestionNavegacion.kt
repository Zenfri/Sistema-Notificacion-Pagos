package com.zenfrig.notificacionz1.navegacion

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.zenfrig.apiclienteyape.pantallas.PantallaInicio
import com.zenfrig.apiclienteyape.pantallas.PantallaPago
import com.zenfrig.apiclienteyape.pantallas.PantallaToken


@Composable
fun GestionNavegacion(){
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Pantalla.Inicio.route){
        composable(route = Pantalla.Inicio.route) {
            PantallaInicio(
                navegarAPago = { navController.navigate(Pantalla.Pago.route) },
                navegarAToken = { navController.navigate(Pantalla.Token.route) }
            )
        }
        composable(route = Pantalla.Pago.route) {
            PantallaPago(
                navegarAtras = {
                    // popBackStack() permite regresar sin agregar nueva entrada
                    navController.popBackStack()
                }
            )
        }
        composable(route = Pantalla.Token.route) {
            PantallaToken(
                navegarAtras = {
                    // popBackStack() permite regresar sin agregar nueva entrada
                    navController.popBackStack()
                }
            )
        }

    }
}