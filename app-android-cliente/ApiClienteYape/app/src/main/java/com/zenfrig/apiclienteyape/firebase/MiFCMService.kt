package com.zenfrig.apiclienteyape.firebase

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.zenfrig.apiclienteyape.notificaciones.GestorNotificaciones
import com.zenfrig.apiclienteyape.pago.Pago
import com.zenfrig.apiclienteyape.pago.PagoDAO
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MiFCMService: FirebaseMessagingService() {
    //Se ejecutará cuando se genera un token por primera vez y cuando el token cambie
    override fun onNewToken(token: String) {
        Log.d("NotificacionService", "MiFCMService | onMessageReceived fue llamado")
        Log.d("NotificacionService", "MiFCMService | Nuevo token: $token")
        super.onNewToken(token)
    }

    //CONSOLA FIREBASE TIPOS:
    //1.Notification Messages
    //2.Solo Data Messages

    //CASOS
    //Caso 1: Esta función se ejecutara cuando es de tipo 1 y la app está en primer plano (Firebase lanza y muestra la notificacion en la bandeja directamente)
    //Caso 2: Esta función se ejecutara siempre (auque este en primer o en seundo plano)
    override fun onMessageReceived(message: RemoteMessage) {
        Log.d("NotificacionService", "MiFCMService | onMessageReceived fue llamado")
        Log.d("NotificacionService", "MiFCMService | Titulo: ${message.notification?.title}")
        Log.d("NotificacionService", "MiFCMService | Cuerpo: ${message.notification?.body}")

        // Extraer datos del mensaje FCM y crear el pago
        val datosExtras = message.data
        if (datosExtras.isNotEmpty()) {
            try {
                val pago = Pago(
                    id = datosExtras["id"]?.toLongOrNull() ?: 0L,
                    entidad = datosExtras["entidad"] ?: "",
                    nombre = datosExtras["nombre"] ?: "",
                    monto = datosExtras["monto"] ?: "",
                    tiempo = datosExtras["tiempo"] ?: "",
                    codigo = datosExtras["codigo"] ?: ""
                )
                // Mostrar notificación usando tu GestorNotificaciones existente
                val gestorNotificaciones = GestorNotificaciones(this)

                // OPCIÓN 1: Usar ID automático único
                gestorNotificaciones.mostrarNotificacion(
                    titulo = datosExtras["title"] ?: "Pago Recibido",
                    mensaje = datosExtras["body"] ?: "Nuevo pago de ${pago.entidad}: S/${pago.monto}"
                )

                // Registrar el pago en la base de datos
                val pagoDAO = PagoDAO(this)
                val resultado = pagoDAO.insertarPago(pago)
                Log.d("NotificacionService", "Resultado inserción: $resultado")




            } catch (e: Exception) {
                Log.e("NotificacionService", "Error al procesar el pago: ${e.message}")
            }
        }

        super.onMessageReceived(message)
    }
    //NOTA:
    //La notificacion se muestra cuando la app no está en primer plano


/*
    private fun actualizarTokenEnServidor(token: String) {
        // Enviar el token al servidor Railway
        CoroutineScope(Dispatchers.IO).launch {
            try {
                apiService.actualizarToken(
                    TokenUpdate(
                        token = token,
                        tipo = "master" // Identificar que es el dispositivo master
                    )
                )
            } catch (e: Exception) {
                Log.e("NotificacionService", "Error actualizando token", e)
            }
        }
    }*/

    //METODO PARA ENVIAR TOKEN AL SERVIDOR
}