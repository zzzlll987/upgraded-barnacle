package com.jiupu.manager.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 库存变动流水
 * 统一以最小单位记录
 */
@Entity(
    tableName = "stock_logs",
    indices = [Index("productId"), Index("createdAt")]
)
data class StockLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val productId: Long,
    val productName: String,

    val changeUnits: Int,
    val beforeUnits: Int,
    val afterUnits: Int,

    val type: String,                    // PURCHASE / SALE / ADJUST / INIT
    val relatedId: Long? = null,
    val remark: String = "",

    val createdAt: Long = System.currentTimeMillis()
)
