package com.jiupu.manager.data.dao

import androidx.room.*
import com.jiupu.manager.data.entity.Customer
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers WHERE isDeleted = 0 ORDER BY name ASC")
    fun getAll(): Flow<List<Customer>>

    @Query("SELECT * FROM customers WHERE isDeleted = 0 AND totalCredit > 0 ORDER BY totalCredit DESC")
    fun getDebtors(): Flow<List<Customer>>

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun getById(id: Long): Customer?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(customer: Customer): Long

    @Update
    suspend fun update(customer: Customer)

    @Query("UPDATE customers SET totalCredit = :credit, updatedAt = :time WHERE id = :id")
    suspend fun updateCredit(id: Long, credit: Double, time: Long = System.currentTimeMillis())

    @Query("UPDATE customers SET isDeleted = 1 WHERE id = :id")
    suspend fun softDelete(id: Long)
}
