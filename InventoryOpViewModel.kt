package com.jiupu.manager.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jiupu.manager.JiupuApp
import com.jiupu.manager.data.entity.Customer
import com.jiupu.manager.data.entity.Product
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class InventoryOpViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = (application as JiupuApp).repository

    val products: StateFlow<List<Product>> = repo.getAllProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customers: StateFlow<List<Customer>> = repo.getAllCustomers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    suspend fun doPurchase(
        productId: Long,
        cases: Int,
        barrels: Int,
        units: Int,
        unitPrice: Double,
        supplier: String,
        isCredit: Boolean,
        paidAmount: Double,
        paymentAccount: String,
        remark: String
    ) = repo.purchase(
        productId = productId,
        cases = cases,
        barrels = barrels,
        units = units,
        unitPrice = unitPrice,
        supplier = supplier,
        isCredit = isCredit,
        paidAmount = paidAmount,
        paymentAccount = paymentAccount,
        remark = remark
    )

    suspend fun doSale(
        productId: Long,
        cases: Int,
        barrels: Int,
        units: Int,
        unitPrice: Double,
        customerId: Long?,
        customerName: String,
        isCredit: Boolean,
        paidAmount: Double,
        paymentAccount: String,
        remark: String
    ) = repo.sale(
        productId = productId,
        cases = cases,
        barrels = barrels,
        units = units,
        unitPrice = unitPrice,
        customerId = customerId,
        customerName = customerName,
        isCredit = isCredit,
        paidAmount = paidAmount,
        paymentAccount = paymentAccount,
        remark = remark
    )
}
