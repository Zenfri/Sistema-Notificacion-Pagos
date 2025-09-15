package com.zenfrig.notificacionz1.pago

import android.content.Context
import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zenfrig.notificacionz1.api.RetrofitClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

class PagoViewModel(private val pagoDAO: PagoDAO): ViewModel() {

    private val _listaPagos = MutableStateFlow<List<Pago>>(emptyList())
    val listaPagos: StateFlow<List<Pago>> = _listaPagos.asStateFlow()

    //Controlar el estado del Refresh
    private val _isRefreshing = MutableStateFlow(false) //al comienzo no se está actualizando
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    // Estado para el resultado de las operaciones
    private val _operationResult = MutableStateFlow<String?>(null)
    val operationResult: StateFlow<String?> = _operationResult.asStateFlow()

    init { //Se ejecuta cuando el VM se crea
        cargarPagos()
    }

    fun cargarPagos(){
        viewModelScope.launch {
            _isRefreshing.value = true //Indicar que la actualización ha comenzado
            try {
                _listaPagos.value = pagoDAO.listarPagos() //Intenta obtener los pagos de la DB
            } catch (e: Exception) {
                Log.e("PagoViewModel", "Error al cargar pagos: ${e.message}", e)
            }
            finally {
                delay(1.seconds) //Garantiza que la animación se vea por lo menos 1 segundo
                _isRefreshing.value = false //Indicar que la actualización ha terminado (la animaciónd esaparece)
            }
        }
    }
    /*
    fun enviarPago(pago: Pago) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.enviarPago(pago)
                if (response.isSuccessful) {
                    _operationResult.value = "Pago enviado exitosamente"
                } else {
                    _operationResult.value = "Error al enviar el pago: ${response.code()}"
                }
            } catch (e: Exception) {
                _operationResult.value = "Error al enviar el pago: ${e.message}"
                Log.e("PagoViewModel", "Error al enviar pago: ${e.message}", e)
            }
        }
    }*/

    fun clearOperationResult() {
        _operationResult.value = null
    }
}