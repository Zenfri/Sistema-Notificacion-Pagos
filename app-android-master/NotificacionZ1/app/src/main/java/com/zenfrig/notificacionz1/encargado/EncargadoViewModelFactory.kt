package com.zenfrig.notificacionz1.encargado

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class EncargadoViewModelFactory(private val encargadoDAO: EncargadoDAO) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EncargadoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EncargadoViewModel(encargadoDAO) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
