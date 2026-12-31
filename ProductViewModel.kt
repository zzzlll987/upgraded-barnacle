package com.jiupu.manager.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jiupu.manager.JiupuApp
import com.jiupu.manager.data.entity.Product
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ProductViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = (application as JiupuApp).repository

    private val _searchKeyword = MutableStateFlow("")
    val searchKeyword: StateFlow<String> = _searchKeyword

    val products: StateFlow<List<Product>> = _searchKeyword
        .flatMapLatest { keyword ->
            if (keyword.isBlank()) repo.getAllProducts()
            else repo.searchProducts(keyword)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearch(keyword: String) {
        _searchKeyword.value = keyword
    }

    suspend fun getProduct(id: Long) = repo.getProduct(id)

    fun saveProduct(product: Product, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                if (product.id == 0L) repo.addProduct(product)
                else repo.updateProduct(product)
                onDone(true)
            } catch (e: Exception) {
                onDone(false)
            }
        }
    }

    fun deleteProduct(id: Long, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.deleteProduct(id)
            onDone()
        }
    }
}
