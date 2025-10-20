package com.expertpos.app.data.entity

/**
 * ApiConfig Entity - API Configuration
 */
data class ApiConfig(
    /** Primary Key */
    val id: Long = 0L,
    
    /** API Base URL */
    val baseUrl: String,
    
    /** API Key */
    val apiKey: String,
    
    /** M-Pesa Consumer Key */
    val mpesaConsumerKey: String? = null,
    
    /** M-Pesa Consumer Secret */
    val mpesaConsumerSecret: String? = null,
    
    /** M-Pesa Shortcode */
    val mpesaShortcode: String? = null,
    
    /** M-Pesa Passkey */
    val mpesaPasskey: String? = null,
    
    /** Cloud sync enabled */
    val cloudSyncEnabled: Boolean = false,
    
    /** Last sync timestamp */
    val lastSync: String? = null,
    
    /** Sync interval (minutes) */
    val syncInterval: Int = 30,
    
    /** System number */
    val sysNo: Long,
    
    /** Updated timestamp */
    val updatedAt: String = getCurrentTimestamp()
) {
    companion object {
        private fun getCurrentTimestamp(): String {
            return java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
                .format(java.util.Date())
        }
    }
}