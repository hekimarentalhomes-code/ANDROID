package com.expertpos.app.data.repository

import android.content.Context
import com.expertpos.app.data.dao.CartDao
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.CartItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CartRepository(private val context: Context) {
    private val dbHelper = POSDatabaseHelper.getInstance(context)
    private val cartDao = CartDao(dbHelper)

    // ===================================================================
    // CART OPERATIONS
    // ===================================================================
    
    fun getCartItems(userId: Long, sysNo: Long) = cartDao.getCartItems(userId, sysNo)
    
    suspend fun getCartItemById(cartItemId: Long): CartItem? = withContext(Dispatchers.IO) {
        cartDao.getCartItemById(cartItemId)
    }
    
    suspend fun getCartItemByProduct(productId: Long, userId: Long): CartItem? = 
        withContext(Dispatchers.IO) {
            cartDao.getCartItemByProduct(productId, userId)
        }
    
    suspend fun getCartTotal(userId: Long, sysNo: Long): Double = withContext(Dispatchers.IO) {
        cartDao.getCartTotal(userId, sysNo)
    }
    
    suspend fun getCartItemCount(userId: Long, sysNo: Long): Int = withContext(Dispatchers.IO) {
        cartDao.getCartItemCount(userId, sysNo)
    }
    
    suspend fun addToCart(cartItem: CartItem): Long = withContext(Dispatchers.IO) {
        cartDao.addToCart(cartItem)
    }
    
    suspend fun updateCartItemQuantity(cartItemId: Long, quantity: Double): Boolean = 
        withContext(Dispatchers.IO) {
            cartDao.updateCartItemQuantity(cartItemId, quantity) > 0
        }
    
    suspend fun updateCartItem(item: CartItem): Boolean = withContext(Dispatchers.IO) {
        cartDao.updateCartItem(item) > 0
    }
    
    suspend fun removeFromCart(cartItemId: Long): Boolean = withContext(Dispatchers.IO) {
        cartDao.removeFromCart(cartItemId) > 0
    }
    
    suspend fun clearCart(userId: Long, sysNo: Long): Boolean = withContext(Dispatchers.IO) {
        cartDao.clearCart(userId, sysNo) > 0
    }

    fun close() {
        cartDao.close()
    }
}