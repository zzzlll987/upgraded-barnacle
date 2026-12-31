package com.jiupu.manager.data.dao

import androidx.room.*
import com.jiupu.manager.data.entity.Product
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE isDeleted = 0 ORDER BY name ASC")
    fun getAllProducts(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE isDeleted = 0 AND stockUnits <= alertThreshold ORDER BY stockUnits ASC")
    fun getLowStockProducts(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getById(id: Long): Product?

    @Query("SELECT * FROM products WHERE isDeleted = 0 AND name LIKE '%' || :keyword || '%' ORDER BY name ASC")
    fun search(keyword: String): Flow<List<Product>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: Product): Long

    @Update
    suspend fun update(product: Product)

    @Query("UPDATE products SET stockUnits = :newStock, updatedAt = :time WHERE id = :id")
    suspend fun updateStock(id: Long, newStock: Int, time: Long = System.currentTimeMillis())

    @Query("UPDATE products SET isDeleted = 1, updatedAt = :time WHERE id = :id")
    suspend fun softDelete(id: Long, time: Long = System.currentTimeMillis())

    @Query("SELECT COUNT(*) FROM products WHERE isDeleted = 0")
    fun getProductCount(): Flow<Int>

    @Query("SELECT SUM(stockUnits) FROM products WHERE isDeleted = 0")
    fun getTotalStockUnits(): Flow<Int?>
}
