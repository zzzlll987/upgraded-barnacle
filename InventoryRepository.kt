package com.jiupu.manager.data.repository

import com.jiupu.manager.data.AppDatabase
import com.jiupu.manager.data.entity.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class InventoryRepository(private val db: AppDatabase) {

    private val productDao = db.productDao()
    private val purchaseDao = db.purchaseDao()
    private val saleDao = db.saleDao()
    private val stockLogDao = db.stockLogDao()
    private val financeDao = db.financeDao()
    private val customerDao = db.customerDao()

    // ========== 商品 ==========
    fun getAllProducts(): Flow<List<Product>> = productDao.getAllProducts()
    fun getLowStockProducts(): Flow<List<Product>> = productDao.getLowStockProducts()
    fun searchProducts(keyword: String): Flow<List<Product>> = productDao.search(keyword)
    suspend fun getProduct(id: Long) = productDao.getById(id)

    suspend fun addProduct(product: Product): Long {
        val id = productDao.insert(product)
        if (product.stockUnits > 0) {
            stockLogDao.insert(
                StockLog(
                    productId = id,
                    productName = product.name,
                    changeUnits = product.stockUnits,
                    beforeUnits = 0,
                    afterUnits = product.stockUnits,
                    type = "INIT",
                    remark = "初始库存"
                )
            )
        }
        return id
    }

    suspend fun updateProduct(product: Product) =
        productDao.update(product.copy(updatedAt = System.currentTimeMillis()))

    suspend fun deleteProduct(id: Long) = productDao.softDelete(id)

    // ========== 进货 ==========
    fun getAllPurchases(): Flow<List<PurchaseRecord>> = purchaseDao.getAll()

    /**
     * 进货入库：支持 箱 + 桶 + 最小单位（瓶/斤）
     * 支持 现结 / 欠账
     * @param isCredit true=欠账（先不付钱），false=现结
     * @param paidAmount 本次实付金额（欠账时可先付一部分）
     */
    suspend fun purchase(
        productId: Long,
        cases: Int = 0,
        barrels: Int = 0,
        units: Int = 0,
        unitPrice: Double,
        supplier: String = "",
        isCredit: Boolean = false,
        paidAmount: Double = 0.0,
        paymentAccount: String = "现金",
        remark: String = "",
        purchaseDate: Long = System.currentTimeMillis()
    ): Result<Long> {
        val product = productDao.getById(productId) ?: return Result.failure(Exception("商品不存在"))
        val totalUnits = product.calcTotalUnits(cases, barrels, units)
        if (totalUnits <= 0) return Result.failure(Exception("进货数量必须大于0"))

        val totalAmount = totalUnits * unitPrice
        // 现结：全部付清；欠账：按实际支付金额
        val actualPaid = if (isCredit) paidAmount.coerceIn(0.0, totalAmount) else totalAmount

        val before = product.stockUnits
        val after = before + totalUnits

        productDao.updateStock(productId, after)

        val recordId = purchaseDao.insert(
            PurchaseRecord(
                productId = productId,
                productName = product.name,
                cases = cases,
                barrels = barrels,
                units = units,
                totalUnits = totalUnits,
                unitPrice = unitPrice,
                totalAmount = totalAmount,
                supplier = supplier,
                isCredit = isCredit,
                paidAmount = actualPaid,
                paymentAccount = paymentAccount,
                remark = remark,
                purchaseDate = purchaseDate
            )
        )

        stockLogDao.insert(
            StockLog(
                productId = productId,
                productName = product.name,
                changeUnits = totalUnits,
                beforeUnits = before,
                afterUnits = after,
                type = "PURCHASE",
                relatedId = recordId,
                remark = buildQtyText(cases, barrels, units, product.baseUnit) +
                        if (isCredit) "（欠账）" else "（现结）"
            )
        )

        // 只有实际付了钱才记支出
        if (actualPaid > 0) {
            financeDao.insert(
                FinanceRecord(
                    type = FinanceType.EXPENSE,
                    category = "酒水进货",
                    amount = actualPaid,
                    account = paymentAccount,
                    relatedPurchaseId = recordId,
                    remark = "${product.name} 进货${if (isCredit) "（部分付款）" else ""}",
                    recordDate = purchaseDate
                )
            )
        }

        return Result.success(recordId)
    }

    /** 查询所有未结清的进货欠账 */
    fun getUnpaidPurchases(): Flow<List<PurchaseRecord>> = purchaseDao.getUnpaidCredits()

    /**
     * 结清/部分支付进货欠款（供应商还款）
     */
    suspend fun settlePurchase(
        purchaseId: Long,
        payAmount: Double,
        paymentAccount: String = "现金",
        remark: String = "",
        date: Long = System.currentTimeMillis()
    ): Result<Unit> {
        val record = purchaseDao.getById(purchaseId)
            ?: return Result.failure(Exception("进货记录不存在"))
        if (!record.isCredit) return Result.failure(Exception("此单不是欠账单"))
        if (record.isSettled) return Result.failure(Exception("此单已结清"))
        if (payAmount <= 0) return Result.failure(Exception("支付金额必须大于0"))

        val newPaid = (record.paidAmount + payAmount).coerceAtMost(record.totalAmount)
        val actualPay = newPaid - record.paidAmount

        purchaseDao.update(record.copy(paidAmount = newPaid))

        financeDao.insert(
            FinanceRecord(
                type = FinanceType.EXPENSE,
                category = "进货结款",
                amount = actualPay,
                account = paymentAccount,
                relatedPurchaseId = purchaseId,
                remark = "结清 ${record.supplier} ${record.productName} 欠款 $remark",
                recordDate = date
            )
        )
        return Result.success(Unit)
    }

    // ========== 销售 ==========
    fun getAllSales(): Flow<List<SaleRecord>> = saleDao.getAll()
    fun getUnpaidCredits(): Flow<List<SaleRecord>> = saleDao.getUnpaidCredits()

    /**
     * 销售出库：支持 箱 + 桶 + 最小单位
     * 支持抹零（实收 < 应收且非赊账）和多付（实收 > 应收）
     * 收款码自动扣 0.3% 手续费，实收到银行卡
     */
    suspend fun sale(
        productId: Long,
        cases: Int = 0,
        barrels: Int = 0,
        units: Int = 0,
        unitPrice: Double,
        customerId: Long? = null,
        customerName: String = "",
        isCredit: Boolean = false,
        paidAmount: Double = 0.0,
        paymentAccount: String = "现金",
        remark: String = "",
        saleDate: Long = System.currentTimeMillis()
    ): Result<Long> {
        val product = productDao.getById(productId) ?: return Result.failure(Exception("商品不存在"))
        val totalUnits = product.calcTotalUnits(cases, barrels, units)
        if (totalUnits <= 0) return Result.failure(Exception("销售数量必须大于0"))
        if (product.stockUnits < totalUnits) {
            return Result.failure(Exception("库存不足，当前仅有 ${product.stockDisplay()}"))
        }

        val totalAmount = totalUnits * unitPrice  // 应收
        // 实收：允许抹零、多付；赊账时实收不能超过应收
        val actualPaid = if (isCredit) {
            paidAmount.coerceIn(0.0, totalAmount)
        } else {
            paidAmount.coerceAtLeast(0.0)
        }

        val before = product.stockUnits
        val after = before - totalUnits
        productDao.updateStock(productId, after)

        val recordId = saleDao.insert(
            SaleRecord(
                productId = productId,
                productName = product.name,
                cases = cases,
                barrels = barrels,
                units = units,
                totalUnits = totalUnits,
                unitPrice = unitPrice,
                totalAmount = totalAmount,
                customerId = customerId,
                customerName = customerName,
                isCredit = isCredit,
                paidAmount = actualPaid,
                paymentAccount = paymentAccount,
                remark = remark,
                saleDate = saleDate
            )
        )

        stockLogDao.insert(
            StockLog(
                productId = productId,
                productName = product.name,
                changeUnits = -totalUnits,
                beforeUnits = before,
                afterUnits = after,
                type = "SALE",
                relatedId = recordId,
                remark = "销售 " + buildQtyText(cases, barrels, units, product.baseUnit)
            )
        )

        // —— 资金入账 ——
        // 酒水销售收入按 min(实收, 应收) 记；多出的单独记「多收」
        val saleIncome = minOf(actualPaid, totalAmount)
        val extraIncome = (actualPaid - totalAmount).coerceAtLeast(0.0)

        fun recordIncome(amount: Double, category: String, account: String, note: String) {
            if (amount <= 0.001) return
            financeDao.insert(
                FinanceRecord(
                    type = if (category == "客户还款") FinanceType.REPAYMENT else FinanceType.INCOME,
                    category = category,
                    amount = amount,
                    account = account,
                    relatedSaleId = recordId,
                    relatedCustomerId = customerId,
                    remark = note,
                    recordDate = saleDate
                )
            )
        }

        if (paymentAccount == "收款码") {
            // 手续费按实收金额计算
            val fee = actualPaid * AccountType.QR_FEE_RATE
            val netTotal = actualPaid - fee
            // 按比例分摊：先满足酒水销售，剩余算多收
            val netSale = if (actualPaid > 0) netTotal * (saleIncome / actualPaid) else 0.0
            val netExtra = netTotal - netSale
            recordIncome(
                netSale,
                "酒水销售",
                AccountType.QR_SETTLE_ACCOUNT,
                "${product.name} 收款码实收(扣手续费¥${"%.2f".format(fee)})"
            )
            if (netExtra > 0.001) {
                recordIncome(
                    netExtra,
                    "多收",
                    AccountType.QR_SETTLE_ACCOUNT,
                    "${product.name} 多付"
                )
            }
            if (fee > 0.001) {
                financeDao.insert(
                    FinanceRecord(
                        type = FinanceType.EXPENSE,
                        category = "收款手续费",
                        amount = fee,
                        account = AccountType.QR_SETTLE_ACCOUNT,
                        relatedSaleId = recordId,
                        remark = "收款码手续费 0.3%",
                        recordDate = saleDate
                    )
                )
            }
        } else {
            recordIncome(
                saleIncome,
                "酒水销售",
                paymentAccount,
                "${product.name} 销售" + when {
                    isCredit -> "（部分收款）"
                    actualPaid < totalAmount - 0.01 -> "（抹零）"
                    else -> ""
                }
            )
            if (extraIncome > 0.001) {
                recordIncome(extraIncome, "多收", paymentAccount, "${product.name} 多付")
            }
        }

        // 赊账：差额记客户欠款
        if (isCredit && customerId != null) {
            val unpaid = totalAmount - actualPaid
            if (unpaid > 0.01) {
                val customer = customerDao.getById(customerId)
                if (customer != null) {
                    customerDao.updateCredit(customerId, customer.totalCredit + unpaid)
                }
            }
        }

        return Result.success(recordId)
    }

    /**
     * 客户还款
     */
    suspend fun repayment(
        customerId: Long,
        amount: Double,
        paymentAccount: String = "现金",
        remark: String = "",
        date: Long = System.currentTimeMillis()
    ): Result<Unit> {
        val customer = customerDao.getById(customerId)
            ?: return Result.failure(Exception("客户不存在"))
        if (amount <= 0) return Result.failure(Exception("还款金额必须大于0"))

        val newCredit = (customer.totalCredit - amount).coerceAtLeast(0.0)
        customerDao.updateCredit(customerId, newCredit)

        if (paymentAccount == "收款码") {
            val fee = amount * AccountType.QR_FEE_RATE
            val net = amount - fee
            financeDao.insert(
                FinanceRecord(
                    type = FinanceType.REPAYMENT,
                    category = "客户还款",
                    amount = net,
                    account = AccountType.QR_SETTLE_ACCOUNT,
                    relatedCustomerId = customerId,
                    remark = "${customer.name} 收款码还款(扣手续费¥${"%.2f".format(fee)}) $remark",
                    recordDate = date
                )
            )
            if (fee > 0.001) {
                financeDao.insert(
                    FinanceRecord(
                        type = FinanceType.EXPENSE,
                        category = "收款手续费",
                        amount = fee,
                        account = AccountType.QR_SETTLE_ACCOUNT,
                        relatedCustomerId = customerId,
                        remark = "收款码手续费 0.3%",
                        recordDate = date
                    )
                )
            }
        } else {
            financeDao.insert(
                FinanceRecord(
                    type = FinanceType.REPAYMENT,
                    category = "客户还款",
                    amount = amount,
                    account = paymentAccount,
                    relatedCustomerId = customerId,
                    remark = "${customer.name} 还款 $remark",
                    recordDate = date
                )
            )
        }
        return Result.success(Unit)
    }

    // ========== 盘点 ==========
    suspend fun adjustStock(
        productId: Long,
        newStockUnits: Int,
        remark: String = "库存盘点"
    ): Result<Unit> {
        val product = productDao.getById(productId)
            ?: return Result.failure(Exception("商品不存在"))
        val before = product.stockUnits
        val change = newStockUnits - before

        productDao.updateStock(productId, newStockUnits)
        stockLogDao.insert(
            StockLog(
                productId = productId,
                productName = product.name,
                changeUnits = change,
                beforeUnits = before,
                afterUnits = newStockUnits,
                type = "ADJUST",
                remark = remark
            )
        )
        return Result.success(Unit)
    }

    // ========== 客户 ==========
    fun getAllCustomers(): Flow<List<Customer>> = customerDao.getAll()
    fun getDebtors(): Flow<List<Customer>> = customerDao.getDebtors()
    suspend fun addCustomer(customer: Customer) = customerDao.insert(customer)
    suspend fun updateCustomer(customer: Customer) = customerDao.update(customer)

    // ========== 资金 ==========
    fun getAllFinance(): Flow<List<FinanceRecord>> = financeDao.getAll()

    suspend fun addExpense(
        category: String,
        amount: Double,
        account: String,
        remark: String = "",
        date: Long = System.currentTimeMillis()
    ) {
        financeDao.insert(
            FinanceRecord(
                type = FinanceType.EXPENSE,
                category = category,
                amount = amount,
                account = account,
                remark = remark,
                recordDate = date
            )
        )
    }

    suspend fun addIncome(
        category: String,
        amount: Double,
        account: String,
        remark: String = "",
        date: Long = System.currentTimeMillis()
    ) {
        financeDao.insert(
            FinanceRecord(
                type = FinanceType.INCOME,
                category = category,
                amount = amount,
                account = account,
                remark = remark,
                recordDate = date
            )
        )
    }

    suspend fun transfer(
        fromAccount: String,
        toAccount: String,
        amount: Double,
        remark: String = ""
    ) {
        val now = System.currentTimeMillis()
        financeDao.insert(
            FinanceRecord(
                type = FinanceType.TRANSFER,
                category = "账户转账",
                amount = amount,
                account = fromAccount,
                targetAccount = toAccount,
                remark = remark,
                recordDate = now
            )
        )
        financeDao.insert(
            FinanceRecord(
                type = FinanceType.ADJUST,
                category = "账户转入",
                amount = amount,
                account = toAccount,
                remark = "从${fromAccount}转入 $remark",
                recordDate = now
            )
        )
    }

    suspend fun getAccountBalances(): Map<String, Double> {
        val records = financeDao.getAll().first()
        val balances = mutableMapOf(
            "现金" to 0.0,
            "微信" to 0.0,
            "支付宝" to 0.0,
            "银行卡" to 0.0
        )
        records.forEach { r ->
            when (r.type) {
                FinanceType.INCOME, FinanceType.REPAYMENT, FinanceType.ADJUST -> {
                    balances[r.account] = (balances[r.account] ?: 0.0) + r.amount
                }
                FinanceType.EXPENSE -> {
                    balances[r.account] = (balances[r.account] ?: 0.0) - r.amount
                }
                FinanceType.TRANSFER -> {
                    balances[r.account] = (balances[r.account] ?: 0.0) - r.amount
                }
            }
        }
        return balances
    }

    /**
     * 调整账户余额（期初设置 / 盘点）
     * 会自动计算差额并记一笔 ADJUST 流水
     */
    suspend fun adjustAccountBalance(
        account: String,
        newBalance: Double,
        remark: String = "余额调整"
    ): Result<Unit> {
        val current = getAccountBalances()[account] ?: 0.0
        val diff = newBalance - current
        if (kotlin.math.abs(diff) < 0.001) return Result.success(Unit) // 无变化

        // 差额为正：增加余额；为负：减少余额
        // ADJUST 类型在余额计算里是加金额，所以负差额时用 EXPENSE 更清晰
        // 为了简单统一，正数用 ADJUST 增加，负数用 EXPENSE 减少并备注调整
        if (diff > 0) {
            financeDao.insert(
                FinanceRecord(
                    type = FinanceType.ADJUST,
                    category = "余额调整",
                    amount = diff,
                    account = account,
                    remark = remark.ifBlank { "余额调整至 ¥${"%.2f".format(newBalance)}" },
                    recordDate = System.currentTimeMillis()
                )
            )
        } else {
            financeDao.insert(
                FinanceRecord(
                    type = FinanceType.EXPENSE,
                    category = "余额调整",
                    amount = -diff,
                    account = account,
                    remark = remark.ifBlank { "余额调整至 ¥${"%.2f".format(newBalance)}" },
                    recordDate = System.currentTimeMillis()
                )
            )
        }
        return Result.success(Unit)
    }

    // 辅助方法：生成数量描述
    private fun buildQtyText(cases: Int, barrels: Int, units: Int, baseUnit: String): String {
        val parts = mutableListOf<String>()
        if (barrels > 0) parts.add("${barrels}桶")
        if (cases > 0) parts.add("${cases}箱")
        if (units > 0) parts.add("${units}${baseUnit}")
        return parts.joinToString("")
    }
}
