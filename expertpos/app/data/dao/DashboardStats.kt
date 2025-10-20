package com.expertpos.app.data.dao

import android.content.ContentValues
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.DashboardStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * DashboardDao - SQLite Implementation for cached stats
 */
class DashboardDao(private val dbHelper: POSDatabaseHelper) {

    // ===================================================================
    // READ OPERATIONS
    // ===================================================================
    
    /** Get cached dashboard stats */
    fun getDashboardStats(sysNo: Long): Flow<DashboardStats?> = flow {
        emit(getCachedStats(sysNo))
    }

    // ===================================================================
    // WRITE OPERATIONS
    // ===================================================================
    
    /** Cache stats */
    fun cacheDashboardStats(stats: DashboardStats, sysNo: Long): Long {
        val db = dbHelper.writableDatabase
        return db.insertWithOnConflict(
            "dashboard_stats",
            null,
            statsToContentValues(stats),
            android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    // ===================================================================
    // HELPER METHODS
    // ===================================================================
    
    private fun getCachedStats(sysNo: Long): DashboardStats? {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        return try {
            val query = "SELECT * FROM dashboard_stats WHERE sys_no = ? LIMIT 1"
            cursor = db.rawQuery(query, arrayOf(sysNo.toString()))
            
            if (cursor.moveToFirst()) {
                cursorToStats(cursor)
            } else {
                null
            }
        } finally {
            cursor?.close()
        }
    }
    
    private fun cursorToStats(cursor: android.database.Cursor): DashboardStats {
        return DashboardStats(
            dailySales = cursor.getDouble(cursor.getColumnIndexOrThrow("daily_sales")),
            monthlySales = cursor.getDouble(cursor.getColumnIndexOrThrow("monthly_sales")),
            dailyTransactions = cursor.getInt(cursor.getColumnIndexOrThrow("daily_transactions")),
            lowStockCount = cursor.getInt(cursor.getColumnIndexOrThrow("low_stock_count")),
            debtorsCount = cursor.getInt(cursor.getColumnIndexOrThrow("debtors_count")),
            totalCredit = cursor.getDouble(cursor.getColumnIndexOrThrow("total_credit")),
            dailyProfit = cursor.getDouble(cursor.getColumnIndexOrThrow("daily_profit")),
            // topProducts = parseJson(cursor.getString(cursor.getColumnIndexOrThrow("top_products")))
            updatedAt = cursor.getString(cursor.getColumnIndexOrThrow("updated_at")) ?: ""
        )
    }
    
    private fun statsToContentValues(stats: DashboardStats): ContentValues {
        return ContentValues().apply {
            put("daily_sales", stats.dailySales)
            put("monthly_sales", stats.monthlySales)
            put("daily_transactions", stats.dailyTransactions)
            put("low_stock_count", stats.lowStockCount)
            put("debtors_count", stats.debtorsCount)
            put("total_credit", stats.totalCredit)
            put("daily_profit", stats.dailyProfit)
            // put("top_products", serializeJson(stats.topProducts))
            put("updated_at", stats.updatedAt)
        }
    }
    
    fun close() {
        dbHelper.close()
    }
}