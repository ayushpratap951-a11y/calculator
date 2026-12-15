package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculation_history")
data class CalculationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val expression: String,
    val formattedExpression: String,
    val result: String,
    val rawResult: String,
    val timestamp: Long = System.currentTimeMillis()
)
