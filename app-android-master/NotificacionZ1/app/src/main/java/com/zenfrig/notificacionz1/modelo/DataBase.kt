package com.zenfrig.notificacionz1.modelo

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.zenfrig.notificacionz1.modelo.DataBase

class DataBase private constructor(contexto: Context): SQLiteOpenHelper(contexto, NOMBRE_DB, null, VERSION_DB) {

    //onCreate se ejecuta una sola la primera vez que se intente acceder a la DB, pero como esta aún no existe ejecutará lo que contenga
    override fun onCreate(db: SQLiteDatabase?) {
        //TABLA PAGO
        val sqlCrearTablaPago = """
            CREATE TABLE $NOMBRE_TABLA_PAGO (
                id_pago INTEGER PRIMARY KEY AUTOINCREMENT,
                entidad_pago TEXT NOT NULL,
                nombre_pago TEXT NOT NULL,
                monto_pago TEXT NOT NULL,
                tiempo_pago TEXT NOT NULL,
                codigo_pago TEXT
            );
            """.trimIndent()
        db?.execSQL(sqlCrearTablaPago) //se ejecutará solo cuando db no sea null


        //TABLA ENCARGADO
        val sqlCrearTablaVendedor = """
            CREATE TABLE $NOMBRE_TABLA_ENCARGADO (
                id_encargado INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre_encargado TEXT NOT NULL,
                telefono_encargado TEXT,
                token_fcm TEXT NOT NULL UNIQUE,
                isActive INTEGER DEFAULT 1
            );
            """.trimIndent()
        db?.execSQL(sqlCrearTablaVendedor) //se ejecutará solo cuando db no sea null

    }

    override fun onUpgrade(db: SQLiteDatabase?, p1: Int, p2: Int) {
        //para cambiar la versión de la db
    }

    /*
    //Activar WAL para permitir lecturas mientras la escritura está en curso
    override fun onOpen(db: SQLiteDatabase?) {
        super.onOpen(db)
        db?.enableWriteAheadLogging()
    }*/

    companion object{
        val NOMBRE_DB = "kotlin_notificacion.db"
        val VERSION_DB = 1

        //Constantes para crear las tablas
        val NOMBRE_TABLA_ENCARGADO = "tb_encargado"
        val NOMBRE_TABLA_PAGO = "tb_pago"

        //Para la instancia a la DB
        @Volatile
        private var instancia : DataBase? = null
        private val BLOQUEO = Any()

        fun getInstancia(contexto: Context) : DataBase{
            if(instancia == null){
                synchronized(BLOQUEO){
                    //Solo un hilo a la vez podrá ejecutar este bloque
                    if(instancia == null){
                        instancia = DataBase(contexto.applicationContext)
                    }
                }
            }
            return instancia!! //!! fuerza conversión a una variable no-null
        }
    }
}

