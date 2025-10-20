package com.expertpos.app.data.dao

import android.content.ContentValues
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.Receipt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * ReceiptDao - SQLite Implementation
 */
class ReceiptDao(private val dbHelper: POSDatabaseHelper) {

    // ===================================================================
    // READ OPERATIONS
    // ===================================================================
    
    /** Get receipt by ID */
    fun getReceiptById(receiptId: Long): Receipt? {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        return try {
            val query = "SELECT * FROM receipts WHERE id = ? LIMIT 1"
            cursor = db.rawQuery(query, arrayOf(receiptId.toString()))
            
            if (cursor.moveToFirst()) {
                cursorToReceipt(cursor)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            cursor?.close()
        }
    }
    
    /** Get receipt for sale */
    fun getReceiptForSale(saleId: Long): Receipt? {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        return try {
            val query = "SELECT * FROM receipts WHERE sale_id = ? LIMIT 1"
            cursor = db.rawQuery(query, arrayOf(saleId.toString()))
            
            if (cursor.moveToFirst()) {
                cursorToReceipt(cursor)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            cursor?.close()
        }
    }
    
    /** Get all receipts by date */
    fun getReceiptsByDate(date: String, sysNo: Long): Flow<List<Receipt>> = flow {
        val receipts = mutableListOf<Receipt>()
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        try {
            val query = """
                SELECT * FROM receipts 
                WHERE sys_no = ? AND date(created_at) = ?
                ORDER BY created_at DESC
            """
            cursor = db.rawQuery(query, arrayOf(sysNo.toString(), date))
            
            while (cursor.moveToNext()) {
                receipts.add(cursorToReceipt(cursor))
            }
            emit(receipts)
        } catch (e: Exception) {
            emit(emptyList())
        } finally {
            cursor?.close()
        }
    }

    // ===================================================================
    // WRITE OPERATIONS
    // ===================================================================
    
    /** Insert receipt */
    fun insertReceipt(receipt: Receipt): Long {
        val db = dbHelper.writableDatabase
        return db.insertWithOnConflict(
            "receipts",
            null,
            receiptToContentValues(receipt),
            android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE
        )
    }
    
    /** Update print time */
    fun updatePrintTime(receiptId: Long): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("printed_at", getCurrentTimestamp())
        }
        val whereClause = "id = ?"
        val whereArgs = arrayOf(receiptId.toString())
        
        return db.update("receipts", values, whereClause, whereArgs)
    }

    // ===================================================================
    // HELPER METHODS
    // ===================================================================
    
    private fun cursorToReceipt(cursor: android.database.Cursor): Receipt {
        return Receipt(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
            saleId = cursor.getLong(cursor.getColumnIndexOrThrow("sale_id")),
            receiptNumber = cursor.getString(cursor.getColumnIndexOrThrow("receipt_number")) ?: "",
            content = cursor.getString(cursor.getColumnIndexOrThrow("content")) ?: "",
            header = cursor.getString(cursor.getColumnIndexOrThrow("header")),
            footer = cursor.getString(cursor.getColumnIndexOrThrow("footer")),
            logoPath = cursor.getString(cursor.getColumnIndexOrThrow("logo_path")),
            printedAt = cursor.getString(cursor.getColumnIndexOrThrow("printed_at")),
            printerType = cursor.getString(cursor.getColumnIndexOrThrow("printer_type")) ?: "thermal",
            sysNo = cursor.getLong(cursor.getColumnIndexOrThrow("sys_no")),
            createdAt = cursor.getString(cursor.getColumnIndexOrThrow("created_at")) ?: ""
        )
    }
    
    private fun receiptToContentValues(receipt: Receipt): ContentValues {
        return ContentValues().apply {
            put("id", receipt.id)
            put("sale_id", receipt.saleId)
            put("receipt_number", receipt.receiptNumber)
            put("content", receipt.content)
            put("header", receipt.header)
            put("footer", receipt.footer)
            put("logo_path", receipt.logoPath)
            put("printed_at", receipt.printedAt)
            put("printer_type", receipt.printerType)
            put("sys_no", receipt.sysNo)
            put("created_at", receipt.createdAt)
        }
    }
    
    private fun getCurrentTimestamp(): String {
        return java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
            .format(java.util.Date())
        }
    
    fun close() {
        dbHelper.close()
    }
}