package com.expertpos.app.data.dao

import android.content.ContentValues
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * CategoryDao - SQLite Implementation
 */
class CategoryDao(private val dbHelper: POSDatabaseHelper) {

    // ===================================================================
    // READ OPERATIONS
    // ===================================================================
    
    /** Get category by ID */
    fun getCategoryById(categoryId: Long): Category? {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        return try {
            val query = "SELECT * FROM categories WHERE category_id = ? LIMIT 1"
            cursor = db.rawQuery(query, arrayOf(categoryId.toString()))
            
            if (cursor.moveToFirst()) {
                cursorToCategory(cursor)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            cursor?.close()
        }
    }
    
    /** Get all active categories by sysNo */
    fun getAllActiveCategories(sysNo: Long): Flow<List<Category>> = flow {
        val categories = mutableListOf<Category>()
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        try {
            val query = """
                SELECT * FROM categories 
                WHERE sys_no = ? AND is_active = 1 
                ORDER BY display_order ASC, name ASC
            """
            cursor = db.rawQuery(query, arrayOf(sysNo.toString()))
            
            while (cursor.moveToNext()) {
                categories.add(cursorToCategory(cursor))
            }
            emit(categories)
        } catch (e: Exception) {
            emit(emptyList())
        } finally {
            cursor?.close()
        }
    }
    
    /** Get all categories (including inactive) */
    fun getAllCategories(sysNo: Long): List<Category> {
        val categories = mutableListOf<Category>()
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        try {
            val query = "SELECT * FROM categories WHERE sys_no = ? ORDER BY display_order ASC, name ASC"
            cursor = db.rawQuery(query, arrayOf(sysNo.toString()))
            
            while (cursor.moveToNext()) {
                categories.add(cursorToCategory(cursor))
            }
        } finally {
            cursor?.close()
        }
        
        return categories
    }
    
    /** Search categories by name */
    fun searchCategories(query: String, sysNo: Long): List<Category> {
        val categories = mutableListOf<Category>()
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        try {
            val searchQuery = """
                SELECT * FROM categories 
                WHERE sys_no = ? AND is_active = 1 
                AND name LIKE ? 
                ORDER BY display_order ASC, name ASC
            """
            val searchTerm = "%$query%"
            cursor = db.rawQuery(searchQuery, arrayOf(sysNo.toString(), searchTerm))
            
            while (cursor.moveToNext()) {
                categories.add(cursorToCategory(cursor))
            }
        } finally {
            cursor?.close()
        }
        
        return categories
    }
    
    /** Get sub-categories */
    fun getSubCategories(parentId: Long, sysNo: Long): List<Category> {
        val categories = mutableListOf<Category>()
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        try {
            val query = """
                SELECT * FROM categories 
                WHERE parent_id = ? AND sys_no = ? AND is_active = 1
                ORDER BY display_order ASC, name ASC
            """
            cursor = db.rawQuery(query, arrayOf(parentId.toString(), sysNo.toString()))
            
            while (cursor.moveToNext()) {
                categories.add(cursorToCategory(cursor))
            }
        } finally {
            cursor?.close()
        }
        
        return categories
    }
    
    /** Get category count */
    fun getCategoryCount(sysNo: Long): Int {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        return try {
            val query = "SELECT COUNT(*) FROM categories WHERE sys_no = ? AND is_active = 1"
            cursor = db.rawQuery(query, arrayOf(sysNo.toString()))
            
            if (cursor.moveToFirst()) {
                cursor.getInt(0)
            } else {
                0
            }
        } finally {
            cursor?.close()
        }
    }

    // ===================================================================
    // WRITE OPERATIONS
    // ===================================================================
    
    /** Insert or update category */
    fun insertCategory(category: Category): Long {
        val db = dbHelper.writableDatabase
        return db.insertWithOnConflict(
            "categories",
            null,
            categoryToContentValues(category),
            android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE
        )
    }
    
    /** Update category */
    fun updateCategory(category: Category): Int {
        val db = dbHelper.writableDatabase
        val values = categoryToContentValues(category)
        val whereClause = "category_id = ?"
        val whereArgs = arrayOf(category.id.toString())
        
        return db.update("categories", values, whereClause, whereArgs)
    }
    
    /** Delete category (cascade to products?) */
    fun deleteCategory(categoryId: Long): Int {
        val db = dbHelper.writableDatabase
        val whereClause = "category_id = ?"
        val whereArgs = arrayOf(categoryId.toString())
        
        return db.delete("categories", whereClause, whereArgs)
    }
    
    /** Activate/Deactivate category */
    fun setCategoryActive(categoryId: Long, isActive: Boolean): Int {
        val db = dbHelper.writableDatabase
        val values = android.content.ContentValues().apply {
            put("is_active", if (isActive) 1 else 0)
            put("updated_at", getCurrentTimestamp())
        }
        val whereClause = "category_id = ?"
        val whereArgs = arrayOf(categoryId.toString())
        
        return db.update("categories", values, whereClause, whereArgs)
    }
    
    /** Update display order */
    fun updateDisplayOrder(categoryId: Long, displayOrder: Int): Int {
        val db = dbHelper.writableDatabase
        val values = android.content.ContentValues().apply {
            put("display_order", displayOrder)
            put("updated_at", getCurrentTimestamp())
        }
        val whereClause = "category_id = ?"
        val whereArgs = arrayOf(categoryId.toString())
        
        return db.update("categories", values, whereClause, whereArgs)
    }
    
    /** Bulk insert categories */
    fun insertCategories(categories: List<Category>): List<Long> {
        val db = dbHelper.writableDatabase
        val insertedIds = mutableListOf<Long>()
        
        db.beginTransaction()
        try {
            for (category in categories) {
                val id = insertCategory(category)
                insertedIds.add(id)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        
        return insertedIds
    }

    // ===================================================================
    // HELPER METHODS
    // ===================================================================
    
    private fun cursorToCategory(cursor: android.database.Cursor): Category {
        return Category(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("category_id")),
            name = cursor.getString(cursor.getColumnIndexOrThrow("name")) ?: "",
            description = cursor.getString(cursor.getColumnIndexOrThrow("description")),
            parentId = getNullableLong(cursor, "parent_id"),
            shopId = getNullableLong(cursor, "shop_id"),
            imagePath = cursor.getString(cursor.getColumnIndexOrThrow("image_path")),
            isActive = cursor.getInt(cursor.getColumnIndexOrThrow("is_active")) == 1,
            displayOrder = cursor.getInt(cursor.getColumnIndexOrThrow("display_order")),
            sysNo = cursor.getLong(cursor.getColumnIndexOrThrow("sys_no")),
            createdAt = cursor.getString(cursor.getColumnIndexOrThrow("created_at")) ?: "",
            updatedAt = getStringOrNull(cursor, "updated_at")
        )
    }
    
    private fun categoryToContentValues(category: Category): android.content.ContentValues {
        return android.content.ContentValues().apply {
            put("category_id", category.id)
            put("name", category.name)
            put("description", category.description)
            put("parent_id", category.parentId)
            put("shop_id", category.shopId)
            put("image_path", category.imagePath)
            put("is_active", if (category.isActive) 1 else 0)
            put("display_order", category.displayOrder)
            put("sys_no", category.sysNo)
            put("created_at", category.createdAt)
            put("updated_at", category.updatedAt ?: getCurrentTimestamp())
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