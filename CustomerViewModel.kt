package com.jiupu.manager.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jiupu.manager.JiupuApp
import com.jiupu.manager.data.entity.Customer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CustomerViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = (application as JiupuApp).repository

    val customers: StateFlow<List<Customer>> = repo.getAllCustomers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val debtors: StateFlow<List<Customer>> = repo.getDebtors()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    suspend fun getCustomer(id: Long) =
        (getApplication() as JiupuApp).database.customerDao().getById(id)

    fun save(customer: Customer, onDone: () -> Unit) {
        viewModelScope.launch {
            if (customer.id == 0L) repo.addCustomer(customer)
            else repo.updateCustomer(customer)
            onDone()
        }
    }

    fun repay(customerId: Long, amount: Double, account: String, remark: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.repayment(customerId, amount, account, remark)
            onDone()
        }
    }
}
