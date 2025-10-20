package com.expertpos.app.data.repository

import android.content.Context
import com.expertpos.app.data.dao.SaleDao
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.Sale
import com.expertpos.app.data.entity.SaleItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SaleRepository(private val context: Context) {
    private val dbHelper = POSDatabaseHelper.getInstance(context)
    private val saleDao = SaleDao(dbHelper)

    // ===================================================================
    // SALE OPERATIONS
    // ===================================================================
    
    suspend fun getSaleById(saleId: Long): Sale? = withContext(Dispatchers.IO) {
        saleDao.getSaleById(saleId)
    }
    
    suspend fun getSaleByReference(reference: String): Sale? = withContext(Dispatchers.IO) {
        saleDao.getSaleByReference(reference)
    }
    
    fun getSalesByDate(startDate: String, endDate: String, sysNo: Long) = saleDao.getSalesByDate(startDate, endDate, sysNo)
    
    suspend fun getSaleItems(saleId: Long): List<SaleItem> = withContext(Dispatchers.IO) {
        saleDao.getSaleItems(saleId)
    }
    
    suspend fun getDailySales(date: String, sysNo: Long): Double = withContext(Dispatchers.IO) {
        saleDao.getDailySales(date, sysNo)
    }
    
    suspend fun createSale(sale: Sale, items: List<SaleItem>): Long = withContext(Dispatchers.IO) {
        saleDao.createSale(sale, items)
    }
    
    suspend fun updateSaleStatus(saleId: Long, status: String, paidAmount: Double? = null): Boolean = 
        withContext(Dispatchers.IO) {
            saleDao.updateSaleStatus(saleId, status, paidAmount) > 0
        }
    
    suspend fun addSaleItem(item: SaleItem): Long = withContext(Dispatchers.IO) {
        saleDao.addSaleItem(item)
    }
    
    suspend fun removeSaleItem(itemId: Long, productId: Long, quantity: Double): Boolean = 
        withContext(Dispatchers.IO) {
            saleDao.removeSaleItem(itemId, productId, quantity) > 0
        }
    
    suspend fun cancelSale(saleId: Long): Boolean = withContext(Dispatchers.IO) {
        saleDao.cancelSale(saleId)
    }

    fun close() {
        saleDao.close()
    }
}