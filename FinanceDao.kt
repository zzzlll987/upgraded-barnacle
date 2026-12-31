package com.jiupu.manager.data.dao

import androidx.room.*
import com.jiupu.manager.data.entity.FinanceRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {
    @Query("SELECT * FROM finance_records ORDER BY recordDate DESC")
    fun getAll(): Flow<List<FinanceRecord>>

    @Query("SELECT * FROM finance_records WHERE recordDate BETWEEN :start AND :end ORDER BY recordDate DESC")
    fun getByDateRange(start: Long, end: Long): Flow<List<FinanceRecord>>

    @Query("SELECT * FROM finance_records WHERE account = :account ORDER BY recordDate DESC")
    fun getByAccount(account: String): Flow<List<FinanceRecord>>

    @Insert
    suspend fun insert(record: FinanceRecord): Long

    @Query("""
        SELECT account, 
               SUM(CASE WHEN type IN ('INCOME','REPAYMENT','ADJUST') THEN amount 
                        WHEN type = 'TRANSFER' AND targetAccount = :dummy THEN 0
                        WHEN type IN ('EXPENSE') THEN -amount 
                        WHEN type = 'TRANSFER' THEN -amount ELSE 0 END) as balance
        FROM finance_records 
        GROUP BY account
    """)
    suspend fun getAccountBalances(dummy: String = ""): List<AccountBalance>

    @Query("""
        SELECT SUM(CASE WHEN type IN ('INCOME','REPAYMENT') THEN amount ELSE 0 END) 
        FROM finance_records WHERE recordDate BETWEEN :start AND :end
    """)
    suspend fun sumIncome(start: Long, end: Long): Double?

    @Query("""
        SELECT SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END) 
        FROM finance_records WHERE recordDate BETWEEN :start AND :end
    """)
    suspend fun sumExpense(start: Long, end: Long): Double?
}

data class AccountBalance(
    val account: String,
    val balance: Double
)
