package sv.edu.utec.etps1.registroincidencias.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import sv.edu.utec.etps1.registroincidencias.entity.Incidencia

@Dao
interface IncidenciaDao {
    @Insert
    suspend fun insertar(incidencia: Incidencia)

    @Query("select * from incidencia order by id desc")
    fun listar(): Flow<List<Incidencia>>

    @Delete
    suspend fun eliminar(incidencia: Incidencia)

    @Update
    suspend fun actualizar(incidencia: Incidencia)
}