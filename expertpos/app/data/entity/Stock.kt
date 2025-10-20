package com.expertpos.app.data.entity

/**
 * Stock Entity - Inventory entries
 */
data class Stock(
    /** Primary Key */
    val id: Long = 0L,
    
    /** Product ID (foreign key) */
    val productId: Long,
    
    /** Quantity change */
    val quantity: Double,
    
    /** Operation type (in, out, adjust, take) */
    val operation: String,
    
    /** Reference (purchase order, sale id, etc.) */
    val reference: String? = null,
    
    /** Notes */
    val notes: String? = null,
    
    /** Performed by user ID */
    val performedBy: Long,
    
    /** Stock timestamp */
    val stockAt: String = getCurrentTimestamp(),
    
    /** System number */
    val sysNo: Long
) {
    companion object {
        private fun getCurrentTimestamp(): String {
            return java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
                .format(java.util.Date())
        }
    }
}