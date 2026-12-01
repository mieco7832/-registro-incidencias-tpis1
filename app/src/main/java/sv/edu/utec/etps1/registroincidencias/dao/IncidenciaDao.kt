package sv.edu.utec.etps1.registroincidencias.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import sv.edu.utec.etps1.registroincidencias.entity.Incidencia

@Dao
interface IncidenciaDao {
    @Insert
    suspend fun insertar(incidencia: Incidencia)

    @Query("select * from incidencia order by id desc")
    fun listar(): Flow<List<Incidencia>>
}