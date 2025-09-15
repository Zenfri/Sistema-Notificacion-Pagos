package com.zenfrig.notificacionz1.permisos

import android.app.AlertDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.provider.Settings
import android.util.Log

object PermisoEscucharNotificaciones {

    fun verificarPermisoServicioNotificaciones(contexto: Context): Boolean{
        Log.d("NotificacionService","verificarPermisoServicioNotificaciones() en PermisoEscucharNotificaciones")
        val contentResolver = contexto.contentResolver
        val apksNotificacionesHabilitadas = Settings.Secure.getString(contentResolver,"enabled_notification_listeners")
        val apkApp = contexto.packageName
        val isApksNotificacionesHabilitadas = apksNotificacionesHabilitadas?.contains(apkApp) == true
        Log.d("NotificacionService","El permiso de enabled_notification_listeners está en: $isApksNotificacionesHabilitadas")
        return isApksNotificacionesHabilitadas
    }

    fun abrirConfiguracionNotificaciones(contexto: Context){
        val intent= Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        if(intent.resolveActivity(contexto.packageManager) != null){
            contexto.startActivities(arrayOf(intent))
        }
        else
            Log.d("NotificacionDeshabilitada","No se encontró una actividad para realizar el intent")
    }

    fun mostrarConsentimientoPermisos(contexto: Context){
        AlertDialog.Builder(contexto)
            .setTitle("Permiso Necesario")
            .setMessage("Esta aplicación necesita acceso a las notificaciones para funcionar correctamente. Por favor, habilítalo en la configuración.")
            .setPositiveButton("Aceptar"){ dialog: DialogInterface, _:Int -> abrirConfiguracionNotificaciones(contexto)}
            .setNegativeButton("Cancelar", null)
            .show()
    }
}