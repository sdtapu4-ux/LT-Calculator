package com.lt.calculator.data.repository

import com.lt.calculator.data.local.db.CalculationHistoryDao
import com.lt.calculator.data.local.db.CalculationHistoryEntity
import kotlinx.coroutines.flow.Flow

class HistoryRepository(private val dao: CalculationHistoryDao) {
    val allHistory: Flow<List<CalculationHistoryEntity>> = dao.observeAll()
    val savedHistory: Flow<List<CalculationHistoryEntity>> = dao.observeSaved()

    suspend fun recordCalculation(
        expression: String,
        result: String,
        exactFraction: String?,
        modeName: String,
        angleUnit: String,
        isSaved: Boolean = false
    ): Long {
        return dao.insert(
            CalculationHistoryEntity(
                expression = expression,
                result = result,
                exactFraction = exactFraction,
                modeName = modeName,
                angleUnit = angleUnit,
                isSaved = isSaved
            )
        )
    }

    suspend fun toggleSaved(id: Long, currentlySaved: Boolean) {
        dao.setSaved(id, !currentlySaved)
    }

    suspend fun deleteEntry(id: Long) {
        dao.deleteById(id)
    }

    suspend fun clearUnsaved() {
        dao.clearUnsaved()
    }

    suspend fun clearAll() {
        dao.clearAll()
    }
}
