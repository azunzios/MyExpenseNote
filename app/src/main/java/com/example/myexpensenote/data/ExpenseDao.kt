package com.example.myexpensenote.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses WHERE profileId = :profileId ORDER BY timestamp DESC")
    fun getExpensesByProfile(profileId: Long): Flow<List<Expense>>
    
    @Query("SELECT SUM(amount) FROM expenses WHERE profileId = :profileId")
    fun getTotalExpenseByProfile(profileId: Long): Flow<Double?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense): Long
    
    @Update
    suspend fun updateExpense(expense: Expense)
    
    @Delete
    suspend fun deleteExpense(expense: Expense)
    
    @Query("DELETE FROM expenses WHERE profileId = :profileId")
    suspend fun deleteExpensesByProfile(profileId: Long)
}