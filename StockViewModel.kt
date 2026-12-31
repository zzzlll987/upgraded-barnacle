package com.jiupu.manager.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jiupu.manager.JiupuApp
import com.jiupu.manager.data.entity.Product
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StockViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = (application as JiupuApp).repository

    val products: StateFlow<List<Product>> = repo.getAllProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lowStock: StateFlow<List<Product>> = repo.getLowStockProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun adjust(productId: Long, newStock: Int, remark: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.adjustStock(productId, newStock, remark)
            onDone()
        }
    }
}
