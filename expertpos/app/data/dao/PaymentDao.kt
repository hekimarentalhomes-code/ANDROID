package com.expertpos.app.data.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.Payment
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * PaymentDao - SQLite Implementation
 */
class PaymentDao(private val dbHelper: POSDatabaseHelper) {

    // ===================================================================
    // READ OPERATIONS
    // ===================================================================
    
    /**
     * Get payment by ID
     */
    fun getPaymentById(paymentId: Long): Payment? {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        return try {
            val query = "SELECT * FROM payments WHERE payment_id = ? LIMIT 1"
            cursor = db.rawQuery(query, arrayOf(paymentId.toString()))
            
            if (cursor.moveToFirst()) {
                cursorToPayment(cursor)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            cursor?.close()
        }
    }
    
    /**
     * Get all payments for sale
     */
    fun getPaymentsForSale(saleId: Long): List<Payment> {
        val payments = mutableListOf<Payment>()
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        try {
            val query = "SELECT * FROM payments WHERE sale_id = ? ORDER BY processed_at DESC"
            cursor = db.rawQuery(query, arrayOf(saleId.toString()))
            
            while (cursor.moveToNext()) {
                payments.add(cursorToPayment(cursor))
            }
        } finally {
            cursor?.close()
        }
        
        return payments
    }
    
    /**
     * Get total paid for sale
     */
    fun getTotalPaid(saleId: Long): Double {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        return try {
            val query = "SELECT SUM(amount) FROM payments WHERE sale_id = ? AND status = 'completed'"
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
    
    /**
     * Get payment methods (hardcoded or from table)
     */
    fun getPaymentMethods(sysNo: Long): Flow<List<String>> = flow {
        emit(listOf("cash", "visa", "mpesa", "bank_transfer"))
    }

    // ===================================================================
    // WRITE OPERATIONS
    // ===================================================================
    
    /**
     * Insert payment
     */
    fun insertPayment(payment: Payment): Long {
        val db = dbHelper.writableDatabase
        return db.insertWithOnConflict(
            "payments",
            null,
            paymentToContentValues(payment),
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }
    
    /**
     * Update payment status
     */
    fun updatePaymentStatus(paymentId: Long, status: String): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("status", status)
        }
        val whereClause = "payment_id = ?"
        val whereArgs = arrayOf(paymentId.toString())
        
        return db.update("payments", values, whereClause, whereArgs)
    }
    
    /**
     * Refund payment
     */
    fun refundPayment(paymentId: Long, refundAmount: Double): Boolean {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("status", "refunded")
            put("amount", refundAmount * -1) // Negative for refund
            put("notes", "Refunded on ${getCurrentTimestamp()}")
        }
        val whereClause = "payment_id = ?"
        val whereArgs = arrayOf(paymentId.toString())
        
        return db.update("payments", values, whereClause, whereArgs) > 0
    }

    // ===================================================================
    // HELPER METHODS
    // ===================================================================
    
    private fun cursorToPayment(cursor: android.database.Cursor): Payment {
        return Payment(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("payment_id")),
            saleId = cursor.getLong(cursor.getColumnIndexOrThrow("sale_id")),
            reference = cursor.getString(cursor.getColumnIndexOrThrow("reference")),
            method = cursor.getString(cursor.getColumnIndexOrThrow("method")) ?: "",
            amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount")),
            status = cursor.getString(cursor.getColumnIndexOrThrow("status")) ?: "pending",
            notes = cursor.getString(cursor.getColumnIndexOrThrow("notes")),
            transactionDetails = cursor.getString(cursor.getColumnIndexOrThrow("transaction_details")),
            processedBy = cursor.getLong(cursor.getColumnIndexOrThrow("processed_by")),
            processedAt = cursor.getString(cursor.getColumnIndexOrThrow("processed_at")) ?: "",
            sysNo = cursor.getLong(cursor.getColumnIndexOrThrow("sys_no"))
        )
    }
    
    private fun paymentToContentValues(payment: Payment): ContentValues {
        return ContentValues().apply {
            put("payment_id", payment.id)
            put("sale_id", payment.saleId)
            put("reference", payment.reference)
            put("method", payment.method)
            put("amount", payment.amount)
            put("status", payment.status)
            put("notes", payment.notes)
            put("transaction_details", payment.transactionDetails)
            put("processed_by", payment.processedBy)
            put("processed_at", payment.processedAt)
            put("sys_no", payment.sysNo)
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