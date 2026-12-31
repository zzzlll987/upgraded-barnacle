package com.jiupu.manager.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jiupu.manager.JiupuApp
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = (application as JiupuApp).repository

    val productCount: StateFlow<Int> = repo.getAllProducts()
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val lowStockCount: StateFlow<Int> = repo.getLowStockProducts()
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _unpaidCustomerAmount = MutableStateFlow(0.0)
    val unpaidCustomerAmount: StateFlow<Double> = _unpaidCustomerAmount

    private val _unpaidPurchaseAmount = MutableStateFlow(0.0)
    val unpaidPurchaseAmount: StateFlow<Double> = _unpaidPurchaseAmount

    init {
        viewModelScope.launch {
            repo.getDebtors().collect { list ->
                _unpaidCustomerAmount.value = list.sumOf { it.totalCredit }
            }
        }
        viewModelScope.launch {
            repo.getUnpaidPurchases().collect { list ->
                _unpaidPurchaseAmount.value = list.sumOf { it.unpaidAmount }
            }
        }
    }
}
