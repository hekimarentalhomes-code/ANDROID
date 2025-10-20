package com.expertpos.app.data.dao

import android.content.ContentValues
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.Sale
import com.expertpos.app.data.entity.SaleItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * SaleDao - SQLite Implementation
 */
class SaleDao(private val dbHelper: POSDatabaseHelper) {

    // ===================================================================
    // READ OPERATIONS
    // ===================================================================
    
    /** Get sale by ID */
    fun getSaleById(saleId: Long): Sale? {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        return try {
            val query = "SELECT * FROM sales WHERE id = ? LIMIT 1"
            cursor = db.rawQuery(query, arrayOf(saleId.toString()))
            
            if (cursor.moveToFirst()) {
                cursorToSale(cursor)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            cursor?.close()
        }
    }
    
    /** Get sale by reference */
    val query = "SELECT * FROM sales WHERE reference = ? LIMIT 1"
    cursor = db.rawQuery(query, arrayOf(reference))
    
    if (cursor.moveToFirst()) {
        cursorToSale(cursor)
    } else {
        null
    }
} catch (e: Exception) {
    null
} finally {
    cursor?.close()
}
    }
    
    /** Get all sales by date range */
    fun getSalesByDate(startDate: String, endDate: String, sysNo: Long): Flow<List<Sale>> = flow {
        val sales = mutableListOf<Sale>()
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        try {
            val query = """
                SELECT * FROM sales 
                WHERE sys_no = ? AND created_at BETWEEN ? AND ?
                ORDER BY created_at DESC
            """
            cursor = db.rawQuery(query, arrayOf(sysNo.toString(), startDate, endDate))
            
            while (cursor.moveToNext()) {
                sales.add(cursorToSale(cursor))
            }
            emit(sales)
        } catch (e: Exception) {
            emit(emptyList())
        } finally {
            cursor?.close()
        }
    }
    
    /** Get sale items */
    fun getSaleItems(saleId: Long): List<SaleItem> {
        val items = mutableListOf<SaleItem>()
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        try {
            val query = "SELECT * FROM sale_items WHERE sale_id = ? ORDER BY id ASC"
            cursor = db.rawQuery(query, arrayOf(saleId.toString()))
            
            while (cursor.moveToNext()) {
                items.add(cursorToSaleItem(cursor))
            }
        } finally {
            cursor?.close()
        }
        
        return items
    }
    
    /** Get daily sales total */
    fun getDailySales(date: String, sysNo: Long): Double {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        return try {
            val query = """
                SELECT SUM(total_amount) FROM sales 
                WHERE sys_no = ? AND date(created_at) = ? AND status = 'completed'
            """
            cursor = db.rawQuery(query, arrayOf(sysNo.toString(), date))
            
            if (cursor.moveToFirst()) {
                cursor.getDouble(0)
            } else {
                0.0
            }
        } finally {
            cursor?.close()
        }
    }

    // ===================================================================
    // WRITE OPERATIONS
    // ===================================================================
    
    /** Create new sale (transaction) */
    fun createSale(sale: Sale, items: List<SaleItem>): Long {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            // Insert sale
            val saleId = db.insertWithOnConflict(
                "sales",
                null,
                saleToContentValues(sale),
                android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE
            )
            
            // Insert items
            for (item in items) {
                val values = saleItemToContentValues(item.copy(saleId = saleId))
                db.insert("sale_items", null, values)
                
                // Update stock
                updateProductStock(item.productId, -item.quantity)
            }
            
            db.setTransactionSuccessful()
            return saleId
        } finally {
            db.endTransaction()
        }
    }
    
    /** Update sale status */
    fun updateSaleStatus(saleId: Long, status: String, paidAmount: Double? = null): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("status", status)
            if (paidAmount != null) put("paid_amount", paidAmount)
            put("updated_at", getCurrentTimestamp())
        }
        val whereClause = "id = ?"
        val whereArgs = arrayOf(saleId.toString())
        
        return db.update("sales", values, whereClause, whereArgs)
    }
    
    /** Add sale item */
    fun addSaleItem(item: SaleItem): Long {
        val db = dbHelper.writableDatabase
        val id = db.insert("sale_items", null, saleItemToContentValues(item))
        
        // Update stock
        updateProductStock(item.productId, -item.quantity)
        
        // Update sale total
        updateSaleTotal(item.saleId)
        
        return id
    }
    
    /** Remove sale item */
    fun removeSaleItem(itemId: Long, productId: Long, quantity: Double): Int {
        val db = dbHelper.writableDatabase
        val whereClause = "id = ?"
        val whereArgs = arrayOf(itemId.toString())
        
        val rows = db.delete("sale_items", whereClause, whereArgs)
        
        // Restore stock
        updateProductStock(productId, quantity)
        
        // Update sale total
        updateSaleTotal(itemId) // Need saleId - adjust accordingly
        
        return rows
    }
    
    /** Cancel sale (refund stock) */
    fun cancelSale(saleId: Long): Boolean {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            // Get items
            val items = getSaleItems(saleId)
            
            // Restore stock
            for (item in items) {
                updateProductStock(item.productId, item.quantity)
            }
            
            // Update status
            updateSaleStatus(saleId, "cancelled")
            
            db.setTransactionSuccessful()
            return true
        } finally {
            db.endTransaction()
        }
    }

    // ===================================================================
    // HELPER METHODS
    // ===================================================================
    
    private fun cursorToSale(cursor: android.database.Cursor): Sale {
        return Sale(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
            reference = cursor.getString(cursor.getColumnIndexOrThrow("reference")) ?: "",
            customerId = getNullableLong(cursor, "customer_id"),
            userId = cursor.getLong(cursor.getColumnIndexOrThrow("user_id")),
            shopId = cursor.getLong(cursor.getColumnIndexOrThrow("shop_id")),
            totalAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("total_amount")),
            paidAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("paid_amount")),
            discount = cursor.getDouble(cursor.getColumnIndexOrThrow("discount")),
            tax = cursor.getDouble(cursor.getColumnIndexOrThrow("tax")),
            paymentMethod = cursor.getString(cursor.getColumnIndexOrThrow("payment_method")) ?: "cash",
            status = cursor.getString(cursor.getColumnIndexOrThrow("status")) ?: "pending",
            notes = cursor.getString(cursor.getColumnIndexOrThrow("notes")),
            sysNo = cursor.getLong(cursor.getColumnIndexOrThrow("sys_no")),
            createdAt = cursor.getString(cursor.getColumnIndexOrThrow("created_at")) ?: "",
            updatedAt = getStringOrNull(cursor, "updated_at")
        )
    }
    
    private fun cursorToSaleItem(cursor: android.database.Cursor): SaleItem {
        return SaleItem(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
            saleId = cursor.getLong(cursor.getColumnIndexOrThrow("sale_id")),
            productId = cursor.getLong(cursor.getColumnIndexOrThrow("product_id")),
            quantity = cursor.getDouble(cursor.getColumnIndexOrThrow("quantity")),
            unitPrice = cursor.getDouble(cursor.getColumnIndexOrThrow("unit_price")),
            discount = cursor.getDouble(cursor.getColumnIndexOrThrow("discount")),
            tax = cursor.getDouble(cursor.getColumnIndexOrThrow("tax")),
            sysNo = cursor.getLong(cursor.getColumnIndexOrThrow("sys_no")),
            createdAt = cursor.getString(cursor.getColumnIndexOrThrow("created_at")) ?: ""
        )
    }
    
    private fun saleToContentValues(sale: Sale): ContentValues {
        return ContentValues().apply {
            put("id", sale.id)
            put("reference", sale.reference)
            put("customer_id", sale.customerId)
            put("user_id", sale.userId)
            put("shop_id", sale.shopId)
            put("total_amount", sale.totalAmount)
            put("paid_amount", sale.paidAmount)
            put("discount", sale.discount)
            put("tax", sale.tax)
            put("payment_method", sale.paymentMethod)
            put("status", sale.status)
            put("notes", sale.notes)
            put("sys_no", sale.sysNo)
            put("created_at", sale.createdAt)
            put("updated_at", sale.updatedAt)
        }
    }
    
    private fun saleItemToContentValues(item: SaleItem): ContentValues {
        return ContentValues().apply {
            put("id", item.id)
            put("sale_id", item.saleId)
            put("product_id", item.productId)
            put("quantity", item.quantity)
            put("unit_price", item.unitPrice)
            put("discount", item.discount)
            put("tax", item.tax)
            put("sys_no", item.sysNo)
            put("created_at", item.createdAt)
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
    
    private fun updateSaleTotal(saleId: Long) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("total_amount", getSaleSubtotal(saleId))
            put("updated_at", getCurrentTimestamp())
        }
        val whereClause = "id = ?"
        val whereArgs = arrayOf(saleId.toString())
        
        db.update("sales", values, whereClause, whereArgs)
    }
    
    private fun getSaleSubtotal(saleId: Long): Double {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        return try {
            val query = "SELECT SUM(quantity * unit_price - discount + tax) FROM sale_items WHERE sale_id = ?"
            cursor = db.rawQuery(query, arrayOf(saleId.toString()))
            
            if (cursor.moveToFirst()) {
                cursor.getDouble(0)
            } else {
                0.0
            }
        } finally {
            cursor?.close()
        }
    }
    
    private fun getNullableLong(cursor: android.database.Cursor, columnName: String): Long? {
        val index = cursor.getColumnIndexOrThrow(columnName)
        return if (cursor.isNull(index)) null else cursor.getLong(index)
    }
    
    private fun getStringOrNull(cursor: android.database.Cursor, columnName: String): String? {
        val index = cursor.getColumnIndexOrThrow(columnName)
        return if (cursor.isNull(index)) null else cursor.getString(index)
    }
    
    private fun getCurrentTimestamp(): String {
        return java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
            .format(java.util.Date())
    }
    
    fun close() {
        dbHelper.close()
    }
}