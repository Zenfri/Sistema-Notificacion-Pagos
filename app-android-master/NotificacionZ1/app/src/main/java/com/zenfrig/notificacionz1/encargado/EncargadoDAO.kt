package com.zenfrig.notificacionz1.encargado

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.util.Log
import com.zenfrig.notificacionz1.modelo.DataBase

class EncargadoDAO(contexto: Context) {
    private val referenciaDB = DataBase.getInstancia(contexto)

    /*
    //Sin usar use{}
    @SuppressLint("Range")
    fun obtenerTokensEncargadosActivos(): List<String> {
        val db = referenciaDB.readableDatabase // Sin .use
        val tokens = mutableListOf<String>()
        val cursor = db.query(
            DataBase.NOMBRE_TABLA_ENCARGADO,
            arrayOf("token_fcm"),
            "isActive = ?",
            arrayOf("1"),
            null,
            null,
            null
        )

        if (cursor.moveToFirst()) {
            do {
                val token = cursor.getString(cursor.getColumnIndex("token_fcm"))
                tokens.add(token)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return tokens
    }
    */

    // Usando use{}
    @SuppressLint("Range")
    fun obtenerTokensEncargadosActivos(): List<String> {
        return referenciaDB.readableDatabase.use { db ->
            val tokens = mutableListOf<String>()
            val cursor = db.query(
                DataBase.NOMBRE_TABLA_ENCARGADO,
                arrayOf("token_fcm"),
                "isActive = ?",
                arrayOf("1"),
                null,
                null,
                null
            )

            if (cursor.moveToFirst()) {
                do {
                    val token = cursor.getString(cursor.getColumnIndex("token_fcm"))
                    tokens.add(token)
                } while (cursor.moveToNext())
            }
            cursor.close()
            tokens
        }
    }
    
    /*@SuppressLint("Range")
    fun obtenerTokensEncargadosActivos(db: SQLiteDatabase): List<String> {
        val tokens = mutableListOf<String>()
        if (!db.isOpen){
            val cursor = db.query(
                DataBase.NOMBRE_TABLA_ENCARGADO,
                arrayOf("token_fcm"),
                "isActive = ?",
                arrayOf("1"),
                null,
                null,
                null
            )
            if (cursor.moveToFirst()) {
                do {
                    val token = cursor.getString(cursor.getColumnIndex("token_fcm"))
                    tokens.add(token)
                } while (cursor.moveToNext())
            }
            cursor.close()
        }
        else {
            Log.d("NotificacionService", "db.isOpen es false, la conexión a la DB no está abierta")
        }
        return tokens
    }*/

    fun insertarEncargado(encargado: Encargado): String {
        Log.d("NotificacionService", "Intentando insertar encargado: ${encargado.nombre}")
        Log.d("NotificacionService", "Longitud del nombre: ${encargado.nombre.length}")
        Log.d("NotificacionService", "Nombre con bytes: ${encargado.nombre.toByteArray().joinToString()}")
        
        try {
            // Usar una sola conexión para todas las operaciones
            val db = referenciaDB.writableDatabase
            
            // Verificar si existe un encargado con el mismo nombre directamente en la base de datos
            Log.d("NotificacionService", "Verificando si existe un encargado con el mismo nombre")
            
            // Primero, obtener todos los nombres existentes para depuración
            val cursorTodos = db.query(
                DataBase.NOMBRE_TABLA_ENCARGADO,
                arrayOf("nombre_encargado"),
                null,
                null,
                null, null, null
            )
            Log.d("NotificacionService", "Nombres existentes en la base de datos:")
            if (cursorTodos.moveToFirst()) {
                do {
                    val nombreExistente = cursorTodos.getString(0)
                    Log.d("NotificacionService", "Nombre en DB: '$nombreExistente', Longitud: ${nombreExistente.length}")
                } while (cursorTodos.moveToNext())
            }
            cursorTodos.close()
            
            // Ahora realizar la verificación normal
            val cursorNombre = db.query(
                DataBase.NOMBRE_TABLA_ENCARGADO,
                arrayOf("nombre_encargado"),
                "nombre_encargado = ?",
                arrayOf(encargado.nombre.trim()),
                null, null, null
            )
            val existeNombre = cursorNombre.count > 0
            cursorNombre.close()
            
            if (existeNombre) {
                Log.d("NotificacionService", "Ya existe un Encargado con el nombre: ${encargado.nombre}")
                return "Ya existe un Encargado con ese nombre"
            }
            
            // Verificar teléfono solo si no está vacío
            if (encargado.telefono.isNotEmpty()) {
                Log.d("NotificacionService", "Verificando si existe un encargado con el mismo teléfono")
                val cursorTelefono = db.query(
                    DataBase.NOMBRE_TABLA_ENCARGADO,
                    arrayOf("telefono_encargado"),
                    "telefono_encargado = ?",
                    arrayOf(encargado.telefono),
                    null, null, null
                )
                val existeTelefono = cursorTelefono.count > 0
                cursorTelefono.close()
                
                if (existeTelefono) {
                    Log.d("NotificacionService", "Ya existe un Encargado con el teléfono: ${encargado.telefono}")
                    return "Ya existe un Encargado con ese teléfono"
                }
            }
            
            // Verificar token FCM
            Log.d("NotificacionService", "Verificando si existe un encargado con el mismo token FCM")
            val cursorToken = db.query(
                DataBase.NOMBRE_TABLA_ENCARGADO,
                arrayOf("token_fcm"),
                "token_fcm = ?",
                arrayOf(encargado.tokenFCM),
                null, null, null
            )
            val existeToken = cursorToken.count > 0
            cursorToken.close()
            
            if (existeToken) {
                Log.d("NotificacionService", "Ya existe un Encargado con el token FCM: ${encargado.tokenFCM}")
                return "Ya existe un Encargado con ese token FCM"
            }
            
            // Preparar valores para inserción
            val contenedorValores = ContentValues().apply {
                put("nombre_encargado", encargado.nombre)
                put("telefono_encargado", encargado.telefono)
                put("token_fcm", encargado.tokenFCM)
                put("isActive", 1)
            }
            
            // Insertar el encargado
            Log.d("NotificacionService", "Insertando encargado en la base de datos")
            val resultado = db.insert(DataBase.NOMBRE_TABLA_ENCARGADO, null, contenedorValores)
            
            return if (resultado == -1L) {
                Log.e("NotificacionService", "Error al insertar el Encargado en la base de datos")
                "Error al insertar el Encargado"
            } else {
                Log.d("NotificacionService", "Encargado insertado correctamente con ID: $resultado")
                "El Encargado se insertó correctamente"
            }
        } catch (e: Exception) {
            Log.e("NotificacionService", "Excepción al insertar encargado: ${e.message}")
            return "Error: ${e.message}"
        }
    }

