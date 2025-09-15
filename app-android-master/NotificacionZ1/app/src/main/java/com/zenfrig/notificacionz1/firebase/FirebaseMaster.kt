package com.zenfrig.notificacionz1.firebase

import android.util.Log
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.ktx.functions
import com.google.firebase.ktx.Firebase
import com.zenfrig.notificacionz1.api.PagoRequest
import kotlinx.coroutines.tasks.await

object FirebaseMaster {

    private val functions: FirebaseFunctions by lazy {
        Firebase.functions
    }

    suspend fun enviarPago(pagoRequest: PagoRequest): FirebaseResult {
        return try {
            Log.d("NotificacionService", "FirebaseMaster - Enviando pago a Firebase Function...")

            // Convertir PagoRequest a Map para Firebase Functions
            val data = mapOf(
                "pago" to mapOf(
                    "id" to pagoRequest.pago.id,
                    "entidad" to pagoRequest.pago.entidad,
                    "nombre" to pagoRequest.pago.nombre,
                    "monto" to pagoRequest.pago.monto,
                    "tiempo" to pagoRequest.pago.tiempo,
                    "codigo" to pagoRequest.pago.codigo
                ),
                "tokensEncargadosActivos" to pagoRequest.tokensEncargadosActivos
            )

            // Llamar a la función Firebase
            val result = functions
                .getHttpsCallable("enviarPago")
                .call(data)
                .await()

            Log.d("FirebaseClient", "Pago enviado exitosamente: ${result.data}")
            FirebaseResult.Success(result.data as? Map<String, Any> ?: emptyMap())

        } catch (e: Exception) {
            Log.e("FirebaseClient", "Error al enviar pago: ${e.message}", e)
            FirebaseResult.Error(e.message ?: "Error desconocido")
        }
    }
}