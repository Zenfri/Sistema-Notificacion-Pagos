package com.zenfrig.notificacionz1.encargado

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EncargadoViewModel(private val encargadoDAO: EncargadoDAO) : ViewModel() {
    
    // Estado para la lista de encargados
    private val _encargados = MutableStateFlow<List<Encargado>>(emptyList())
    val encargados: StateFlow<List<Encargado>> = _encargados.asStateFlow()
    
    // Estado para indicar si está cargando
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    init {
        cargarEncargados()
    }
    
    fun cargarEncargados() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _encargados.value = encargadoDAO.listarEncargados()
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // Estado para el resultado de la operación
    private val _operationResult = MutableStateFlow<String?>(null)
    val operationResult: StateFlow<String?> = _operationResult.asStateFlow()
    
    // Función para insertar un nuevo encargado
    fun insertarEncargado(nombre: String, telefono: String, tokenFCM: String) {
        Log.d("NotificacionService", "ViewModel - Iniciando inserción de encargado: $nombre, tel: $telefono")
        viewModelScope.launch {
            _isLoading.value = true
            try {
                Log.d("NotificacionService", "ViewModel - Creando objeto Encargado")
                val nuevoEncargado = Encargado(
                    id = 0, // El ID se asignará automáticamente en la base de datos
                    nombre = nombre,
                    telefono = telefono,
                    tokenFCM = tokenFCM,
                    isActive = true
                )
                
                Log.d("NotificacionService", "ViewModel - Llamando a DAO.insertarEncargado")
                val resultado = encargadoDAO.insertarEncargado(nuevoEncargado)
                Log.d("NotificacionService", "ViewModel - Resultado de inserción: $resultado")
                _operationResult.value = resultado
                
                // Recargar la lista de encargados para reflejar el cambio
                Log.d("NotificacionService", "ViewModel - Recargando lista de encargados")
                cargarEncargados()
            } catch (e: Exception) {
                Log.e("NotificacionService", "ViewModel - Error al insertar encargado: ${e.message}")
                _operationResult.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
                Log.d("NotificacionService", "ViewModel - Proceso de inserción finalizado")
            }
        }
    }
    
    // Limpiar el resultado de la operación
    fun clearOperationResult() {
        _operationResult.value = null
    }
    
    // Función para actualizar un encargado existente
    fun actualizarEncargado(encargado: Encargado) {
        Log.d("NotificacionService", "ViewModel - Iniciando actualización de encargado: ${encargado.nombre}")
        viewModelScope.launch {
            _isLoading.value = true
            try {
                Log.d("NotificacionService", "ViewModel - Llamando a DAO.editarEncargado")
                val resultado = encargadoDAO.editarEncargado(encargado)
                Log.d("NotificacionService", "ViewModel - Resultado de actualización: $resultado")
                _operationResult.value = resultado
                
                // Recargar la lista de encargados para reflejar el cambio
                Log.d("NotificacionService", "ViewModel - Recargando lista de encargados")
                cargarEncargados()
            } catch (e: Exception) {
                Log.e("NotificacionService", "ViewModel - Error al actualizar encargado: ${e.message}")
                _operationResult.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
                Log.d("NotificacionService", "ViewModel - Proceso de actualización finalizado")
            }
        }
    }
    
    // Función para eliminar un encargado
    fun eliminarEncargado(id: Long) {
        Log.d("NotificacionService", "ViewModel - Iniciando eliminación de encargado con ID: $id")
        viewModelScope.launch {
            _isLoading.value = true
            try {
                Log.d("NotificacionService", "ViewModel - Llamando a DAO.eliminarEncargado")
                val resultado = encargadoDAO.eliminarEncargado(id)
                Log.d("NotificacionService", "ViewModel - Resultado de eliminación: $resultado")
                _operationResult.value = resultado
                
                // Recargar la lista de encargados para reflejar el cambio
                Log.d("NotificacionService", "ViewModel - Recargando lista de encargados")
                cargarEncargados()
            } catch (e: Exception) {
                Log.e("NotificacionService", "ViewModel - Error al eliminar encargado: ${e.message}")
                _operationResult.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
                Log.d("NotificacionService", "ViewModel - Proceso de eliminación finalizado")
            }
        }
    }
    
    // Función para activar un encargado
    fun activarEncargado(id: Long) {
        Log.d("NotificacionService", "ViewModel - Iniciando activación de encargado con ID: $id")
        viewModelScope.launch {
            _isLoading.value = true
            try {
                Log.d("NotificacionService", "ViewModel - Llamando a DAO.activarEncargado")
                val resultado = encargadoDAO.activarEncargado(id)
                Log.d("NotificacionService", "ViewModel - Resultado de activación: $resultado")
                _operationResult.value = resultado
                
                // Recargar la lista de encargados para reflejar el cambio
                Log.d("NotificacionService", "ViewModel - Recargando lista de encargados")
                cargarEncargados()
            } catch (e: Exception) {
                Log.e("NotificacionService", "ViewModel - Error al activar encargado: ${e.message}")
                _operationResult.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
                Log.d("NotificacionService", "ViewModel - Proceso de activación finalizado")
            }
        }
    }
    
    // Función para desactivar un encargado
    fun desactivarEncargado(id: Long) {
        Log.d("NotificacionService", "ViewModel - Iniciando desactivación de encargado con ID: $id")
        viewModelScope.launch {
            _isLoading.value = true
            try {
                Log.d("NotificacionService", "ViewModel - Llamando a DAO.desactivarEncargado")
                val resultado = encargadoDAO.desactivarEncargado(id)
                Log.d("NotificacionService", "ViewModel - Resultado de desactivación: $resultado")
                _operationResult.value = resultado
                
                // Recargar la lista de encargados para reflejar el cambio
                Log.d("NotificacionService", "ViewModel - Recargando lista de encargados")
                cargarEncargados()
            } catch (e: Exception) {
                Log.e("NotificacionService", "ViewModel - Error al desactivar encargado: ${e.message}")
                _operationResult.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
                Log.d("NotificacionService", "ViewModel - Proceso de desactivación finalizado")
            }
        }
    }
}
