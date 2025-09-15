package com.zenfrig.notificacionz1

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import com.zenfrig.notificacionz1.navegacion.GestionNavegacion
import com.zenfrig.notificacionz1.pago.PagoDAO
import com.zenfrig.notificacionz1.permisos.PermisoEscucharNotificaciones
import com.zenfrig.notificacionz1.ui.theme.NotificacionZ1Theme
import com.zenfrig.notificacionz1.utils.PreferencesHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Verificar permiso de notificaciones
        if (!PermisoEscucharNotificaciones.verificarPermisoServicioNotificaciones(this)) {
            PermisoEscucharNotificaciones.mostrarConsentimientoPermisos(this)
        }

        // Pedir permiso de publicar notificaciones si aún no han sido otorgadas
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    0
                )
            }
        }

        // Verificar pagos antiguos para limpiar  al iniciar la app
        verificarPagosAntiguos()

        enableEdgeToEdge()
        setContent {
            NotificacionZ1Theme {
                GestionNavegacion()
            }
        }
    }

    //Verificar si existen pagos antiguos
    private fun verificarPagosAntiguos() {
        Log.d("LimpiezaAutomatica","Entramos para verificar si hay pagos antiguos")
        // Obtener instancia del PagoDAO
        val pagoDAO = PagoDAO(this)

        // Verificar si existen pagos de 8 días o más y eliminarlos
        if (pagoDAO.existenPagosAntiguos()) {
            val pagosEliminados = pagoDAO.eliminarPagosAntiguos()
            Log.d("LimpiezaAutomatica", "Se eliminaron $pagosEliminados pagos antiguos (8 días o más)")

        }
        else{
            Log.d("LimpiezaAutomatica","NO hay pagos antiguos a 8 dias")
        }
    }
}
