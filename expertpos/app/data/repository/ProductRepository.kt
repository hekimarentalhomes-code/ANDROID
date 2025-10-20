package com.expertpos.app.data.repository

import android.content.Context
import com.expertpos.app.data.dao.ProductDao
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProductRepository(private val context: Context) {
    private val dbHelper = POSDatabaseHelper.getInstance(context)
    private val productDao = ProductDao(dbHelper)

    // ===================================================================
    // PRODUCT OPERATIONS
    // ===================================================================
    
    suspend fun getProductById(productId: Long): Product? = withContext(Dispatchers.IO) {
        productDao.getProductById(productId)
    }
    
    suspend fun getProductByCode(code: String): Product? = withContext(Dispatchers.IO) {
        productDao.getProductByCode(code)
    }
    
    fun getAllActiveProducts(sysNo: Long) = productDao.getAllActiveProducts(sysNo)
    
    suspend fun searchProducts(query: String, sysNo: Long): List<Product> = withContext(Dispatchers.IO) {
        productDao.searchProducts(query, sysNo)
    }
    
    suspend fun getProductsByCategory(categoryId: Long, sysNo: Long): List<Product> = 
        withContext(Dispatchers.IO) {
            productDao.getProductsByCategory(categoryId, sysNo)
        }
    
    suspend fun getLowStockProducts(sysNo: Long): List<Product> = withContext(Dispatchers.IO) {
        productDao.getLowStockProducts(sysNo)
    }
    
    suspend fun saveProduct(product: Product): Long = withContext(Dispatchers.IO) {
        productDao.insertProduct(product)
    }
    
    suspend fun updateStock(productId: Long, quantity: Double, operation: String): Int = 
        withContext(Dispatchers.IO) {
            productDao.updateStock(productId, quantity, operation)
        }
    
    suspend fun updateProduct(product: Product): Int = withContext(Dispatchers.IO) {
        productDao.updateProduct(product)
    }
    
    suspend fun deleteProduct(productId: Long): Boolean = withContext(Dispatchers.IO) {
        productDao.deleteProduct(productId) > 0
    }
    
    suspend fun bulkInsertProducts(products: List<Product>): List<Long> = withContext(Dispatchers.IO) {
        productDao.insertProducts(products)
    }

    fun close() {
        productDao.close()
    }
}