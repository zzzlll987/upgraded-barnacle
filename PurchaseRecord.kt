package com.jiupu.manager.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 进货记录（按批次记录成本）
 * 支持 箱 / 桶 / 最小单位（瓶或斤）
 * 支持 现结 / 欠账，以及后续结清
 */
@Entity(
    tableName = "purchase_records",
    foreignKeys = [
        ForeignKey(
            entity = Product::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("productId"), Index("purchaseDate"), Index("isCredit")]
)
data class PurchaseRecord(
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

    val supplier: String = "",           // 供应商名称

    /** 是否赊购（欠账） */
    val isCredit: Boolean = false,

    /** 已付金额（欠账时可多次付款） */
    val paidAmount: Double = 0.0,

    /** 付款账户（已付部分走哪个账户） */
    val paymentAccount: String = "现金",

    val remark: String = "",

    val purchaseDate: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
) {
    /** 还欠多少 */
    val unpaidAmount: Double
        get() = (totalAmount - paidAmount).coerceAtLeast(0.0)

    /** 是否已全部结清 */
    val isSettled: Boolean
        get() = paidAmount >= totalAmount - 0.01
}
