package com.zenfrig.notificacionz1.sinuso

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.zenfrig.notificacionz1.modelo.DataBase
import com.zenfrig.notificacionz1.notificacion.Notificacion

class NotificacionDAO(contexto: Context) {
    private val referenciaDB = DataBase.getInstancia(contexto)

    fun insertarNotificacion(notificacion: Notificacion): String {

        //En lugar de usar try catch, usar {use}
        //referenciaDB.writableDatabase hace referencia a modificaciones en SQLite
        return referenciaDB.writableDatabase.use {
            db ->
            val contenedorValores = ContentValues().apply {
                put("entidad_notificacion", notificacion.entidad)
                put("titulo_notificacion", notificacion.titulo)
                put("cuerpo_notificacion", notificacion.cuerpo)
                put("tiempo_notificacion", notificacion.tiempo)
            }
            val resultado = db.insert("tb_notificacion", null, contenedorValores)
            if (resultado == -1L) { //-1L = -1.toLong()
                "Error al insertar Notificacion"
            } else {
                "La Notificacion se insertó correctamente"
            }
        }
    }

    @SuppressLint("Range") //Elimina falsas excepciones por getColumnIndex
    fun listarNotificaciones():MutableList<Notificacion>{
        return referenciaDB.readableDatabase.use {
            db ->
            val lNotificaciones: MutableList<Notificacion> = ArrayList()
            val sqlListarNotificaciones = "SELECT * FROM tb_notificacion;"
            val cursor: Cursor = db.rawQuery(sqlListarNotificaciones,null) //null porque no hay clausula (where, ...)

            if(cursor.moveToFirst()){
                do {
                    //Obtenemos los valores de cada columna
                    val id = cursor.getLong(cursor.getColumnIndex("id_notificacion"))
                    val entidad = cursor.getString(cursor.getColumnIndex("entidad_notificacion"))
                    val titulo = cursor.getString(cursor.getColumnIndex("titulo_notificacion"))
                    val cuerpo = cursor.getString(cursor.getColumnIndex("cuerpo_notificacion"))
                    val tiempo = cursor.getString(cursor.getColumnIndex("tiempo_notificacion"))

                    val notificacion = Notificacion(id, entidad, titulo, cuerpo, tiempo)

                    // Asignar valores a la lista
                    lNotificaciones.add(notificacion)
                }while (cursor.moveToNext())
            }

            cursor.close() //Cerrar el cursor después de usarlo
            lNotificaciones  //Devolvemos la lista
        }

    }
}