    @SuppressLint("Range") // Elimina falsas excepciones por getColumnIndex
    fun listarEncargados(): MutableList<Encargado> {
        Log.d("NotificacionService", "Obteniendo lista de encargados")
        return referenciaDB.readableDatabase.use { db ->
            val lEncargadoes: MutableList<Encargado> = ArrayList() // Definimos explícitamente que sea un ArrayList
            // Listar en orden descendentemente
            val sqlListarEncargadoes = "SELECT * FROM ${DataBase.NOMBRE_TABLA_ENCARGADO} ORDER BY id_encargado DESC;"
            val cursor: Cursor = db.rawQuery(sqlListarEncargadoes, null) // null porque no hay placeholder  "?"

            if (cursor.moveToFirst()) { //primera fila de la tabla Cursor que contiene los resultados de la consulta
                do {
                    // Obtenemos los valores de cada columna
                    val id = cursor.getLong(cursor.getColumnIndex("id_encargado"))
                    val nombre = cursor.getString(cursor.getColumnIndex("nombre_encargado"))
                    val telefono = cursor.getString(cursor.getColumnIndex("telefono_encargado"))
                    val tokenFCM = cursor.getString(cursor.getColumnIndex("token_fcm"))
                    val isActive = cursor.getInt(cursor.getColumnIndex("isActive")) == 1 //Si no es uno será falso

                    val Encargado = Encargado(id, nombre, telefono, tokenFCM, isActive)

                    // Asignar valores a la lista
                    lEncargadoes.add(Encargado)
                } while (cursor.moveToNext())
            }

            cursor.close() // Cerrar el cursor después de usarlo
            lEncargadoes  // Devolvemos la lista
        }
    }

    // Editar Encargado
    fun editarEncargado(encargado: Encargado): String {
        Log.d("NotificacionService", "Intentando editar encargado con ID: ${encargado.id}")
        return referenciaDB.writableDatabase.use { db ->
            val contenedorValores = ContentValues().apply {
                put("nombre_encargado", encargado.nombre)
                put("telefono_encargado", encargado.telefono)
                put("token_fcm", encargado.tokenFCM)
                put("isActive", if (encargado.isActive) 1 else 0)
            }

            val resultado = db.update(
                DataBase.NOMBRE_TABLA_ENCARGADO,
                contenedorValores,
                "id_encargado = ?",
                arrayOf(encargado.id.toString())  // Convierte Long a String
            )

            if (resultado > 0) {
                "Encargado actualizado correctamente"
            } else {
                "Error al actualizar el Encargado"
            }
        }
    }

