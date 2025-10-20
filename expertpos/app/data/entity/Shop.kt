package com.expertpos.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shops")
data class Shop(
    @PrimaryKey(autoGenerate = true)
    val shopId: Int = 0,
    val shopName: String,
    val location: String?,
    val phone: String?,
    val status: String = "active",
    val sysNo: Int,
    val createdAt: Long = System.currentTimeMillis()
)
