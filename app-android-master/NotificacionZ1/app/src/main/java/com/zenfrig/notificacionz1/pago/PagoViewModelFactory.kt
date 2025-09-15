package com.zenfrig.notificacionz1.pago

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class PagoViewModelFactory(private val pagoDAO: PagoDAO): ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        //Verifica si un objeto PagoViewModel puede ser asignado a una variable de tipo modelClass
        if(modelClass.isAssignableFrom(PagoViewModel::class.java)){
            @Suppress("UNCHECKED_CAST")
            return PagoViewModel(pagoDAO) as T //Inyecta pagoDAO al PagoViewModel
        }
        throw IllegalArgumentException("Clase de ViewModel desconocida")
    }
}