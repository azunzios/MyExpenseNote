package com.example.myexpensenote.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ExpenseType {
    EXPENSE,  // Pengeluaran
    INCOME    // Pendapatan
}

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val profileId: Long,
    val title: String,
    val amount: Double,
    val type: String = ExpenseType.EXPENSE.name, // Default: Pengeluaran
    val timestamp: Long = System.currentTimeMillis()
)