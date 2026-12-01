package sv.edu.utec.etps1.registroincidencias.ui.theme

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import sv.edu.utec.etps1.registroincidencias.config.Conexion
import sv.edu.utec.etps1.registroincidencias.dao.IncidenciaDao
import sv.edu.utec.etps1.registroincidencias.entity.Incidencia

class IncidenciaViewModel(
    private val dao: IncidenciaDao
): ViewModel() {
    var titulo by mutableStateOf("")
        private set

    var descripcion by mutableStateOf("")
        private set

    var prioridad by mutableStateOf("")
        private set

    fun actualizarTitulo(valor: String) {
        titulo = valor
    }

    fun actualizarDescripcion(valor: String) {
        descripcion = valor
    }

    fun seleccionarPrioridad(valor: String) {
        prioridad = valor
    }

    fun limpiarFormulario() {
        titulo = ""
        descripcion = ""
        prioridad = ""
    }

    val incidencias: StateFlow<List<Incidencia>> = dao.listar()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun guardarIncidencia() {
        if (titulo.isBlank() || descripcion.isBlank() || prioridad.isBlank()) return

        viewModelScope.launch {
            if (idEditando != null) {
                val incidenciaActualizada = Incidencia(
                    id = idEditando!!,
                    titulo = titulo,
                    descripcion = descripcion,
                    prioridad = prioridad
                )
                dao.actualizar(incidenciaActualizada)
                idEditando = null
            } else {
                dao.insertar(Incidencia(titulo = titulo, descripcion = descripcion, prioridad = prioridad))
            }
            limpiarFormulario()
        }
    }


    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as Application)
                val database = Conexion.getDatabase(application)
                IncidenciaViewModel(database.incidenciaDao())
            }
        }
    }

    var idEditando by mutableStateOf<Int?>(null)
        private set

    fun eliminarIncidencia(incidencia: Incidencia) {
        viewModelScope.launch {
            dao.eliminar(incidencia)
        }
    }

    fun prepararEdicion(incidencia: Incidencia) {
        idEditando = incidencia.id
        titulo = incidencia.titulo
        descripcion = incidencia.descripcion
        prioridad = incidencia.prioridad
    }
}