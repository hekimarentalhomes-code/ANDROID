package com.expertpos.app.data.dao

import androidx.room.*
import com.expertpos.app.data.entity.Expense
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses WHERE sysNo = :sysNo ORDER BY expenseDate DESC")
    fun getAllExpenses(sysNo: Int): Flow<List<Expense>>
    
    @Query("SELECT SUM(amount) FROM expenses WHERE sysNo = :sysNo")
    suspend fun getTotalExpenses(sysNo: Int): Double?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense): Long
    
    @Delete
    suspend fun deleteExpense(expense: Expense)
}
