package com.jiupu.manager.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 客户（主要用于赊账管理）
 */
@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val name: String,
    val phone: String = "",
    val address: String = "",
    val remark: String = "",

    val totalCredit: Double = 0.0,       // 当前欠款总额
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
)
