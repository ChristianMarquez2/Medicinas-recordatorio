package com.epn.expensetracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicamentos")
data class MedicationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,       // Ej: "Paracetamol"
    val dosis: String,        // Ej: "500mg"
    val hora: Int,            // Hora de la toma (0-23)
    val minuto: Int           // Minuto de la toma (0-59)
)