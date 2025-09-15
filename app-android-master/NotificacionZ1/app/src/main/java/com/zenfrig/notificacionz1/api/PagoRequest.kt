package com.zenfrig.notificacionz1.api

import com.zenfrig.notificacionz1.pago.Pago

//Contiene el pago a enviar y la lista de los tokens de los encargados activos
data class PagoRequest(
    val pago: Pago,
    val tokensEncargadosActivos: List<String>
)