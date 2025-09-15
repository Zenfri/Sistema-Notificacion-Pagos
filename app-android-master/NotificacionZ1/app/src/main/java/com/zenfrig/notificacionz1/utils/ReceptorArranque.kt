package com.zenfrig.notificacionz1.utils

import android.app.ActivityManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.zenfrig.notificacionz1.notificacion.NotificacionService
import com.zenfrig.notificacionz1.permisos.PermisoEscucharNotificaciones

//BootReceiver
class ReceptorArranque : BroadcastReceiver(){
    override fun onReceive(contexto: Context, intent: Intent?) {
        Log.d("NotificacionService", "Ejecutando onReceive() de ReceptorArranque")

        if(intent?.action == Intent.ACTION_BOOT_COMPLETED){ //Si intent es null, no entra al if porque no es igual al Intent.ACTION_BOOT_COMPLETED
            //Si el permiso estaba habilitado (singifica que se fozó un apagado del dispositivo,
            // por lo que no se pudo llamar a los métodos de cierre del NotificaionService,
            //Entonces si fue solo por un cierre inesperado, habría que habilitar el servicio automáticamente
            if(PermisoEscucharNotificaciones.verificarPermisoServicioNotificaciones(contexto)){

                // Si la preferencia del servicio estaba activo antes de reiniciar
                if(PreferencesHelper.getServiceState(contexto)){
                    Log.d("NotificacionService", "El servicio estaba activo antes de reiniciar, reiniciándo componente.")
                    NotificacionServiceState.reinciarComponente(contexto)
                }
                else{
                    // Si la preferencia del servicio NO estaba activo antes de reiniciar,
                    //Significa que onDestroy fue llamado (se deshabilitó el permiso) y no tiene por qué reiniciarse solo
                    Log.d("NotificacionService", "El servicio estaba desactivado antes de reinciar, no es necesario reiniciar componente.")
                }
            }
            else{
                Log.d("NotificacionService", "onReceive: No se inició el servicio porque el permiso está desactivado")
            }
        }

    }

}