package com.expertpos.app.data.entity

/**
 * Category Entity - Product Categories
 */
data class Category(
    /** Primary Key */
    val id: Long = 0L,
    
    /** Category name */
    val name: String,
    
    /** Category description */
    val description: String? = null,
    
    /** Parent category ID (for sub-categories) */
    val parentId: Long? = null,
    
    /** Shop ID */
    val shopId: Long? = null,
    
    /** Category image path */
    val imagePath: String? = null,
    
    /** Is active (visible) */
    val isActive: Boolean = true,
    
    /** Display order */
    val displayOrder: Int = 0,
    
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