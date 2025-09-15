package com.zenfrig.apiclienteyape

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.zenfrig.apiclienteyape.notificaciones.GestorNotificaciones
import com.zenfrig.apiclienteyape.pago.PagoDAO
import com.zenfrig.apiclienteyape.ui.theme.ApiClienteYapeTheme
import com.zenfrig.notificacionz1.navegacion.GestionNavegacion

class MainActivity : ComponentActivity() {

    private lateinit var gestorNotificaciones: GestorNotificaciones

    // Launcher moderno para permisos
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Log.d("Permisos", "Permiso de notificaciones concedido")
            // Inicializar el gestor de notificaciones
            gestorNotificaciones = GestorNotificaciones(this)
            // Opcional: mostrar una notificación de prueba
            mostrarNotificacionPrueba()
        } else {
            Log.d("Permisos", "Permiso de notificaciones denegado")
            // Aquí puedes mostrar un mensaje al usuario
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Pedir permiso de notificaciones
        solicitarPermisoNotificaciones()

        // Verificar pagos antiguos para limpiar  al iniciar la app
        verificarPagosAntiguos()

        enableEdgeToEdge()
        setContent {
            ApiClienteYapeTheme {
                Column {
                    GestionNavegacion()

                    // Botón de prueba para notificaciones (opcional)
                    if (::gestorNotificaciones.isInitialized) {
                        TestNotificationButton()
                    }
                }
            }
        }
    }


    //Verificar si existen pagos antiguos
    private fun verificarPagosAntiguos() {
        // Obtener instancia del PagoDAO
        val pagoDAO = PagoDAO(this)

        // Verificar si existen pagos de 8 días o más y eliminarlos
        if (pagoDAO.existenPagosAntiguos()) {
            val pagosEliminados = pagoDAO.eliminarPagosAntiguos()
            Log.d("LimpiezaAutomatica", "Se eliminaron $pagosEliminados pagos antiguos (8 días o más)")

            // Opcional: mostrar notificación de limpieza
            /*
            if (::gestorNotificaciones.isInitialized && pagosEliminados > 0) {
                gestorNotificaciones.mostrarNotificacion(
                    titulo = "Limpieza Automática",
                    mensaje = "Se eliminaron $pagosEliminados pagos antiguos (8+ días)"
                )
            }*/
        }
    }

    @Composable
    private fun TestNotificationButton() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = {
                    gestorNotificaciones.mostrarNotificacion(
                        titulo = "Prueba Yape",
                        mensaje = "Esta es una notificación de prueba desde tu app Yape"
                    )
                }
            ) {
                Text("Enviar Notificación Simple")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    gestorNotificaciones.mostrarNotificacionConAcciones(
                        titulo = "Yape - Pago Recibido",
                        mensaje = "Has recibido S/ 50.00 de Juan Pérez"
                    )
                }
            ) {
                Text("Enviar Notificación con Acción")
            }
        }
    }

    private fun solicitarPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    // Permiso ya concedido
                    Log.d("Permisos", "Permiso de notificaciones ya concedido")
                    gestorNotificaciones = GestorNotificaciones(this)
                }
                else -> {
                    // Solicitar permiso usando el launcher moderno
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            // Para versiones anteriores a Android 13, no se necesita permiso
            Log.d("Permisos", "No se requiere permiso de notificaciones para esta versión de Android")
            gestorNotificaciones = GestorNotificaciones(this)
        }
    }

    private fun mostrarNotificacionPrueba() {
        gestorNotificaciones.mostrarNotificacion(
            titulo = "¡Permisos Concedidos!",
            mensaje = "Ya puedes recibir notificaciones de Yape"
        )
    }

    // Método público para usar desde otras partes de la app
    fun enviarNotificacion(titulo: String, mensaje: String) {
        if (::gestorNotificaciones.isInitialized) {
            gestorNotificaciones.mostrarNotificacion(titulo, mensaje)
        }
    }
}