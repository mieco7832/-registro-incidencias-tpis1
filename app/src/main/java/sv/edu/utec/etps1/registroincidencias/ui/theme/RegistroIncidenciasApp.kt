package sv.edu.utec.etps1.registroincidencias.ui.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import sv.edu.utec.etps1.registroincidencias.BuildConfig
import sv.edu.utec.etps1.registroincidencias.R
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun RegistroIncidenciasApp(
    vm: IncidenciaViewModel = viewModel(factory = IncidenciaViewModel.Factory)
) {
    val mensajeInicial = stringResource(R.string.wellcome)
    val ctx = LocalContext.current
    val focusManager = LocalFocusManager.current
    var mensaje by rememberSaveable { mutableStateOf(mensajeInicial) }

    val listaIncidencias by vm.incidencias.collectAsStateWithLifecycle()
    var mostrarAcelerometro by rememberSaveable { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

                Text(
                    text = stringResource(  R.string.title ),
                    style = MaterialTheme.typography.headlineMedium
                )
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = stringResource(R.string.sub_title))
            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = { mostrarAcelerometro = !mostrarAcelerometro }
                ) {
                    Text(text = if (mostrarAcelerometro) "Ocultar Acelerómetro" else "Mostrar Acelerómetro")
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Incidencias Guardadas",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(text = mensaje, style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))

                        if (listaIncidencias.isEmpty()) {
                            Text(text = stringResource(R.string.no_record))
                        } else {
                            LazyColumn {
                                items(listaIncidencias.size) { incidencia ->
                                    Text(
                                        text = "${listaIncidencias[incidencia].titulo} | ${listaIncidencias[incidencia].prioridad}",
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = listaIncidencias[incidencia].descripcion,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            if (mostrarAcelerometro) {
                AcelerometroCard()
                Spacer(modifier = Modifier.height(16.dp))
            }

            OutlinedTextField(
                value = vm.titulo,
                onValueChange = vm::actualizarTitulo,
                label = { Text(stringResource(R.string.title_tag_value)) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = vm.descripcion,
                onValueChange = vm::actualizarDescripcion,
                label = { Text(stringResource(R.string.description_tag_value)) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() }
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Prioridad",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Alta", "Media", "Baja").forEach { p ->
                    FilterChip(
                        selected = vm.prioridad == p,
                        onClick = { vm.seleccionarPrioridad(p) },
                        label = { Text(p) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(
                    R.string.selected_priority,
                    vm.prioridad.ifBlank { stringResource(R.string.none) }),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (vm.titulo.isNotBlank() && vm.descripcion.isNotBlank() && vm.prioridad.isNotBlank()) {
                        val tituloGuardado = vm.titulo

                        vm.guardarIncidencia()

                        mensaje = "Incidencia '$tituloGuardado' guardada exitosamente."
                    } else {
                        ctx.getString(R.string.invalid_report_label)
                    }
                }
            ) {
                Text(text = stringResource(R.string.make_report))
            }
        }

        Text(
            text = stringResource(R.string.version, BuildConfig.VERSION_NAME),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(top = 16.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}