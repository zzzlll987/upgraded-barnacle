package com.jiupu.manager.data.dao

import androidx.room.*
import com.jiupu.manager.data.entity.SaleRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface SaleDao {
    @Query("SELECT * FROM sale_records ORDER BY saleDate DESC")
    fun getAll(): Flow<List<SaleRecord>>

    @Query("SELECT * FROM sale_records WHERE productId = :productId ORDER BY saleDate DESC")
    fun getByProduct(productId: Long): Flow<List<SaleRecord>>

    @Query("SELECT * FROM sale_records WHERE saleDate BETWEEN :start AND :end ORDER BY saleDate DESC")
    fun getByDateRange(start: Long, end: Long): Flow<List<SaleRecord>>

    @Query("SELECT * FROM sale_records WHERE isCredit = 1 AND paidAmount < totalAmount ORDER BY saleDate DESC")
    fun getUnpaidCredits(): Flow<List<SaleRecord>>

    @Query("SELECT * FROM sale_records WHERE customerId = :customerId ORDER BY saleDate DESC")
    fun getByCustomer(customerId: Long): Flow<List<SaleRecord>>

    @Insert
    suspend fun insert(record: SaleRecord): Long

    @Update
    suspend fun update(record: SaleRecord)

    @Query("SELECT SUM(totalAmount) FROM sale_records WHERE saleDate BETWEEN :start AND :end")
    suspend fun sumAmountByDateRange(start: Long, end: Long): Double?

    @Query("SELECT SUM(paidAmount) FROM sale_records WHERE saleDate BETWEEN :start AND :end")
    suspend fun sumPaidByDateRange(start: Long, end: Long): Double?
}
