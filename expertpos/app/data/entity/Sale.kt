package com.expertpos.app.data.entity

/**
 * Sale Entity - POS Sales
 */
data class Sale(
    /** Primary Key */
    val id: Long = 0L,
    
    /** Sale reference number (unique) */
    val reference: String,
    
    /** Customer ID (foreign key) */
    val customerId: Long?,
    
    /** Cashier/User ID (foreign key) */
    val userId: Long,
    
    /** Shop ID (foreign key) */
    val shopId: Long,
    
    /** Total amount (calculated) */
    val totalAmount: Double,
    
    /** Paid amount */
    val paidAmount: Double = 0.0,
    
    /** Balance amount (total - paid) */
    val balance: Double = totalAmount - paidAmount,
    
    /** Discount amount */
    val discount: Double = 0.0,
    
    /** Tax amount */
    val tax: Double = 0.0,
    
    /** Payment method (cash, card, mpesa, etc.) */
    val paymentMethod: String = "cash",
    
    /** Sale status (pending, completed, cancelled) */
    val status: String = "pending",
    
    /** Sale notes */
    val notes: String? = null,
    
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