package com.expertpos.app.data.repository

import android.content.Context
import com.expertpos.app.data.dao.StockDao
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.Stock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StockRepository(private val context: Context) {
    private val dbHelper = POSDatabaseHelper.getInstance(context)
    private val stockDao = StockDao(dbHelper)

    // ===================================================================
    // STOCK OPERATIONS
    // ===================================================================
    
    fun getStockHistory(productId: Long, sysNo: Long) = stockDao.getStockHistory(productId, sysNo)
    
    suspend fun getCurrentStock(productId: Long): Double = withContext(Dispatchers.IO) {
        stockDao.getCurrentStock(productId)
    }
    
    suspend fun getLowStockProducts(sysNo: Long): List<Product> = withContext(Dispatchers.IO) {
        stockDao.getLowStockProducts(sysNo)
    }
    
    suspend fun addStock(stock: Stock): Long = withContext(Dispatchers.IO) {
        stockDao.addStock(stock)
    }
    
    suspend fun stockTake(productId: Long, countedQuantity: Double, performedBy: Long, sysNo: Long): Long = 
        withContext(Dispatchers.IO) {
            stockDao.stockTake(productId, countedQuantity, performedBy, sysNo)
        }

    fun close() {
        stockDao.close()
    }
}