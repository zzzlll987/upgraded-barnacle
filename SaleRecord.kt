package com.jiupu.manager.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 销售记录
 * 支持 箱 / 桶 / 最小单位（瓶或斤）
 */
@Entity(
    tableName = "sale_records",
    foreignKeys = [
        ForeignKey(
            entity = Product::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("productId"), Index("saleDate"), Index("customerId")]
)
data class SaleRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val productId: Long,
    val productName: String,

    val cases: Int = 0,
    val barrels: Int = 0,
    val units: Int = 0,
    val totalUnits: Int,

    val unitPrice: Double,
    val totalAmount: Double,

    val customerId: Long? = null,
    val customerName: String = "",

    val isCredit: Boolean = false,
    val paidAmount: Double = 0.0,
    val paymentAccount: String = "现金",

    val remark: String = "",
    val saleDate: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
) {
    val unpaidAmount: Double
        get() = (totalAmount - paidAmount).coerceAtLeast(0.0)
}
