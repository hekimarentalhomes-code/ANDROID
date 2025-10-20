package com.expertpos.app.data.entity

/**
 * SaleItem Entity - Line items in a sale
 */
data class SaleItem(
    /** Primary Key */
    val id: Long = 0L,
    
    /** Sale ID (foreign key) */
    val saleId: Long,
    
    /** Product ID (foreign key) */
    val productId: Long,
    
    /** Quantity sold */
    val quantity: Double,
    
    /** Unit price */
    val unitPrice: Double,
    
    /** Subtotal (quantity * unitPrice) */
    val subtotal: Double = quantity * unitPrice,
    
    /** Discount on item */
    val discount: Double = 0.0,
    
    /** Tax on item */
    val tax: Double = 0.0,
    
    /** System number */
    val sysNo: Long,
    
    /** Created timestamp */
    val createdAt: String = getCurrentTimestamp()
) {
    companion object {
        private fun getCurrentTimestamp(): String {
            return java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
                .format(java.util.Date())
        }
    }
}
