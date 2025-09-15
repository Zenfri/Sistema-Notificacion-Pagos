package com.zenfrig.notificacionz1.prueba

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.TaskStackBuilder
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.zenfrig.notificacionz1.R

fun crearNotificacionPrueba(context: Context) {
    val NOTIFICATION_ID_PRUEBA = 101
    val CHANNEL_ID_PRUEBA = "canal_prueba"
    val CHANNEL_NOMBRE = "Zenfrig Canal Prueba"

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val importanciaCanal = NotificationManager.IMPORTANCE_HIGH
        val canal = NotificationChannel(CHANNEL_ID_PRUEBA, CHANNEL_NOMBRE, importanciaCanal)

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(canal)
    }

    // Crear la notificación sin PendingIntent
    val notificacion = NotificationCompat.Builder(context, CHANNEL_ID_PRUEBA)
        .setContentTitle("Notificación de Prueba")
        .setContentText("Esta es una notificación que no abre la app.")
        .setSmallIcon(R.drawable.ic_lapiz)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true) // Se elimina cuando el usuario la toca
        .build()

    val gestionNotificacion = NotificationManagerCompat.from(context)

    // Verificar permisos en Android 13+
    if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
        Toast.makeText(context, "No hay permisos de notificaciones", Toast.LENGTH_SHORT).show()
        return
    }

    // Mostrar la notificación
    gestionNotificacion.notify(NOTIFICATION_ID_PRUEBA, notificacion)
}