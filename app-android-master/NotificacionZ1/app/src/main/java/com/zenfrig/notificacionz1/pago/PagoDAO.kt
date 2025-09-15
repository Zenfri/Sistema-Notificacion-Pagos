package com.zenfrig.notificacionz1.pago

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.util.Log
import com.zenfrig.notificacionz1.modelo.DataBase
import com.zenfrig.notificacionz1.notificacion.Notificacion
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class PagoDAO(contexto: Context) {
    private val referenciaDB = DataBase.getInstancia(contexto)

    /*
    //Sin usar use{}
    @SuppressLint("Range")
    fun insertarPago(pago: Pago): String {
        val db = referenciaDB.writableDatabase // Sin .use
        val contenedorValores = ContentValues().apply {
            put("entidad_pago", pago.entidad)
            put("nombre_pago", pago.nombre)
            put("monto_pago", pago.monto)
            put("tiempo_pago", pago.tiempo)
            put("codigo_pago", pago.codigo)
        }
        val resultado = db.insert("tb_pago", null, contenedorValores)
        return if (resultado == -1L) {
            "Error al insertar el pago"
        } else {
            "El pago se insertó correctamente"
        }
    }*/

    //Usando use{}

    @SuppressLint("Range")
    fun insertarPago(pago: Pago): String {
        return referenciaDB.writableDatabase.use { db ->
            val contenedorValores = ContentValues().apply {
                put("entidad_pago", pago.entidad)
                put("nombre_pago", pago.nombre)
                put("monto_pago", pago.monto)
                put("tiempo_pago", pago.tiempo)
                put("codigo_pago", pago.codigo)
            }
            val resultado = db.insert("tb_pago", null, contenedorValores)
            return if (resultado == -1L) { //-1L = -1.toLong()
                "Error al insertar el pago"
            } else {
                "El pago se insertó correctamente"
            }
        }
    }

    /*fun insertarPago(pago: Pago, db:SQLiteDatabase): String {
        if(!db.isOpen){
            val contenedorValores = ContentValues().apply {
                put("entidad_pago", pago.entidad)
                put("nombre_pago", pago.nombre)
                put("monto_pago", pago.monto)
                put("tiempo_pago", pago.tiempo)
                put("codigo_pago", pago.codigo)
            }
            val resultado = db.insert("tb_pago", null, contenedorValores)
            return if (resultado == -1L) { //-1L = -1.toLong()
                "Error al insertar el pago"
            } else {
                "El pago se insertó correctamente"
            }
        }
        else {
            Log.d("NotificacionService", "db.isOpen es false, la conexión a la DB no está abierta")
            return "Error - db.isOpen es false, la conexión a la DB no está abierto"
        }
    }*/

    @SuppressLint("Range") //Elimina falsas excepciones por getColumnIndex
    fun listarPagos():MutableList<Pago>{
        return referenciaDB.readableDatabase.use {
                db ->
            val lPagos: MutableList<Pago> = ArrayList() //Definimos explíxitamente que sea un ArrayList
            val sqlListarPagos = "SELECT * FROM tb_pago ORDER BY id_pago DESC;" //Listar con orden descendentemente
            val cursor: Cursor = db.rawQuery(sqlListarPagos,null) //null porque no hay placeholder  "?"

            if(cursor.moveToFirst()){
                do {
                    //Obtenemos los valores de cada columna
                    val id = cursor.getLong(cursor.getColumnIndex("id_pago"))
                    val entidad = cursor.getString(cursor.getColumnIndex("entidad_pago"))
                    val nombre = cursor.getString(cursor.getColumnIndex("nombre_pago"))
                    val monto = cursor.getString(cursor.getColumnIndex("monto_pago"))
                    val tiempo = cursor.getString(cursor.getColumnIndex("tiempo_pago"))

                    val pago = Pago(id, entidad, nombre, monto, tiempo)

                    // Asignar valores a la lista
                    lPagos.add(pago)
                }while (cursor.moveToNext())
            }

            cursor.close() //Cerrar el cursor después de usarlo
            lPagos  //Devolvemos la lista
        }
    }


    /**
     * Verifica si existen pagos que tengan 8 días o más de antigüedad
     * @return true si existen pagos antiguos, false en caso contrario
     */
    fun existenPagosAntiguos(): Boolean {
        return referenciaDB.readableDatabase.use { db ->
            val query = "SELECT tiempo_pago FROM tb_pago"
            val cursor = db.rawQuery(query, null)
            var hayAntiguos = false

            cursor.use {
                if (it.moveToFirst()) {
                    do {
                        val tiempoPago = it.getString(0)
                        if (esPagoAntiguo(tiempoPago)) {
                            Log.d("LimpiezaAutomatica", "Pago antiguo encontrado: $tiempoPago")
                            hayAntiguos = true
                            break
                        }
                    } while (it.moveToNext())
                }
            }

            Log.d("LimpiezaAutomatica", "¿Hay pagos antiguos?: $hayAntiguos")
            hayAntiguos
        }
    }

    /**
     * Elimina todos los pagos que tengan 8 días o más de antigüedad
     * @return número de pagos eliminados
     */
    fun eliminarPagosAntiguos(): Int {
        return referenciaDB.writableDatabase.use { db ->
            // Obtener todos los pagos y verificar fecha por fecha
            val query = "SELECT id_pago, tiempo_pago FROM tb_pago"
            val cursor = db.rawQuery(query, null)
            val idsAEliminar = mutableListOf<Long>()

            cursor.use {
                if (it.moveToFirst()) {
                    do {
                        val idPago = it.getLong(0)
                        val tiempoPago = it.getString(1)

                        // Usar la misma lógica que esPagoAntiguo()
                        if (esPagoAntiguo(tiempoPago)) {
                            idsAEliminar.add(idPago)
                            Log.d("LimpiezaAutomatica", "Marcado para eliminar: ID=$idPago, Fecha=$tiempoPago")
                        }
                    } while (it.moveToNext())
                }
            }

            // Eliminar los pagos identificados
            var totalEliminados = 0
            for (id in idsAEliminar) {
                val eliminados = db.delete("tb_pago", "id_pago = ?", arrayOf(id.toString()))
                totalEliminados += eliminados
            }

            Log.d("LimpiezaAutomatica", "Eliminados $totalEliminados pagos antiguos (8+ días)")
            totalEliminados
        }
    }

    //Función helper que calcula días de diferencia usando la API moderna de Java Time.
    private fun esPagoAntiguo(tiempoPago: String): Boolean {
        return try {
            val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy | HH:mm:ss")
            val fechaPago = LocalDateTime.parse(tiempoPago, formatter)
            val ahora = LocalDateTime.now(ZoneId.of("America/Lima"))
            val diasDiferencia = ChronoUnit.DAYS.between(fechaPago.toLocalDate(), ahora.toLocalDate())
            Log.d("LimpiezaAutomatica", "Pago: $tiempoPago, Días de diferencia: $diasDiferencia")
            diasDiferencia >= 8
        } catch (e: Exception) {
            Log.e("LimpiezaAutomatica", "Error parseando fecha: $tiempoPago", e)
            false
        }
    }

    //Obtener referencia
    fun getReferenciaDB(): DataBase {
        return referenciaDB
    }

}