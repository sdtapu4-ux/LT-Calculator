package com.lt.calculator.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculation_history")
data class CalculationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val expression: String,
    val result: String,
    val exactFraction: String? = null,
    val modeName: String = "Calculate",
    val angleUnit: String = "DEG",
    val timestamp: Long = System.currentTimeMillis(),
    val isSaved: Boolean = false
)
