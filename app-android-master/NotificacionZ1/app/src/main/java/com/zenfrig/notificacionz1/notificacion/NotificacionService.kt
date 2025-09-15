package com.zenfrig.notificacionz1.notificacion

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.core.app.NotificationCompat
import com.zenfrig.notificacionz1.MainActivity
import com.zenfrig.notificacionz1.R
import com.zenfrig.notificacionz1.api.PagoRequest
import com.zenfrig.notificacionz1.encargado.EncargadoDAO
import com.zenfrig.notificacionz1.firebase.FirebaseMaster
import com.zenfrig.notificacionz1.firebase.FirebaseResult
import com.zenfrig.notificacionz1.pago.Pago
import com.zenfrig.notificacionz1.pago.PagoDAO
import com.zenfrig.notificacionz1.utils.PreferencesHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class NotificacionService: NotificationListenerService() {
    //PROXIMAMENTE MANEJAR:
    //Error de parsing: Si cambia el formato de las notificaciones de los bancos

    private lateinit var pagoDAO: PagoDAO
    private lateinit var encargadoDAO: EncargadoDAO
    private val serviceScope = CoroutineScope(Dispatchers.IO)
    private val semaforo = Semaphore(10) // Máximo 10 notificaciones procesándose simultáneamente


    companion object{
        private const val NOTIFICACION_ID = 100
        private const val CHANNEL_ID_TEXT = "ForegroundServiceChannel"

        //Obtener estado del servicio con StateFlow
        /*private val _estaServicioActivo = MutableStateFlow(false)
        var estaServicioActivo : StateFlow<Boolean> = _estaServicioActivo.asStateFlow()*/

        //Obtener estado del ListenerService con StateFlow
        private val _stateListenerService = MutableStateFlow(false)
        var stateListenerService : StateFlow<Boolean> = _stateListenerService.asStateFlow()
    }

    //Se ejecuta una sola vez entodo el ciclo de vida del servicio
    override fun onCreate() {
        Log.d("NotificacionService","ejecutando onCreate de NotificacionService")
        super.onCreate()

        pagoDAO = PagoDAO(this)
        encargadoDAO = EncargadoDAO(this)
        PreferencesHelper.setServiceState(this, true)
        iniciarForegroundService()
    }

    //Se ejecuta cada vez que se llama a startService(Intent)
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("NotificacionService","ejecutando onStartCommand de NotificacionService")

        //Si el sistema elimina el servicio  por falta de recursos (memoria), lo reiniciará:
        return START_REDELIVER_INTENT //
    }

    private fun iniciarForegroundService() {
        Log.d("NotificacionService","ejecutando iniciarForegroundService() de NotificacionService")
        //PendingIntent que abrirá el MainActivity
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent= PendingIntent.getActivity(
            this,0,intent, PendingIntent.FLAG_MUTABLE
        )

        //CREAR EL CANAL DE NOTIFICACIÓN (Solo en Android 8.0+)
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            val canal = NotificationChannel(
                CHANNEL_ID_TEXT,
                "ForegroundServiceChannel",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(canal)

        }

        //CREAR LA NOTIFICACION
        val notificacion = NotificationCompat.Builder(this, CHANNEL_ID_TEXT)
            .setContentTitle("Servicio Percibir Notificaciones")
            .setContentText("Escuchando notificaciones de Yape")
            .setSmallIcon(R.drawable.ic_donut)
            .setContentIntent(pendingIntent)
            .build()

        //MOSTRAR NOTIFICACION
        startForeground(NOTIFICACION_ID,notificacion)
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.d("NotificacionService","ejecutando onListenerConnected() de NotificacionService")
        Log.d("NotificacionService","El programa se conectó con el sistema para escuchar notificaciones")
        _stateListenerService.value = true //servicio listener activo

    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        Log.d("NotificacionService","El programa se desconectó de la escucha de notificaciones")
        _stateListenerService.value = false //servicio listener desactivo
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)

        val safeSbn = sbn ?: return // Asegura que sbn no sea null, porque Kotlin es estúpido

        // Filtrar ANTES del semáforo. Si es null tampoco estará en la lista
        if (safeSbn.packageName !in listOf(
                "com.bcp.innovacxion.yapeapp",
                "com.bbva.nxt_peru",
                "com.bcp.bank.bcp",
                "pe.com.interbank.mobilebanking"
                //,"com.zenfrig.notificacionz1
            )) {
            return // Salir inmediatamente si no es de banco
        }
        Log.d("NotificacionService", "Nombre apk que paso filtro de lista bancos: ${safeSbn.packageName}")

        //coroutine scope, para que las operaciones pesadas no bloqueen el hilo
        serviceScope.launch { // ← PROGRAMA para después y regresa inmediatamente

            //INFINITOS CARRILES AQUI
            // ↑ Cualquier cantidad de corrutinas pueden llegar hasta este punto.
           // ↑ Pero con 1000 SE PUEDE SATURAR Y DESCONTROLAR

            //parsear las notificaciones a pagos (si es que fueran de pagos)
            //esta operación no es I/O, por ello no va en el semáforo
            val miPago = parsearNotificacionaPago(safeSbn) ?: return@launch //si es null, return launch sale de la corrutina

            semaforo.withPermit { // 10 CARRILES DESDE A PARTIR DE AHORA

                // TRABAJOS EN PARALELO
                /*
                // insertar el pago en la DB en paralelo
                val insertarJob = async {insertarPago(miPago) }

                // enviar pago a encargados en paralelo
                val enviarJob = async {enviarPagoAEncargados(miPago) }

                //Esperar a que ambos job terminen antes de salir del carril
                insertarJob.await()
                enviarJob.await()
                */


                insertarPago(miPago)
                enviarPagoAEncargados(miPago)

            }
        }
    }

    //Parsear las Notificaciones a Pagos, en caso de verdad sean de tipo Pago
    private fun parsearNotificacionaPago(safeSbn: StatusBarNotification): Pago?{
        //OBTENER DATOS DE LA NOTIFICACION
        val extras = safeSbn.notification.extras
        val entidadNotificacion = safeSbn.packageName
        val tituloNotificacion = extras.getString(Notification.EXTRA_TITLE) ?: return null //retornar null si no se encotró titulo
        val cuerpoNotificacion = extras.getString(Notification.EXTRA_TEXT) ?: return null //retornar null si no se encotró texto

        //CREAR ESQUELETO DE LA NOTIFICACION
        val miNotificacion = Notificacion(
            entidad = entidadNotificacion,
            titulo = tituloNotificacion,
            cuerpo = cuerpoNotificacion,
            tiempo = obtenerTiempoActual(),
        )

        //PREPARAR DATOS DE LA NOTIFICACION PARA EL PARSEO A PAGO
        /*"Yape! Kelber A. Moreno R. te envió un pago por S/ 160. El cód. de seguridad es: 478"
        "Edwin Vega G. te ha hecho una trasnferencia por Banca Móvil BCP"
        "Te PLINEARON S/220.00 💸 en tu cuenta" - BBVA
        "Mario Avelar Suarez te ha plineado S/1.00"*/

        var entidadPago: String = ""
        var nombrePago: String = ""
        var montoPago: String = ""
        var codigoPago: String = ""


        when (miNotificacion.entidad) {
            "com.bcp.innovacxion.yapeapp" -> {
                entidadPago = "Yape"
                // Extraer texto entre "Yape! ___ te envió"
                nombrePago =
                    Regex("(.*?) te envió").find(miNotificacion.cuerpo)?.groupValues?.get(1) ?: "Desconocido"

                // Extraer texto entre de "pago por y . literal", \\.: indica que es un punto literal y no un comodín
                montoPago =
                    Regex("pago por S/\\s*(\\d+(\\.\\d{1,2})?)").find(miNotificacion.cuerpo)?.groupValues?.get(1) ?: "Desconocido"
                // Extraer texto después de "seguridad es:""

                codigoPago =
                    Regex("seguridad es: (\\d+)").find(miNotificacion.cuerpo)?.groupValues?.get(1) ?: "Error obtencion"
                Log.d("NotificacionService", "Notfif Yape: ${miNotificacion.cuerpo}")
                Log.d("NotificacionService", "Yape - Cod pago: ${codigoPago}")

                /*  \ -> escapar de los string y usar luego \ en expresiones regulares */
                //Expresiones regulares:
                /*  \d -> representa cualquier dígito */
                /*  + -> representa uno o más  */
                /*  \d+ -> representa uno o más dígitos */
            }

            "com.bcp.bank.bcp" -> {
                entidadPago = "BCP"
                nombrePago =
                    Regex("(.*?) te ha hecho una transferencia").find(miNotificacion.cuerpo)?.groupValues?.get(1) ?: "Desconocido"
                montoPago = "Desconocido"

            }

            "com.bbva.nxt_peru" -> {

                if(miNotificacion.titulo == "¡Enviaste un Plin! 💸"){
                    Log.d("NotificacionService", "BBVA - Entramos a una notificación de envío")
                    Log.d("NotificacionService", "Se detectó un enío de pago en BBVA, no procesar esto")

                    nombrePago = "Desconocido"
                    montoPago = "Desconocido"
                }
                else {
                    Log.d("NotificacionService", "BBVA - Entramos a una notificación de recibo")

                    entidadPago = "BBVA"
                    // Extraer nombre antes de "te plineó"
                    nombrePago =
                        Regex("(.*?) te plineó").find(miNotificacion.cuerpo)?.groupValues?.get(1)
                            ?: "Desconocido"

                    // Extraer monto después de "S/" (puede tener o no espacio)
                    montoPago =
                        Regex("S/\\s*(\\d+(?:\\.\\d{1,2})?)").find(miNotificacion.cuerpo)?.groupValues?.get(
                            1
                        ) ?: "Desconocido"

                    Log.d("NotificacionService", "BBVA - Nombre: ${nombrePago} - Monto: ${montoPago}")
                }
            }

            "pe.com.interbank.mobilebanking" -> {
                entidadPago = "Interbank"
                // Extraer nombre antes de "te ha plineado"
                nombrePago =
                    Regex("(.*?) te ha plineado").find(miNotificacion.cuerpo)?.groupValues?.get(1) ?: "Desconocido"

                // Extraer monto después de "S/ "
                montoPago =
                    Regex("S/\\s*(\\d+(?:\\.\\d{1,2})?)").find(miNotificacion.cuerpo)?.groupValues?.get(1) ?: "Desconocido"
            }

            /*"com.zenfrig.notificacionz1" -> {
                entidadPago = "Zenfrig"
                nombrePago = "Luis"
                montoPago = "S/ 666"
            }*/

        }

        //SI LA NOTIFICACIÓN FUE DE UN PAGO
        if (nombrePago != "Desconocido" || montoPago != "Desconocido" ) {
            //PARSEAR DATOS DE LA NOTIFICACIÓN A PAGO
            val miPago = Pago(
                entidad = entidadPago,
                nombre = nombrePago,
                monto = montoPago,
                tiempo = miNotificacion.tiempo,
                codigo = codigoPago
            )
            return miPago
        }
        else
            return null

    }

    //Funcion para insertar la notificación de pago en la DB de forma asíncrona sin bloquear el envío
    private fun insertarPago(pago: Pago) {
        try {
            //REGISTRAR PAGO EN LA DB
            Log.d(
                "NotificacionService",
                "Intentando insertar el pago de: ${pago.nombre} | ${pago.monto} | ${pago.tiempo} | ${pago.codigo} "
            )
            //INSERT
            pagoDAO.insertarPago(pago)
            Log.d(
                "NotificacionService",
                "Pago insertado exitosamente: ${pago.nombre} | ${pago.monto}"
            )
        } catch (e: Exception) {
            Log.e("NotificacionService", "Error insertando pago en DB: ${e.message}", e)
        }
    }

    // Función que se programa para luego enviar el pago (usando forma asíncrona) y liberar el carril instantáneamente
    private suspend fun enviarPagoAEncargados(miPago: Pago) {
        // Obtener tokens de encargados activos y enviar el pago
        //Fcuntions
        try {
            // Obtiene los tokens de los encargados activos
            val tokensActivos = encargadoDAO.obtenerTokensEncargadosActivos()
            //Si hay encargados activos
            if (tokensActivos.isNotEmpty()) {
                // Crear el request con el pago y los tokens de encargados activos
                val pagoRequest = PagoRequest(
                    pago = miPago,
                    tokensEncargadosActivos = tokensActivos
                )

                // Enviar el pago usando Firebase Functions
                when (val result = FirebaseMaster.enviarPago(pagoRequest)) {
                    is FirebaseResult.Success -> {
                        Log.d("NotificacionService", "Pago enviado exitosamente a ${tokensActivos.size} encargados activos")
                        Log.d("NotificacionService", "Respuesta Firebase: ${result.data}")
                    }
                    is FirebaseResult.Error -> {
                        Log.e("NotificacionService", "Error al enviar pago: ${result.message}")
                    }
                }
            } else {
                Log.d("NotificacionService", "No hay encargados activos para enviar el pago")
            }
        } catch (e: Exception) {
            Log.e("NotificacionService", "Error inesperado al enviar pago: ${e.message}", e)
        }
        /* RETROFIT
        try {
            // Obtiene los tokens de los encargados activos
            val tokensActivos = encargadoDAO.obtenerTokensEncargadosActivos()
            //Si hay encargados activos
            if (tokensActivos.isNotEmpty()) {
                // Crear el request con el pago y los tokens de encargados activos
                val pagoRequest = PagoRequest(
                    pago = miPago,
                    tokensEncargadosActivos = tokensActivos
                )

                // Enviar el pago al backend solo para los encargados activos
                val response = RetrofitClient.apiService.enviarPago(pagoRequest)
                if (response.isSuccessful) {
                    Log.d("NotificacionService", "Pago enviado exitosamente a ${tokensActivos.size} encargados activos")
                } else {
                    val errorCode = response.code()
                    val errorBody = response.errorBody()?.string()
                    Log.e("NotificacionService", "Error al enviar pago al backend. Código: $errorCode, Cuerpo de error: $errorBody")
                }
            } else {
                Log.d("NotificacionService", "No hay encargados activos para enviar el pago")
            }
        } catch (e: Exception) {
            Log.e("NotificacionService", "Error al enviar pago: ${e.message}", e)
        }*/
        Log.d("NotificacionService", "----------------------------------------------------------------------------------------------")

    }


    //Se ejecuta cuando el servicio es terminado
    override fun onDestroy() {
        Log.d("NotificacionService","onDestroy fue llamado")
        super.onDestroy()
        stopForeground(STOP_FOREGROUND_REMOVE) //detiene serivicio en primer plano y elimina notificaicón vinculada
        //stopSelf() no es necesario segun gpt, porque ya se está destryuendo
        _stateListenerService.value = false //servicio listener desactivado
        PreferencesHelper.setServiceState(this, false) //guardar preferencia false (Service Desactivado)

        Log.d("NotificacionService","El servicio se destruyó")
    }

    fun obtenerTiempoActual(): String {
        // Obtener la fecha y hora actual en la zona horaria de Lima y darle un buen formato
        val tiempoActual = ZonedDateTime.now(ZoneId.of("America/Lima")).format(
            DateTimeFormatter.ofPattern("dd-MM-yyyy | HH:mm:ss", Locale.getDefault())
        )
        return tiempoActual
    }

}