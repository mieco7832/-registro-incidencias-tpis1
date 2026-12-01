package sv.edu.utec.etps1.registroincidencias.config

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import sv.edu.utec.etps1.registroincidencias.dao.IncidenciaDao
import sv.edu.utec.etps1.registroincidencias.entity.Incidencia

@Database(entities = [Incidencia::class], version = 1)
abstract class Conexion: RoomDatabase() {
    abstract fun incidenciaDao(): IncidenciaDao

    companion object {
        @Volatile private var INSTANCE: Conexion? = null
        fun getDatabase(context: Context): Conexion =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    Conexion::class.java,
                    "incidencias.db"
                ).build().also { INSTANCE = it }
            }
    }
}