    // Verificar si existe un Encargado con el mismo nombre
    fun existeNombre(nombre: String): Boolean {
        return referenciaDB.readableDatabase.use { db ->
            // db.query realiza una consulta SELECT en la base de datos
            val cursor = db.query(
                DataBase.NOMBRE_TABLA_ENCARGADO,
                arrayOf("nombre_encargado"), //columna a recuperar (solo 1)
                "nombre_encargado = ?", //Cláusula WHERE
                arrayOf(nombre), //Valores a reemplazar en los "?"
                null, // sin agrupamiento
                null, //sin filtrado
                null //sin ordenamiento
            )
            val existe = cursor.count > 0
            cursor.close()
            existe
        }
    }

    // Verificar si existe un Encargado con el mismo teléfono
    fun existeTelefono(telefono: String): Boolean {
        return referenciaDB.readableDatabase.use { db ->
            val cursor = db.query(
                DataBase.NOMBRE_TABLA_ENCARGADO,
                arrayOf("telefono_encargado"),
                "telefono_Encargado = ?",
                arrayOf(telefono),
                null,
                null,
                null
            )
            val existe = cursor.count > 0
            cursor.close()
            existe
        }
    }

    // Verificar si existe un Encargado con el mismo token FCM
    fun existeTokenFCM(tokenFCM: String): Boolean {
        return referenciaDB.readableDatabase.use { db ->
            val cursor = db.query(
                DataBase.NOMBRE_TABLA_ENCARGADO,
                arrayOf("token_fcm"),
                "token_fcm = ?",
                arrayOf(tokenFCM),
                null,
                null,
                null
            )
            val existe = cursor.count > 0
            cursor.close()
            existe
        }
    }

    // Activar Encargado
    fun activarEncargado(id: Long): String {
        Log.d("NotificacionService", "Intentando activar encargado con ID: $id")
        return referenciaDB.writableDatabase.use { db ->
            val contenedorValores = ContentValues().apply {
                put("isActive", 1)
            }

            val resultado = db.update(
                DataBase.NOMBRE_TABLA_ENCARGADO,
                contenedorValores,
                "id_encargado = ?",
                arrayOf(id.toString())
            )

            if (resultado > 0) {
                "Encargado activado correctamente"
            } else {
                "Error al activar el Encargado"
            }
        }
    }


    // Desactivar Encargado
    fun desactivarEncargado(id: Long): String {
        Log.d("NotificacionService", "Intentando desactivar encargado con ID: $id")
        return referenciaDB.writableDatabase.use { db ->
            val contenedorValores = ContentValues().apply {
                put("isActive", 0)
            }

            val resultado = db.update(
                DataBase.NOMBRE_TABLA_ENCARGADO,
                contenedorValores,
                "id_encargado = ?",
                arrayOf(id.toString())
            )

            if (resultado > 0) {
                "Encargado desactivado correctamente"
            } else {
                "Error al desactivar el Encargado"
            }
        }
    }

    // Obtener encargado por ID
    @SuppressLint("Range")
    fun getEncargadoById(id: Long): Encargado? {
        Log.d("NotificacionService", "Buscando encargado con ID: $id")
        return referenciaDB.readableDatabase.use { db ->
            val cursor = db.query(
                DataBase.NOMBRE_TABLA_ENCARGADO,
                null, // null significa todas las columnas
                "id_encargado = ?",
                arrayOf(id.toString()),
                null,
                null,
                null
            )

            if (cursor.moveToFirst()) {
                val encargado = Encargado(
                    id = cursor.getLong(cursor.getColumnIndex("id_encargado")),
                    nombre = cursor.getString(cursor.getColumnIndex("nombre_encargado")),
                    telefono = cursor.getString(cursor.getColumnIndex("telefono_encargado")),
                    tokenFCM = cursor.getString(cursor.getColumnIndex("token_fcm")),
                    isActive = cursor.getInt(cursor.getColumnIndex("isActive")) == 1
                )
                cursor.close()
                Log.d("NotificacionService", "Encargado encontrado: ${encargado.nombre}")
                encargado
            } else {
                cursor.close()
                Log.d("NotificacionService", "No se encontró encargado con ID: $id")
                null
            }
        }
    }
    
    // Eliminar encargado
    fun eliminarEncargado(id: Long): String {
        Log.d("NotificacionService", "Intentando eliminar encargado con ID: $id")
        return referenciaDB.writableDatabase.use { db ->
            val resultado = db.delete(
                DataBase.NOMBRE_TABLA_ENCARGADO,
                "id_encargado = ?",
                arrayOf(id.toString())
            )

            if (resultado > 0) {
                Log.d("NotificacionService", "Encargado eliminado correctamente")
                "Encargado eliminado correctamente"
            } else {
                Log.e("NotificacionService", "Error al eliminar el Encargado")
                "Error al eliminar el Encargado"
            }
        }
    }
}