package com.expertpos.app.data.repository

import android.content.Context
import com.expertpos.app.data.dao.CategoryDao
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.Category
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CategoryRepository(private val context: Context) {
    private val dbHelper = POSDatabaseHelper.getInstance(context)
    private val categoryDao = CategoryDao(dbHelper)

    // ===================================================================
    // CATEGORY OPERATIONS
    // ===================================================================
    
    suspend fun getCategoryById(categoryId: Long): Category? = withContext(Dispatchers.IO) {
        categoryDao.getCategoryById(categoryId)
    }
    
    fun getAllActiveCategories(sysNo: Long) = categoryDao.getAllActiveCategories(sysNo)
    
    suspend fun getAllCategories(sysNo: Long): List<Category> = withContext(Dispatchers.IO) {
        categoryDao.getAllCategories(sysNo)
    }
    
    suspend fun searchCategories(query: String, sysNo: Long): List<Category> = 
        withContext(Dispatchers.IO) {
            categoryDao.searchCategories(query, sysNo)
        }
    
    suspend fun getSubCategories(parentId: Long, sysNo: Long): List<Category> = 
        withContext(Dispatchers.IO) {
            categoryDao.getSubCategories(parentId, sysNo)
        }
    
    suspend fun saveCategory(category: Category): Long = withContext(Dispatchers.IO) {
        categoryDao.insertCategory(category)
    }
    
    suspend fun updateCategory(category: Category): Int = withContext(Dispatchers.IO) {
        categoryDao.updateCategory(category)
    }
    
    suspend fun deleteCategory(categoryId: Long): Boolean = withContext(Dispatchers.IO) {
        categoryDao.deleteCategory(categoryId) > 0
    }
    
    suspend fun setCategoryActive(categoryId: Long, isActive: Boolean): Boolean = 
        withContext(Dispatchers.IO) {
            categoryDao.setCategoryActive(categoryId, isActive) > 0
        }
    
    suspend fun updateDisplayOrder(categoryId: Long, displayOrder: Int): Boolean = 
        withContext(Dispatchers.IO) {
            categoryDao.updateDisplayOrder(categoryId, displayOrder) > 0
        }
    
    suspend fun bulkInsertCategories(categories: List<Category>): List<Long> = 
        withContext(Dispatchers.IO) {
            categoryDao.insertCategories(categories)
        }
    
    suspend fun getCategoryCount(sysNo: Long): Int = withContext(Dispatchers.IO) {
        categoryDao.getCategoryCount(sysNo)
    }

    fun close() {
        categoryDao.close()
    }
}