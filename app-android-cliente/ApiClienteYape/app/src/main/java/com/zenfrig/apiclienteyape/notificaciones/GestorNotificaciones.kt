package com.zenfrig.apiclienteyape.notificaciones

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.zenfrig.apiclienteyape.MainActivity

class GestorNotificaciones(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "yape_notifications"
        const val CHANNEL_NAME = "Notificaciones Yape"
        const val CHANNEL_DESCRIPTION = "Notificaciones de la aplicación Yape"
        const val NOTIFICATION_ID = 1002
    }

    init {
        crearCanalNotificacion()
    }

    private fun crearCanalNotificacion() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH //Forzar a mostrar inmediatamente las notif y hagan sonido
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableLights(true)
                enableVibration(true)
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    // OPCIÓN 1: Generar ID basado en timestamp (recomendado) Se acumulan en la pila
    fun mostrarNotificacion(
        titulo: String,
        mensaje: String,
        iconoResId: Int = android.R.drawable.ic_dialog_info
    ) {
        val notificationId = generateUniqueNotificationId()

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId, // Usar el ID único también para el PendingIntent
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(iconoResId)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_HIGH) //Asegurar entrega inmediata de la notif
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle().bigText(mensaje))
            .setWhen(System.currentTimeMillis()) // Mostrar timestamp
            .setShowWhen(true) // Mostrar la hora

        try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
            android.util.Log.d("Notificaciones", "Notificación mostrada con ID: $notificationId")
        } catch (e: SecurityException) {
            android.util.Log.e("Notificaciones", "Error al mostrar notificación: ${e.message}")
        }
    }

    fun mostrarNotificacionConAcciones(
        titulo: String,
        mensaje: String,
        iconoResId: Int = android.R.drawable.ic_dialog_info
    ) {
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Acción personalizada (ejemplo: "Ver detalles")
        val actionIntent = Intent(context, MainActivity::class.java).apply {
            putExtra("action", "view_details")
        }
        val actionPendingIntent = PendingIntent.getActivity(
            context,
            1,
            actionIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(iconoResId)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .addAction(
                android.R.drawable.ic_menu_view,
                "Ver detalles",
                actionPendingIntent
            )

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID + 1, builder.build())
        } catch (e: SecurityException) {
            android.util.Log.e("Notificaciones", "Error al mostrar notificación: ${e.message}")
        }
    }

    // Método para generar ID único
    private fun generateUniqueNotificationId(): Int {
        // OPCIÓN A: Basado en timestamp (recomendado)
        return (System.currentTimeMillis() and 0xfffffff).toInt()
    }


}