package com.expertpos.app.data.dao

import android.content.ContentValues
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.Stock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * StockDao - SQLite Implementation
 */
class StockDao(private val dbHelper: POSDatabaseHelper) {

    // ===================================================================
    // READ OPERATIONS
    // ===================================================================
    
    /** Get stock history for product */
    fun getStockHistory(productId: Long, sysNo: Long): Flow<List<Stock>> = flow {
        val stock = mutableListOf<Stock>()
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        try {
            val query = """
                SELECT * FROM stock 
                WHERE product_id = ? AND sys_no = ? 
                ORDER BY stock_at DESC
            """
            cursor = db.rawQuery(query, arrayOf(productId.toString(), sysNo.toString()))
            
            while (cursor.moveToNext()) {
                stock.add(cursorToStock(cursor))
            }
            emit(stock)
        } catch (e: Exception) {
            emit(emptyList())
        } finally {
            cursor?.close()
        }
    }
    
    /** Get current stock for product */
    fun getCurrentStock(productId: Long): Double {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        return try {
            val query = "SELECT SUM(quantity) FROM stock WHERE product_id = ?"
            cursor = db.rawQuery(query, arrayOf(productId.toString()))
            
            if (cursor.moveToFirst()) {
                cursor.getDouble(0)
            } else {
                0.0
            }
        } finally {
            cursor?.close()
        }
    }
    
    /** Get low stock products */
    fun getLowStockProducts(sysNo: Long): List<Product> {
        // Use ProductDao or query join
        // Assume ProductDao.getLowStockProducts(sysNo)
        return emptyList() // Implement as per previous ProductDao
    }

    // ===================================================================
    // WRITE OPERATIONS
    // ===================================================================
    
    /** Add stock entry (updates product stock) */
    fun addStock(stock: Stock): Long {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            val id = db.insertWithOnConflict(
                "stock",
                null,
                stockToContentValues(stock),
                android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE
            )
            
            // Update product stock
            updateProductStock(stock.productId, stock.quantity)
            
            db.setTransactionSuccessful()
            return id
        } finally {
            db.endTransaction()
        }
    }
    
    /** Perform stock take */
    fun stockTake(productId: Long, countedQuantity: Double, performedBy: Long, sysNo: Long): Long {
        val currentStock = getCurrentStock(productId)
        val adjustment = countedQuantity - currentStock
        
        val stock = Stock(
            id = 0L,
            productId = productId,
            quantity = adjustment,
            operation = "take",
            notes = "Stock take adjustment",
            performedBy = performedBy,
            sysNo = sysNo
        )
        
        return addStock(stock)
    }

    // ===================================================================
    // HELPER METHODS
    // ===================================================================
    
    private fun cursorToStock(cursor: android.database.Cursor): Stock {
        return Stock(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
            productId = cursor.getLong(cursor.getColumnIndexOrThrow("product_id")),
            quantity = cursor.getDouble(cursor.getColumnIndexOrThrow("quantity")),
            operation = cursor.getString(cursor.getColumnIndexOrThrow("operation")) ?: "",
            reference = cursor.getString(cursor.getColumnIndexOrThrow("reference")),
            notes = cursor.getString(cursor.getColumnIndexOrThrow("notes")),
            performedBy = cursor.getLong(cursor.getColumnIndexOrThrow("performed_by")),
            stockAt = cursor.getString(cursor.getColumnIndexOrThrow("stock_at")) ?: "",
            sysNo = cursor.getLong(cursor.getColumnIndexOrThrow("sys_no"))
        )
    }
    
    private fun stockToContentValues(stock: Stock): ContentValues {
        return ContentValues().apply {
            put("id", stock.id)
            put("product_id", stock.productId)
            put("quantity", stock.quantity)
            put("operation", stock.operation)
            put("reference", stock.reference)
            put("notes", stock.notes)
            put("performed_by", stock.performedBy)
            put("stock_at", stock.stockAt)
            put("sys_no", stock.sysNo)
        }
    }
    
    private fun updateProductStock(productId: Long, quantityDelta: Double) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("stock_quantity", "stock_quantity + $quantityDelta")
            put("updated_at", getCurrentTimestamp())
        }
        val whereClause = "product_id = ?"
        val whereArgs = arrayOf(productId.toString())
        
        db.update("products", values, whereClause, whereArgs)
    }
    
    private fun getCurrentTimestamp(): String {
        return java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
            .format(java.util.Date())
        }
    
    fun close() {
        dbHelper.close()
    }
}