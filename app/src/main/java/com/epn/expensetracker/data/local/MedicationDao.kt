package com.epn.expensetracker.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicationDao {
    @Query("SELECT * FROM medicamentos ORDER BY hora ASC, minuto ASC")
    fun obtenerTodos(): Flow<List<MedicationEntity>>

    @Insert
    suspend fun insertar(medicamento: MedicationEntity): Long // Retorna el ID generado

    @Update
    suspend fun actualizar(medicamento: MedicationEntity)

    @Delete
    suspend fun eliminar(medicamento: MedicationEntity)
}