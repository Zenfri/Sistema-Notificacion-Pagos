package com.zenfrig.notificacionz1

import android.app.Application
import com.google.firebase.FirebaseApp

class MiAplicacion: Application() {
    override fun onCreate() {
        super.onCreate()
        // Inicializar Firebase cuando la aplicación se inicie
        FirebaseApp.initializeApp(this)
    }
}