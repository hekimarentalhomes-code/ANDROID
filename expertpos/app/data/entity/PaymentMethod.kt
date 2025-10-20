package com.expertpos.app.data.entity

/**
 * Payment Entity - Payment transactions
 */
data class Payment(
    /** Primary Key - payment_id */
    val id: Long = 0L,
    
    /** Sale ID (foreign key) */
    val saleId: Long,
    
    /** Payment reference (M-Pesa code, card last4, etc.) */
    val reference: String? = null,
    
    /** Payment method (cash, mpesa, visa, bank_transfer) */
    val method: String,
    
    /** Payment amount */
    val amount: Double,
    
    /** Payment status (pending, completed, failed, refunded) */
    val status: String = "pending",
    
    /** Payment notes */
    val notes: String? = null,
    
    /** Transaction details (JSON or text) */
    val transactionDetails: String? = null,
    
    /** Processed by user ID */
    val processedBy: Long,
    
    /** Processed timestamp */
    val processedAt: String = getCurrentTimestamp(),
    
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