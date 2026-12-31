package com.jiupu.manager.data.dao

import androidx.room.*
import com.jiupu.manager.data.entity.StockLog
import kotlinx.coroutines.flow.Flow

@Dao
interface StockLogDao {
    @Query("SELECT * FROM stock_logs WHERE productId = :productId ORDER BY createdAt DESC LIMIT 100")
    fun getByProduct(productId: Long): Flow<List<StockLog>>

    @Query("SELECT * FROM stock_logs ORDER BY createdAt DESC LIMIT 200")
    fun getRecent(): Flow<List<StockLog>>

    @Insert
    suspend fun insert(log: StockLog): Long
}
