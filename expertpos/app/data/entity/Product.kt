package com.expertpos.app.data.entity

/**
 * Product Entity - Compatible with SQLite
 */
data class Product(
    /** Primary Key */
    val id: Long = 0L,
    
    /** Product name */
    val name: String,
    
    /** Product code/barcode */
    val code: String,
    
    /** Product description */
    val description: String? = null,
    
    /** Category ID (foreign key) */
    val categoryId: Long,
    
    /** Shop ID */
    val shopId: Long? = null,
    
    /** Selling price */
    val sellingPrice: Double,
    
    /** Cost price */
    val costPrice: Double,
    
    /** Stock quantity */
    val stockQuantity: Double = 0.0,
    
    /** Minimum stock level */
    val minStock: Double = 0.0,
    
    /** Unit of measure (kg, pcs, liters, etc.) */
    val unit: String = "pcs",
    
    /** Product image path */
    val imagePath: String? = null,
    
    /** Is active (visible in POS) */
    val isActive: Boolean = true,
    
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