package com.expertpos.app.data.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * ProductDao - SQLite Implementation
 */
class ProductDao(private val dbHelper: POSDatabaseHelper) {

    // ===================================================================
    // READ OPERATIONS
    // ===================================================================
    
    /** Get product by ID */
    fun getProductById(productId: Long): Product? {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        return try {
            val query = "SELECT * FROM products WHERE product_id = ? LIMIT 1"
            cursor = db.rawQuery(query, arrayOf(productId.toString()))
            
            if (cursor.moveToFirst()) {
                cursorToProduct(cursor)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            cursor?.close()
        }
    }
    
    /** Get product by barcode/code */
    fun getProductByCode(code: String): Product? {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        return try {
            val query = "SELECT * FROM products WHERE code = ? AND is_active = 1 LIMIT 1"
            cursor = db.rawQuery(query, arrayOf(code))
            
            if (cursor.moveToFirst()) {
                cursorToProduct(cursor)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            cursor?.close()
        }
    }
    
    /** Get all active products by sysNo */
    fun getAllActiveProducts(sysNo: Long): Flow<List<Product>> = flow {
        val products = mutableListOf<Product>()
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        try {
            val query = """
                SELECT * FROM products 
                WHERE sys_no = ? AND is_active = 1 
                ORDER BY name ASC
            """
            cursor = db.rawQuery(query, arrayOf(sysNo.toString()))
            
            while (cursor.moveToNext()) {
                products.add(cursorToProduct(cursor))
            }
            emit(products)
        } catch (e: Exception) {
            emit(emptyList())
        } finally {
            cursor?.close()
        }
    }
    
    /** Search products by name or code */
    fun searchProducts(query: String, sysNo: Long): List<Product> {
        val products = mutableListOf<Product>()
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        try {
            val searchQuery = """
                SELECT * FROM products 
                WHERE sys_no = ? AND is_active = 1 
                AND (name LIKE ? OR code LIKE ?)
                ORDER BY name ASC LIMIT 50
            """
            val searchTerm = "%$query%"
            cursor = db.rawQuery(searchQuery, arrayOf(
                sysNo.toString(), searchTerm, searchTerm
            ))
            
            while (cursor.moveToNext()) {
                products.add(cursorToProduct(cursor))
            }
        } finally {
            cursor?.close()
        }
        
        return products
    }
    
    /** Get products by category */
    fun getProductsByCategory(categoryId: Long, sysNo: Long): List<Product> {
        val products = mutableListOf<Product>()
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        try {
            val query = """
                SELECT * FROM products 
                WHERE category_id = ? AND sys_no = ? AND is_active = 1
                ORDER BY name ASC
            """
            cursor = db.rawQuery(query, arrayOf(categoryId.toString(), sysNo.toString()))
            
            while (cursor.moveToNext()) {
                products.add(cursorToProduct(cursor))
            }
        } finally {
            cursor?.close()
        }
        
        return products
    }
    
    /** Get low stock products */
    fun getLowStockProducts(sysNo: Long): List<Product> {
        val products = mutableListOf<Product>()
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        try {
            val query = """
                SELECT * FROM products 
                WHERE sys_no = ? AND stock_quantity <= min_stock AND stock_quantity > 0
                ORDER BY stock_quantity ASC
            """
            cursor = db.rawQuery(query, arrayOf(sysNo.toString()))
            
            while (cursor.moveToNext()) {
                products.add(cursorToProduct(cursor))
            }
        } finally {
            cursor?.close()
        }
        
        return products
    }

    // ===================================================================
    // WRITE OPERATIONS
    // ===================================================================
    
    /** Insert or update product */
    fun insertProduct(product: Product): Long {
        val db = dbHelper.writableDatabase
        return db.insertWithOnConflict(
            "products",
            null,
            productToContentValues(product),
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }
    
    /** Update product stock */
    fun updateStock(productId: Long, quantity: Double, operation: String): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            when (operation) {
                "add" -> put("stock_quantity", getCurrentStock(productId) + quantity)
                "subtract" -> put("stock_quantity", getCurrentStock(productId) - quantity)
                else -> put("stock_quantity", quantity)
            }
            put("updated_at", getCurrentTimestamp())
        }
        val whereClause = "product_id = ?"
        val whereArgs = arrayOf(productId.toString())
        
        return db.update("products", values, whereClause, whereArgs)
    }
    
    /** Update product details */
    fun updateProduct(product: Product): Int {
        val db = dbHelper.writableDatabase
        val values = productToContentValues(product)
        val whereClause = "product_id = ?"
        val whereArgs = arrayOf(product.id.toString())
        
        return db.update("products", values, whereClause, whereArgs)
    }
    
    /** Delete product */
    fun deleteProduct(productId: Long): Int {
        val db = dbHelper.writableDatabase
        val whereClause = "product_id = ?"
        val whereArgs = arrayOf(productId.toString())
        
        return db.delete("products", whereClause, whereArgs)
    }
    
    /** Bulk insert products */
    fun insertProducts(products: List<Product>): List<Long> {
        val db = dbHelper.writableDatabase
        val insertedIds = mutableListOf<Long>()
        
        db.beginTransaction()
        try {
            for (product in products) {
                val id = insertProduct(product)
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
    
    private fun cursorToProduct(cursor: android.database.Cursor): Product {
        return Product(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("product_id")),
            name = cursor.getString(cursor.getColumnIndexOrThrow("name")) ?: "",
            code = cursor.getString(cursor.getColumnIndexOrThrow("code")) ?: "",
            description = cursor.getString(cursor.getColumnIndexOrThrow("description")),
            categoryId = cursor.getLong(cursor.getColumnIndexOrThrow("category_id")),
            shopId = getNullableLong(cursor, "shop_id"),
            sellingPrice = cursor.getDouble(cursor.getColumnIndexOrThrow("selling_price")),
            costPrice = cursor.getDouble(cursor.getColumnIndexOrThrow("cost_price")),
            stockQuantity = cursor.getDouble(cursor.getColumnIndexOrThrow("stock_quantity")),
            minStock = cursor.getDouble(cursor.getColumnIndexOrThrow("min_stock")),
            unit = cursor.getString(cursor.getColumnIndexOrThrow("unit")) ?: "pcs",
            imagePath = cursor.getString(cursor.getColumnIndexOrThrow("image_path")),
            isActive = cursor.getInt(cursor.getColumnIndexOrThrow("is_active")) == 1,
            sysNo = cursor.getLong(cursor.getColumnIndexOrThrow("sys_no")),
            createdAt = cursor.getString(cursor.getColumnIndexOrThrow("created_at")) ?: "",
            updatedAt = getStringOrNull(cursor, "updated_at")
        )
    }
    
    private fun productToContentValues(product: Product): ContentValues {
        return ContentValues().apply {
            put("product_id", product.id)
            put("name", product.name)
            put("code", product.code)
            put("description", product.description)
            put("category_id", product.categoryId)
            put("shop_id", product.shopId)
            put("selling_price", product.sellingPrice)
            put("cost_price", product.costPrice)
            put("stock_quantity", product.stockQuantity)
            put("min_stock", product.minStock)
            put("unit", product.unit)
            put("image_path", product.imagePath)
            put("is_active", if (product.isActive) 1 else 0)
            put("sys_no", product.sysNo)
            put("created_at", product.createdAt)
            put("updated_at", product.updatedAt ?: getCurrentTimestamp())
        }
    }
    
    private fun getCurrentStock(productId: Long): Double {
        val product = getProductById(productId)
        return product?.stockQuantity ?: 0.0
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