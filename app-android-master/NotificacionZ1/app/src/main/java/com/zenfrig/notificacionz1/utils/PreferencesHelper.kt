package com.zenfrig.notificacionz1.utils

import android.content.Context
import android.util.Log

//Singleton
object PreferencesHelper {
    private const val PREFS_NAME = "PreferenciasDeNotificacionZ1"
    private const val KEY_SERVICE_ACTIVE = "servicio_activo"

    //obtener preferencias guardadas
    fun getServiceState(contexto: Context): Boolean{
        val preferences = contexto.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val estado = preferences.getBoolean(KEY_SERVICE_ACTIVE, false) //Obtener estado del servicio, false si no existe la KEY
        Log.d("NotificacionService", "getServiceState: Obteniendo estado del servicio: $estado")
        return estado
    }

    //modificar las preferencias
    fun setServiceState(contexto: Context, isActive: Boolean){
        val preferences = contexto.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        preferences.edit().putBoolean(KEY_SERVICE_ACTIVE,isActive).apply()
        Log.d("NotificacionService","Estado del servicio actualizado a: $isActive")
    }
}

