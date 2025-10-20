package com.expertpos.app.data.entity

/**
 * CartItem Entity - Temporary shopping cart items
 */
data class CartItem(
    /** Primary Key */
    val id: Long = 0L,
    
    /** Product ID (foreign key) */
    val productId: Long,
    
    /** Product name (for display if product deleted) */
    val productName: String,
    
    /** Product code/barcode */
    val productCode: String,
    
    /** Product image path */
    val productImage: String? = null,
    
    /** Quantity in cart */
    val quantity: Double = 1.0,
    
    /** Unit price */
    val unitPrice: Double,
    
    /** Discount on item */
    val discount: Double = 0.0,
    
    /** Subtotal */
    val subtotal: Double = 0.0,
    
    /** User ID (who added to cart) */
    val userId: Long,
    
    /** System number */
    val sysNo: Long,
    
    /** Created timestamp */
    val createdAt: String = getCurrentTimestamp(),
    
    /** Updated timestamp */
    val updatedAt: String? = null
) {
    companion object {
        private fun getCurrentTimestamp(): String {
            return java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
                .format(java.util.Date())
        }
    }
}