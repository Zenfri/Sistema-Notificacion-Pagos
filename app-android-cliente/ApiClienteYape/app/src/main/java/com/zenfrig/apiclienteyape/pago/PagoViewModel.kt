package com.zenfrig.apiclienteyape.pago

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PagoViewModel(private val pagoDAO: PagoDAO): ViewModel(){

    // StateFlow para la lista de pagos
    private val _listaPagos = MutableStateFlow<List<Pago>>(emptyList())
    val listaPagos: StateFlow<List<Pago>> = _listaPagos.asStateFlow()

    // StateFlow para el estado de carga/refresh
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        // Cargar pagos al inicializar el ViewModel
        cargarPagos()
    }

    fun cargarPagos() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                // Simular un pequeño delay para mostrar el indicador de carga
                delay(500)
                val pagos = withContext(Dispatchers.IO) {
                    pagoDAO.listarPagos()
                }
                _listaPagos.value = pagos
            } catch (e: Exception) {
                Log.e("PagoViewModel", "Error al cargar pagos: ${e.message}")
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun insertarPago(pago: Pago) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    pagoDAO.insertarPago(pago)
                }
                // Recargar la lista después de insertar
                cargarPagos()
            } catch (e: Exception) {
                Log.e("PagoViewModel", "Error al insertar pago: ${e.message}")
            }
        }
    }
}