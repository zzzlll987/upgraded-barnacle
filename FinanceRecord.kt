package com.jiupu.manager.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 资金流水（收入/支出/转账/还款等）
 */
@Entity(
    tableName = "finance_records",
    indices = [Index("recordDate"), Index("account"), Index("type")]
)
data class FinanceRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val type: String,                    // INCOME / EXPENSE / TRANSFER / REPAYMENT / ADJUST
    val category: String,                // 分类：酒水销售、进货、房租、工资、还款、账户调整等
    val amount: Double,                  // 金额（正数）
    val account: String,                 // 账户：现金 / 微信 / 支付宝 / 银行卡
    val targetAccount: String = "",      // 转账目标账户

    val relatedSaleId: Long? = null,     // 关联销售单
    val relatedPurchaseId: Long? = null, // 关联进货单
    val relatedCustomerId: Long? = null, // 关联客户（还款）

    val remark: String = "",
    val recordDate: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

object FinanceType {
    const val INCOME = "INCOME"
    const val EXPENSE = "EXPENSE"
    const val TRANSFER = "TRANSFER"
    const val REPAYMENT = "REPAYMENT"
    const val ADJUST = "ADJUST"
}

object AccountType {
    /** 资金账户（真正有余额的） */
    val ALL = listOf("现金", "微信", "支付宝", "银行卡")

    /** 销售/收款时可选的付款方式（收款码、现金为主） */
    val PAYMENT_METHODS = listOf("收款码", "现金", "微信", "支付宝", "银行卡")

    /** 收款码手续费率 0.3% */
    const val QR_FEE_RATE = 0.003

    /** 收款码实际到账账户 */
    const val QR_SETTLE_ACCOUNT = "银行卡"
}
