package com.jiupu.manager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.jiupu.manager.data.entity.Customer
import com.jiupu.manager.data.entity.Product
import com.jiupu.manager.ui.components.*
import com.jiupu.manager.ui.navigation.Screen
import com.jiupu.manager.ui.theme.JiupuColors
import com.jiupu.manager.viewmodel.CustomerViewModel
import com.jiupu.manager.viewmodel.StockViewModel
import kotlinx.coroutines.launch

@Composable
fun StockScreen(navController: NavController) {
    val vm: StockViewModel = viewModel()
    val products by vm.products.collectAsState()
    val lowStock by vm.lowStock.collectAsState()
    var showOnlyLow by remember { mutableStateOf(false) }
    var adjustProduct by remember { mutableStateOf<Product?>(null) }

    val displayList = if (showOnlyLow) lowStock else products

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JiupuColors.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("库存", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
            FilterChip(
                selected = showOnlyLow,
                onClick = { showOnlyLow = !showOnlyLow },
                label = { Text(if (showOnlyLow) "仅预警" else "全部") }
            )
        }

        if (displayList.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    if (showOnlyLow) "没有库存预警商品" else "暂无商品",
                    color = JiupuColors.secondaryLabel
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(displayList, key = { it.id }) { product ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(JiupuColors.card)
                            .clickable { adjustProduct = product }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(product.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "预警线 ${product.alertThreshold}${product.baseUnit}",
                                style = MaterialTheme.typography.bodySmall,
                                color = JiupuColors.secondaryLabel
                            )
                        }
                        Text(
                            product.stockDisplay(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (product.isLowStock()) JiupuColors.red else JiupuColors.label
                        )
                    }
                }
            }
        }
    }

    adjustProduct?.let { product ->
        AdjustStockDialog(
            product = product,
            onConfirm = { newStock, remark ->
                vm.adjust(product.id, newStock, remark) {
                    adjustProduct = null
                }
            },
            onDismiss = { adjustProduct = null }
        )
    }
}

@Composable
private fun AdjustStockDialog(
    product: Product,
    onConfirm: (Int, String) -> Unit,
    onDismiss: () -> Unit
) {
    var newStock by remember { mutableStateOf(product.stockUnits.toString()) }
    var remark by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("盘点 - ${product.name}") },
        text = {
            Column {
                Text("当前库存：${product.stockDisplay()}", color = JiupuColors.secondaryLabel)
                Spacer(modifier = Modifier.height(12.dp))
                NumberField(newStock, { newStock = it }, "实际库存（${product.baseUnit}）")
                Spacer(modifier = Modifier.height(8.dp))
                FormTextField(remark, { remark = it }, "备注")
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val v = newStock.toIntOrNull()
                if (v != null && v >= 0) onConfirm(v, remark)
            }) { Text("确定") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

@Composable
fun CustomerListScreen(navController: NavController) {
    val vm: CustomerViewModel = viewModel()
    val customers by vm.customers.collectAsState()
    val debtors by vm.debtors.collectAsState()
    var showOnlyDebt by remember { mutableStateOf(false) }
    var repayCustomer by remember { mutableStateOf<Customer?>(null) }

    val list = if (showOnlyDebt) debtors else customers

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JiupuColors.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("客户", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
            FilterChip(
                selected = showOnlyDebt,
                onClick = { showOnlyDebt = !showOnlyDebt },
                label = { Text(if (showOnlyDebt) "仅欠款" else "全部") }
            )
            IconButton(onClick = { navController.navigate(Screen.CustomerEdit.create()) }) {
                Icon(Icons.Default.Add, "新增", tint = JiupuColors.primary)
            }
        }

        if (list.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("暂无客户", color = JiupuColors.secondaryLabel)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(list, key = { it.id }) { customer ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(JiupuColors.card)
                            .clickable {
                                if (customer.totalCredit > 0) repayCustomer = customer
                                else navController.navigate(Screen.CustomerEdit.create(customer.id))
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(customer.name, style = MaterialTheme.typography.titleMedium)
                            if (customer.phone.isNotEmpty()) {
                                Text(customer.phone, style = MaterialTheme.typography.bodySmall, color = JiupuColors.secondaryLabel)
                            }
                        }
                        if (customer.totalCredit > 0) {
                            Text(
                                "欠 ¥${"%.0f".format(customer.totalCredit)}",
                                color = JiupuColors.orange,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }

    repayCustomer?.let { customer ->
        RepayDialog(
            customer = customer,
            onConfirm = { amount, account, remark ->
                vm.repay(customer.id, amount, account, remark) {
                    repayCustomer = null
                }
            },
            onDismiss = { repayCustomer = null }
        )
    }
}

@Composable
private fun RepayDialog(
    customer: Customer,
    onConfirm: (Double, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var account by remember { mutableStateOf("收款码") }
    var remark by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("还款 - ${customer.name}") },
        text = {
            Column {
                Text("当前欠款：¥${"%.2f".format(customer.totalCredit)}", color = JiupuColors.orange)
                Spacer(modifier = Modifier.height(12.dp))
                MoneyField(amount, { amount = it }, "还款金额")
                Spacer(modifier = Modifier.height(8.dp))
                Text("收款方式")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("收款码", "现金", "微信", "支付宝", "银行卡").forEach { acc ->
                        FilterChip(
                            selected = account == acc,
                            onClick = { account = acc },
                            label = { Text(acc) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                FormTextField(remark, { remark = it }, "备注")
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val v = amount.toDoubleOrNull()
                if (v != null && v > 0) onConfirm(v, account, remark)
            }) { Text("确认还款") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

@Composable
fun CustomerEditScreen(navController: NavController, customerId: Long?) {
    val vm: CustomerViewModel = viewModel()
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var remark by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(customerId != null) }

    LaunchedEffect(customerId) {
        if (customerId != null) {
            val c = vm.getCustomer(customerId)
            if (c != null) {
                name = c.name
                phone = c.phone
                address = c.address
                remark = c.remark
            }
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JiupuColors.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回", tint = JiupuColors.primary)
            }
            Text(
                if (customerId == null) "新增客户" else "编辑客户",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
        }

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            GroupCard {
                FormTextField(name, { name = it }, "客户名称 *")
                ThinDivider()
                FormTextField(phone, { phone = it }, "电话")
                ThinDivider()
                FormTextField(address, { address = it }, "地址")
                ThinDivider()
                FormTextField(remark, { remark = it }, "备注")
            }
            Spacer(modifier = Modifier.height(24.dp))
            PrimaryButton("保存") {
                if (name.isBlank()) return@PrimaryButton
                vm.save(
                    Customer(
                        id = customerId ?: 0,
                        name = name.trim(),
                        phone = phone.trim(),
                        address = address.trim(),
                        remark = remark.trim()
                    )
                ) {
                    navController.popBackStack()
                }
            }
        }
    }
}
