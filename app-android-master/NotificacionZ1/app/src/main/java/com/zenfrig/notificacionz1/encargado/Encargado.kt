package com.zenfrig.notificacionz1.encargado

data class Encargado (
    val id: Long = 0,
    val nombre: String,            // Obligatorio
    val telefono: String = "",     // Opcional, valor por defecto vacío
    val tokenFCM: String,          // Obligatorio
    val isActive: Boolean          // Obligatorio
)