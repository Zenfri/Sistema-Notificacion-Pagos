package com.zenfrig.notificacionz1.navegacion

import kotlinx.serialization.Serializable

sealed class Pantalla(val route: String) {
    object Inicio : Pantalla("inicio")
    object Pago : Pantalla("pago")
    object Token : Pantalla("token")
}

