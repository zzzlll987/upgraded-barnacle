package com.jiupu.manager.data.dao

import androidx.room.*
import com.jiupu.manager.data.entity.PurchaseRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface PurchaseDao {
    @Query("SELECT * FROM purchase_records ORDER BY purchaseDate DESC")
    fun getAll(): Flow<List<PurchaseRecord>>

    @Query("SELECT * FROM purchase_records WHERE productId = :productId ORDER BY purchaseDate DESC")
    fun getByProduct(productId: Long): Flow<List<PurchaseRecord>>

    @Query("SELECT * FROM purchase_records WHERE purchaseDate BETWEEN :start AND :end ORDER BY purchaseDate DESC")
    fun getByDateRange(start: Long, end: Long): Flow<List<PurchaseRecord>>

    /** 所有还没结清的欠账进货 */
    @Query("SELECT * FROM purchase_records WHERE isCredit = 1 AND paidAmount < totalAmount ORDER BY purchaseDate ASC")
    fun getUnpaidCredits(): Flow<List<PurchaseRecord>>

    @Query("SELECT * FROM purchase_records WHERE id = :id")
    suspend fun getById(id: Long): PurchaseRecord?

    @Insert
    suspend fun insert(record: PurchaseRecord): Long

    @Update
    suspend fun update(record: PurchaseRecord)

    @Query("SELECT SUM(totalAmount) FROM purchase_records WHERE purchaseDate BETWEEN :start AND :end")
    suspend fun sumAmountByDateRange(start: Long, end: Long): Double?

    @Query("SELECT SUM(totalAmount - paidAmount) FROM purchase_records WHERE isCredit = 1 AND paidAmount < totalAmount")
    suspend fun totalUnpaidAmount(): Double?
}
