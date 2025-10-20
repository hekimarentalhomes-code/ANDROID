package com.expertpos.app.data.entity

/**
 * Backup Entity - Backup records
 */
data class Backup(
    /** Primary Key */
    val id: Long = 0L,
    
    /** Backup type (full, incremental, data_only) */
    val type: String = "full",
    
    /** Backup file path */
    val filePath: String,
    
    /** Backup size */
    val size: Long = 0L,
    
    /** Is encrypted */
    val isEncrypted: Boolean = false,
    
    /** Backup notes */
    val notes: String? = null,
    
    /** Created timestamp */
    val createdAt: String = getCurrentTimestamp(),
    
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