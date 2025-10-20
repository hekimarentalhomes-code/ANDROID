package com.expertpos.app.data.repository

import android.content.Context
import com.expertpos.app.data.dao.ReceiptDao
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.Receipt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ReceiptRepository(private val context: Context) {
    private val dbHelper = POSDatabaseHelper.getInstance(context)
    private val receiptDao = ReceiptDao(dbHelper)

    // ===================================================================
    // RECEIPT OPERATIONS
    // ===================================================================
    
    suspend fun getReceiptById(receiptId: Long): Receipt? = withContext(Dispatchers.IO) {
        receiptDao.getReceiptById(receiptId)
    }
    
    suspend fun getReceiptForSale(saleId: Long): Receipt? = withContext(Dispatchers.IO) {
        receiptDao.getReceiptForSale(saleId)
    }
    
    fun getReceiptsByDate(date: String, sysNo: Long) = receiptDao.getReceiptsByDate(date, sysNo)
    
    suspend fun saveReceipt(receipt: Receipt): Long = withContext(Dispatchers.IO) {
        receiptDao.insertReceipt(receipt)
    }
    
    suspend fun updatePrintTime(receiptId: Long): Boolean = withContext(Dispatchers.IO) {
        receiptDao.updatePrintTime(receiptId) > 0
    }

    fun close() {
        receiptDao.close()
    }
}