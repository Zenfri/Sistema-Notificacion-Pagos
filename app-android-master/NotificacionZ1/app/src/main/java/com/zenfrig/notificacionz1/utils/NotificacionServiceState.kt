package com.zenfrig.notificacionz1.utils

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import com.zenfrig.notificacionz1.notificacion.NotificacionService

object NotificacionServiceState {

    //NOTA: El componente NotificaionService ya está registrado en el sistema por la declaración de nuestro Manifest
    fun reinciarComponente(contexto: Context) {
        Log.d("NotificacionService", "Reiniciando servicio de notificaciones")
        val componenteNombre = ComponentName(contexto, NotificacionService::class.java)
        val estadoComponente = contexto.packageManager.getComponentEnabledSetting(componenteNombre)
        //getComponentEnabledSetting devuelve (1,2,0) diciendo si un componente está (habilitado, deshabilitado o depende de Manifest)

        /*
        //PackageManager.COMPONENT_ENABLED_STATE_ENABLED constante (1) que indica que el componente está habilitado
        if (estadoComponente == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
            Log.d("NotificacionService", "El servicio ya está habilitado, forzando reinicio")
            return // Evitar cambios innecesarios
        }*/

        //Deshabilita el componente del sistema
        contexto.packageManager.setComponentEnabledSetting(
            componenteNombre,
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP
        )

        //Habilita nuevamente el componente del sistema
        contexto.packageManager.setComponentEnabledSetting(
            componenteNombre,
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )

        Log.d("NotificacionService", "Compoenente reiniciado correctamente")
    }


    fun verificarEstado(contexto: Context): Boolean{
        val componenteNombre = ComponentName(contexto, NotificacionService::class.java)
        val estadoComponente = contexto.packageManager.getComponentEnabledSetting(componenteNombre)

        var estado = false
        if(estadoComponente == PackageManager.COMPONENT_ENABLED_STATE_ENABLED)
            estado = true
        return estado
    }
}