package com.expertpos.app.data.dao

import androidx.room.*
import com.expertpos.app.data.entity.Shop
import kotlinx.coroutines.flow.Flow

@Dao
interface ShopDao {
    @Query("SELECT * FROM shops WHERE sysNo = :sysNo AND status = 'active'")
    fun getAllShops(sysNo: Int): Flow<List<Shop>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShop(shop: Shop): Long
    
    @Update
    suspend fun updateShop(shop: Shop)
    
    @Delete
    suspend fun deleteShop(shop: Shop)
}
