package com.expertpos.app.data.entity

/**
 * Receipt Entity - POS Receipts
 */
data class Receipt(
    /** Primary Key */
    val id: Long = 0L,
    
    /** Sale ID (foreign key) */
    val saleId: Long,
    
    /** Receipt number (unique) */
    val receiptNumber: String,
    
    /** Receipt content (text or HTML) */
    val content: String,
    
    /** Header text */
    val header: String? = null,
    
    /** Footer text */
    val footer: String? = null,
    
    /** Logo path */
    val logoPath: String? = null,
    
    /** Printed timestamp */
    val printedAt: String? = null,
    
    /** Printer type (thermal, a4, pdf) */
    val printerType: String = "thermal",
    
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