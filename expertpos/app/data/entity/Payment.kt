package com.expertpos.app.data.entity

/**
 * Payment Entity - Payment transactions
 */
data class Payment(
    /** Primary Key */
    val id: Long = 0L,
    
    /** Sale ID (foreign key) */
    val saleId: Long,
    
    /** Payment reference/transaction ID */
    val reference: String,
    
    /** Payment method (cash, mpesa, card, bank, credit) */
    val method: String,
    
    /** Payment amount */
    val amount: Double,
    
    /** Payment status (pending, completed, failed, refunded) */
    val status: String = "completed",
    
    /** Payment notes/details */
    val notes: String? = null,
    
    /** M-Pesa/Transaction details */
    val transactionDetails: String? = null,
    
    /** Payment timestamp */
    val paidAt: String = getCurrentTimestamp(),
    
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