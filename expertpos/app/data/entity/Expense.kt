package com.expertpos.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val expenseId: Int = 0,
    val expenseType: String,
    val amount: Double,
    val description: String?,
    val expenseDate: Long = System.currentTimeMillis(),
    val sysNo: Int
)
