package com.expertpos.app.data.dao

import android.content.ContentValues
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.CartItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * CartDao - SQLite Shopping Cart Implementation
 */
class CartDao(private val dbHelper: POSDatabaseHelper) {

    // ===================================================================
    // READ OPERATIONS
    // ===================================================================
    
    /** Get all cart items for user */
    fun getCartItems(userId: Long, sysNo: Long): Flow<List<CartItem>> = flow {
        val items = mutableListOf<CartItem>()
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        try {
            val query = """
                SELECT * FROM cart_items 
                WHERE user_id = ? AND sys_no = ? 
                ORDER BY created_at ASC
            """
            cursor = db.rawQuery(query, arrayOf(userId.toString(), sysNo.toString()))
            
            while (cursor.moveToNext()) {
                items.add(cursorToCartItem(cursor))
            }
            emit(items)
        } catch (e: Exception) {
            emit(emptyList())
        } finally {
            cursor?.close()
        }
    }
    
    /** Get cart item by ID */
    fun getCartItemById(cartItemId: Long): CartItem? {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        return try {
            val query = "SELECT * FROM cart_items WHERE id = ? LIMIT 1"
            cursor = db.rawQuery(query, arrayOf(cartItemId.toString()))
            
            if (cursor.moveToFirst()) {
                cursorToCartItem(cursor)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            cursor?.close()
        }
    }
    
    /** Get cart item by product ID */
    fun getCartItemByProduct(productId: Long, userId: Long): CartItem? {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        return try {
            val query = """
                SELECT * FROM cart_items 
                WHERE product_id = ? AND user_id = ? 
                LIMIT 1
            """
            cursor = db.rawQuery(query, arrayOf(productId.toString(), userId.toString()))
            
            if (cursor.moveToFirst()) {
                cursorToCartItem(cursor)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            cursor?.close()
        }
    }
    
    /** Get cart total */
    fun getCartTotal(userId: Long, sysNo: Long): Double {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        return try {
            val query = """
                SELECT SUM(subtotal - discount) FROM cart_items 
                WHERE user_id = ? AND sys_no = ?
            """
            cursor = db.rawQuery(query, arrayOf(userId.toString(), sysNo.toString()))
            
            if (cursor.moveToFirst() && !cursor.isNull(0)) {
                cursor.getDouble(0)
            } else {
                0.0
            }
        } finally {
            cursor?.close()
        }
    }
    
    /** Get cart item count */
    fun getCartItemCount(userId: Long, sysNo: Long): Int {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        return try {
            val query = """
                SELECT COUNT(*) FROM cart_items 
                WHERE user_id = ? AND sys_no = ?
            """
            cursor = db.rawQuery(query, arrayOf(userId.toString(), sysNo.toString()))
            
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
    
    /** Add item to cart */
    fun addToCart(cartItem: CartItem): Long {
        val db = dbHelper.writableDatabase
        
        // Check if item exists
        val existingItem = getCartItemByProduct(cartItem.productId, cartItem.userId)
        
        return if (existingItem != null) {
            // Update quantity
            val updatedItem = existingItem.copy(
                quantity = existingItem.quantity + cartItem.quantity,
                subtotal = (existingItem.unitPrice * (existingItem.quantity + cartItem.quantity)) - cartItem.discount,
                updatedAt = getCurrentTimestamp()
            )
            updateCartItem(updatedItem)
            existingItem.id
        } else {
            // Insert new item
            db.insertWithOnConflict(
                "cart_items",
                null,
                cartItemToContentValues(cartItem),
                android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE
            )
        }
    }
    
    /** Update cart item quantity */
    fun updateCartItemQuantity(cartItemId: Long, quantity: Double): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("quantity", quantity)
            put("subtotal", getCartItemSubtotal(cartItemId, quantity))
            put("updated_at", getCurrentTimestamp())
        }
        val whereClause = "id = ?"
        val whereArgs = arrayOf(cartItemId.toString())
        
        return db.update("cart_items", values, whereClause, whereArgs)
    }
    
    /** Update cart item */
    fun updateCartItem(item: CartItem): Int {
        val db = dbHelper.writableDatabase
        val values = cartItemToContentValues(item)
        val whereClause = "id = ?"
        val whereArgs = arrayOf(item.id.toString())
        
        return db.update("cart_items", values, whereClause, whereArgs)
    }
    
    /** Remove item from cart */
    fun removeFromCart(cartItemId: Long): Int {
        val db = dbHelper.writableDatabase
        val whereClause = "id = ?"
        val whereArgs = arrayOf(cartItemId.toString())
        
        return db.delete("cart_items", whereClause, whereArgs)
    }
    
    /** Clear entire cart */
    fun clearCart(userId: Long, sysNo: Long): Int {
        val db = dbHelper.writableDatabase
        val whereClause = "user_id = ? AND sys_no = ?"
        val whereArgs = arrayOf(userId.toString(), sysNo.toString())
        
        return db.delete("cart_items", whereClause, whereArgs)
    }

    // ===================================================================
    // HELPER METHODS
    // ===================================================================
    
    private fun cursorToCartItem(cursor: android.database.Cursor): CartItem {
        return CartItem(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
            productId = cursor.getLong(cursor.getColumnIndexOrThrow("product_id")),
            productName = cursor.getString(cursor.getColumnIndexOrThrow("product_name")) ?: "",
            productCode = cursor.getString(cursor.getColumnIndexOrThrow("product_code")) ?: "",
            productImage = cursor.getString(cursor.getColumnIndexOrThrow("product_image")),
            quantity = cursor.getDouble(cursor.getColumnIndexOrThrow("quantity")),
            unitPrice = cursor.getDouble(cursor.getColumnIndexOrThrow("unit_price")),
            discount = cursor.getDouble(cursor.getColumnIndexOrThrow("discount")),
            subtotal = cursor.getDouble(cursor.getColumnIndexOrThrow("subtotal")),
            userId = cursor.getLong(cursor.getColumnIndexOrThrow("user_id")),
            sysNo = cursor.getLong(cursor.getColumnIndexOrThrow("sys_no")),
            createdAt = cursor.getString(cursor.getColumnIndexOrThrow("created_at")) ?: "",
            updatedAt = getStringOrNull(cursor, "updated_at")
        )
    }
    
    private fun cartItemToContentValues(item: CartItem): ContentValues {
        return ContentValues().apply {
            put("id", item.id)
            put("product_id", item.productId)
            put("product_name", item.productName)
            put("product_code", item.productCode)
            put("product_image", item.productImage)
            put("quantity", item.quantity)
            put("unit_price", item.unitPrice)
            put("discount", item.discount)
            put("subtotal", item.subtotal)
            put("user_id", item.userId)
            put("sys_no", item.sysNo)
            put("created_at", item.createdAt)
            put("updated_at", item.updatedAt ?: getCurrentTimestamp())
        }
    }
    
    private fun getCartItemSubtotal(cartItemId: Long, quantity: Double): Double {
        val item = getCartItemById(cartItemId)
        return (item?.unitPrice ?: 0.0) * quantity - (item?.discount ?: 0.0)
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