package com.jiupu.manager.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jiupu.manager.JiupuApp
import com.jiupu.manager.data.entity.FinanceRecord
import com.jiupu.manager.data.entity.PurchaseRecord
import com.jiupu.manager.data.entity.SaleRecord
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class FinanceViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = (application as JiupuApp).repository

    val records: StateFlow<List<FinanceRecord>> = repo.getAllFinance()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val purchases: StateFlow<List<PurchaseRecord>> = repo.getAllPurchases()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sales: StateFlow<List<SaleRecord>> = repo.getAllSales()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _balances = MutableStateFlow<Map<String, Double>>(emptyMap())
    val balances: StateFlow<Map<String, Double>> = _balances

    private val _todayIncome = MutableStateFlow(0.0)
    val todayIncome: StateFlow<Double> = _todayIncome
    private val _todayExpense = MutableStateFlow(0.0)
    val todayExpense: StateFlow<Double> = _todayExpense
    private val _monthIncome = MutableStateFlow(0.0)
    val monthIncome: StateFlow<Double> = _monthIncome
    private val _monthExpense = MutableStateFlow(0.0)
    val monthExpense: StateFlow<Double> = _monthExpense

    init {
        viewModelScope.launch {
            repo.getAllFinance().collect {
                _balances.value = repo.getAccountBalances()
                calcPeriodStats()
            }
        }
    }

    private suspend fun calcPeriodStats() {
        val cal = Calendar.getInstance()
        // 今日
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val todayStart = cal.timeInMillis
        val todayEnd = System.currentTimeMillis()

        // 本月
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val monthStart = cal.timeInMillis

        val all = repo.getAllFinance().first()
        fun sumIncome(start: Long, end: Long) =
            all.filter { it.recordDate in start..end && it.type in listOf("INCOME", "REPAYMENT") }
                .sumOf { it.amount }
        fun sumExpense(start: Long, end: Long) =
            all.filter { it.recordDate in start..end && it.type == "EXPENSE" }
                .sumOf { it.amount }

        _todayIncome.value = sumIncome(todayStart, todayEnd)
        _todayExpense.value = sumExpense(todayStart, todayEnd)
        _monthIncome.value = sumIncome(monthStart, todayEnd)
        _monthExpense.value = sumExpense(monthStart, todayEnd)
    }

    fun addExpense(category: String, amount: Double, account: String, remark: String) {
        viewModelScope.launch {
            repo.addExpense(category, amount, account, remark)
        }
    }

    fun addIncome(category: String, amount: Double, account: String, remark: String) {
        viewModelScope.launch {
            repo.addIncome(category, amount, account, remark)
        }
    }

    fun adjustBalance(account: String, newBalance: Double, remark: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.adjustAccountBalance(account, newBalance, remark)
            onDone()
        }
    }
}
