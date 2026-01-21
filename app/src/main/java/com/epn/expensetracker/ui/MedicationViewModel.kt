package com.epn.expensetracker.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.epn.expensetracker.alarm.MedicationScheduler
import com.epn.expensetracker.data.local.MedicationDao
import com.epn.expensetracker.data.local.MedicationEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MedicationViewModel(
    private val dao: MedicationDao,
    private val context: Context // Necesitamos contexto para las alarmas
) : ViewModel() {

    // Estados del formulario
    private val _nombre = MutableStateFlow("")
    val nombre: StateFlow<String> = _nombre.asStateFlow()

    private val _dosis = MutableStateFlow("")
    val dosis: StateFlow<String> = _dosis.asStateFlow()

    private val _hora = MutableStateFlow(8)
    val hora: StateFlow<Int> = _hora.asStateFlow()

    private val _minuto = MutableStateFlow(0)
    val minuto: StateFlow<Int> = _minuto.asStateFlow()

    // Lista de medicamentos
    val medicamentos = dao.obtenerTodos()

    // Estado para edición
    private var medicamentoAEditar: MedicationEntity? = null

    fun actualizarNombre(valor: String) { _nombre.value = valor }
    fun actualizarDosis(valor: String) { _dosis.value = valor }
    fun actualizarHora(h: Int, m: Int) {
        _hora.value = h
        _minuto.value = m
    }

    fun prepararEdicion(med: MedicationEntity) {
        medicamentoAEditar = med
        _nombre.value = med.nombre
        _dosis.value = med.dosis
        _hora.value = med.hora
        _minuto.value = med.minuto
    }

    fun cancelarEdicion() {
        medicamentoAEditar = null
        _nombre.value = ""
        _dosis.value = ""
        _hora.value = 8
        _minuto.value = 0
    }

    fun guardarMedicamento() {
        if (_nombre.value.isBlank()) return

        viewModelScope.launch {
            if (medicamentoAEditar == null) {
                // NUEVO: Insertamos y obtenemos el ID generado
                val nuevo = MedicationEntity(
                    nombre = _nombre.value,
                    dosis = _dosis.value,
                    hora = _hora.value,
                    minuto = _minuto.value
                )
                val idGenerado = dao.insertar(nuevo).toInt()

                // PROGRAMAR ALARMA
                MedicationScheduler.programarAlarma(context, idGenerado, nuevo.hora, nuevo.minuto, nuevo.nombre, nuevo.dosis)
            } else {
                // EDITAR: Actualizamos DB y reprogramamos alarma
                val editado = medicamentoAEditar!!.copy(
                    nombre = _nombre.value,
                    dosis = _dosis.value,
                    hora = _hora.value,
                    minuto = _minuto.value
                )
                dao.actualizar(editado)

                // Cancelamos la vieja y ponemos la nueva (el ID es el mismo)
                MedicationScheduler.programarAlarma(context, editado.id, editado.hora, editado.minuto, editado.nombre, editado.dosis)
            }
            cancelarEdicion()
        }
    }

    fun eliminarMedicamento(med: MedicationEntity) {
        viewModelScope.launch {
            dao.eliminar(med)
            // CANCELAR ALARMA
            MedicationScheduler.cancelarAlarma(context, med.id)
        }
    }
}

class MedicationViewModelFactory(private val dao: MedicationDao, private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MedicationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MedicationViewModel(dao, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}