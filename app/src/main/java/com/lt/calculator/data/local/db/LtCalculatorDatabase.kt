package com.lt.calculator.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CalculationHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LtCalculatorDatabase : RoomDatabase() {
    abstract fun calculationHistoryDao(): CalculationHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: LtCalculatorDatabase? = null

        fun getInstance(context: Context): LtCalculatorDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LtCalculatorDatabase::class.java,
                    "lt_calculator.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
