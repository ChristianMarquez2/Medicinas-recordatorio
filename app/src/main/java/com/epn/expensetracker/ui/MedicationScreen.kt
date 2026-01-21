package com.epn.expensetracker.ui


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.epn.expensetracker.data.local.MedicationEntity
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationScreen(viewModel: MedicationViewModel) {
    val nombre by viewModel.nombre.collectAsState()
    val dosis by viewModel.dosis.collectAsState()
    val hora by viewModel.hora.collectAsState()
    val minuto by viewModel.minuto.collectAsState()
    val medicamentos by viewModel.medicamentos.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Medicamentos") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            FormularioMedicamento(
                nombre = nombre,
                dosis = dosis,
                hora = hora,
                minuto = minuto,
                onNombreChange = { viewModel.actualizarNombre(it) },
                onDosisChange = { viewModel.actualizarDosis(it) },
                onHoraChange = { h, m -> viewModel.actualizarHora(h, m) },
                onGuardar = { viewModel.guardarMedicamento() },
                onCancelar = { viewModel.cancelarEdicion() }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text("Próximas tomas", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            if (medicamentos.isEmpty()) {
                Text("No hay alarmas programadas", style = MaterialTheme.typography.bodyMedium)
            } else {
                medicamentos.forEach { med ->
                    MedicationItem(
                        med = med,
                        onClick = { viewModel.prepararEdicion(med) },
                        onEliminar = { viewModel.eliminarMedicamento(med) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioMedicamento(
    nombre: String, dosis: String, hora: Int, minuto: Int,
    onNombreChange: (String) -> Unit,
    onDosisChange: (String) -> Unit,
    onHoraChange: (Int, Int) -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit
) {
    var showTimePicker by remember { mutableStateOf(false) }

    Card(elevation = CardDefaults.cardElevation(4.dp)) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Registrar Medicina", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = nombre, onValueChange = onNombreChange,
                label = { Text("Nombre del medicamento") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = dosis, onValueChange = onDosisChange,
                label = { Text("Dosis (ej: 500mg)") },
                modifier = Modifier.fillMaxWidth()
            )

            // Selector de Hora
            OutlinedButton(
                onClick = { showTimePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.AccessTime, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = String.format(Locale.getDefault(), "Hora: %02d:%02d", hora, minuto))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onGuardar, modifier = Modifier.weight(1f)) {
                    Text("Programar Alarma")
                }
                if (nombre.isNotEmpty()) {
                    OutlinedButton(onClick = onCancelar, modifier = Modifier.weight(1f)) {
                        Text("Cancelar")
                    }
                }
            }
        }
    }

    if (showTimePicker) {
        val timeState = rememberTimePickerState(initialHour = hora, initialMinute = minuto, is24Hour = true)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    onHoraChange(timeState.hour, timeState.minute)
                    showTimePicker = false
                }) { Text("Aceptar") }
            },
            text = { TimePicker(state = timeState) }
        )
    }
}

@Composable
fun MedicationItem(med: MedicationEntity, onClick: () -> Unit, onEliminar: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(med.nombre, style = MaterialTheme.typography.titleMedium)
                Text(med.dosis, style = MaterialTheme.typography.bodyMedium)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = String.format(Locale.getDefault(), "%02d:%02d", med.hora, med.minuto),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onEliminar) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}