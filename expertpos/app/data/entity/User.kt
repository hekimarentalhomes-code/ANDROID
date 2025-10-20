package com.expertpos.app.data.entity

/**
 * User Entity - Compatible with SQLite UserDao
 * ✅ NO Room annotations needed
 * ✅ Matches SQLite table schema exactly
 */
data class User(
    /** Primary Key - Matches SQLite 'user_id' INTEGER PRIMARY KEY AUTOINCREMENT */
    val id: Long = 0L,  // Changed from 'userId: Int' to 'id: Long'
    
    /** Username - UNIQUE in database */
    val username: String,
    
    /** Full name (nullable) */
    val fullName: String?,
    
    /** Email (nullable) */
    val email: String?,
    
    /** Phone number (nullable) */
    val phone: String?,
    
    /** Hashed password */
    val password: String,
    
    /** User role: admin, manager, supervisor, cashier, superadmin */
    val role: String = "cashier",
    
    /** User status: active, inactive */
    val status: String = "active",
    
    /** Shop ID (nullable foreign key) */
    val shopId: Long?,  // Changed from 'Int?' to 'Long?'
    
    /** Last login timestamp */
    val lastLogin: String? = null,
    
    /** Created timestamp - SQLite DATETIME format */
    val createdAt: String = getCurrentTimestamp(),  // Changed from 'Long'
    
    /** Updated timestamp (nullable) */
    val updatedAt: String? = null,
    
    /** System number - Multi-tenant identifier */
    val sysNo: Long  // Changed from 'Int' to 'Long' to match database
) {
    
    companion object {
        /** Get current timestamp in SQLite format */
        private fun getCurrentTimestamp(): String {
            return java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
                .format(java.util.Date())
        }
    }
}