package com.expertpos.app.data.repository

import android.content.Context
import com.expertpos.app.data.dao.PaymentDao
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.Payment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PaymentRepository(private val context: Context) {
    private val dbHelper = POSDatabaseHelper.getInstance(context)
    private val paymentDao = PaymentDao(dbHelper)

    // ===================================================================
    // PAYMENT OPERATIONS
    // ===================================================================
    
    suspend fun getPaymentById(paymentId: Long): Payment? = withContext(Dispatchers.IO) {
        paymentDao.getPaymentById(paymentId)
    }
    
    suspend fun getPaymentsForSale(saleId: Long): List<Payment> = withContext(Dispatchers.IO) {
        paymentDao.getPaymentsForSale(saleId)
    }
    
    suspend fun getTotalPaid(saleId: Long): Double = withContext(Dispatchers.IO) {
        paymentDao.getTotalPaid(saleId)
    }
    
    fun getPaymentMethods(sysNo: Long) = paymentDao.getPaymentMethods(sysNo)
    
    suspend fun recordPayment(payment: Payment): Long = withContext(Dispatchers.IO) {
        paymentDao.insertPayment(payment)
    }
    
    suspend fun updatePaymentStatus(paymentId: Long, status: String): Boolean = withContext(Dispatchers.IO) {
        paymentDao.updatePaymentStatus(paymentId, status) > 0
    }
    
    suspend fun refundPayment(paymentId: Long, refundAmount: Double): Boolean = withContext(Dispatchers.IO) {
        paymentDao.refundPayment(paymentId, refundAmount)
    }

    fun close() {
        paymentDao.close()
    }
}