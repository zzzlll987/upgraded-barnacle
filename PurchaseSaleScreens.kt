package com.jiupu.manager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.jiupu.manager.data.entity.AccountType
import com.jiupu.manager.data.entity.Product
import com.jiupu.manager.ui.components.*
import com.jiupu.manager.ui.theme.JiupuColors
import com.jiupu.manager.viewmodel.InventoryOpViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurchaseScreen(navController: NavController) {
    val vm: InventoryOpViewModel = viewModel()
    val products by vm.products.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var cases by remember { mutableStateOf("") }
    var barrels by remember { mutableStateOf("") }
    var units by remember { mutableStateOf("") }
    var unitPrice by remember { mutableStateOf("") }
    var supplier by remember { mutableStateOf("") }
    var isCredit by remember { mutableStateOf(false) }
    var paidAmount by remember { mutableStateOf("") }
    var paymentAccount by remember { mutableStateOf("现金") }
    var remark by remember { mutableStateOf("") }
    var showProductPicker by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(JiupuColors.background)
                .padding(padding)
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
                Text("进货入库", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                SectionHeader("选择商品")
                GroupCard {
                    ListRow(
                        title = selectedProduct?.name ?: "点击选择商品",
                        subtitle = selectedProduct?.let { "当前库存 ${it.stockDisplay()}" },
                        showArrow = true,
                        onClick = { showProductPicker = true }
                    )
                }

                if (selectedProduct != null) {
                    val p = selectedProduct!!
                    Spacer(modifier = Modifier.height(16.dp))
                    SectionHeader("进货数量（可组合）")
                    GroupCard {
                        if (p.unitsPerCase > 0) {
                            NumberField(cases, { cases = it }, "箱数（1箱=${p.unitsPerCase}${p.baseUnit}）")
                            ThinDivider()
                        }
                        if (p.unitsPerBarrel > 0) {
                            NumberField(barrels, { barrels = it }, "桶数（1桶=${p.unitsPerBarrel}${p.baseUnit}）")
                            ThinDivider()
                        }
                        NumberField(units, { units = it }, "${p.baseUnit}数")
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    SectionHeader("价格与付款")
                    GroupCard {
                        MoneyField(
                            unitPrice.ifEmpty {
                                if (p.defaultPurchasePrice > 0) p.defaultPurchasePrice.toString() else ""
                            }.also { if (unitPrice.isEmpty() && p.defaultPurchasePrice > 0) unitPrice = it },
                            { unitPrice = it },
                            "进货单价（/${p.baseUnit}）"
                        )
                        ThinDivider()
                        FormTextField(supplier, { supplier = it }, "供应商")
                        ThinDivider()
                        // 现结 / 欠账
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("付款方式", modifier = Modifier.weight(1f))
                            FilterChip(
                                selected = !isCredit,
                                onClick = { isCredit = false },
                                label = { Text("现结") }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            FilterChip(
                                selected = isCredit,
                                onClick = { isCredit = true },
                                label = { Text("欠账") }
                            )
                        }
                        if (isCredit) {
                            ThinDivider()
                            MoneyField(paidAmount, { paidAmount = it }, "本次实付金额（可先付部分）")
                        }
                        ThinDivider()
                        // 账户选择
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("付款账户", modifier = Modifier.weight(1f))
                        }
                        AccountType.ALL.chunked(2).forEach { row ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                row.forEach { acc ->
                                    FilterChip(
                                        selected = paymentAccount == acc,
                                        onClick = { paymentAccount = acc },
                                        label = { Text(acc) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    FormTextField(remark, { remark = it }, "备注")

                    Spacer(modifier = Modifier.height(24.dp))
                    PrimaryButton("确认进货") {
                        val price = unitPrice.toDoubleOrNull()
                        if (price == null || price < 0) {
                            scope.launch { snackbarHostState.showSnackbar("请输入正确单价") }
                            return@PrimaryButton
                        }
                        scope.launch {
                            val result = vm.doPurchase(
                                productId = p.id,
                                cases = cases.toIntOrNull() ?: 0,
                                barrels = barrels.toIntOrNull() ?: 0,
                                units = units.toIntOrNull() ?: 0,
                                unitPrice = price,
                                supplier = supplier,
                                isCredit = isCredit,
                                paidAmount = paidAmount.toDoubleOrNull() ?: 0.0,
                                paymentAccount = paymentAccount,
                                remark = remark
                            )
                            result.onSuccess {
                                snackbarHostState.showSnackbar("进货成功")
                                navController.popBackStack()
                            }.onFailure {
                                snackbarHostState.showSnackbar(it.message ?: "失败")
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    if (showProductPicker) {
        ProductPickerDialog(
            products = products,
            onSelect = {
                selectedProduct = it
                unitPrice = if (it.defaultPurchasePrice > 0) it.defaultPurchasePrice.toString() else ""
                showProductPicker = false
            },
            onDismiss = { showProductPicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaleScreen(navController: NavController) {
    val vm: InventoryOpViewModel = viewModel()
    val products by vm.products.collectAsState()
    val customers by vm.customers.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var cases by remember { mutableStateOf("") }
    var barrels by remember { mutableStateOf("") }
    var units by remember { mutableStateOf("") }
    var unitPrice by remember { mutableStateOf("") }
    var isCredit by remember { mutableStateOf(false) }
    var paidAmount by remember { mutableStateOf("") }
    var paymentAccount by remember { mutableStateOf("收款码") }  // 默认收款码
    var selectedCustomerName by remember { mutableStateOf("") }
    var selectedCustomerId by remember { mutableStateOf<Long?>(null) }
    var remark by remember { mutableStateOf("") }
    var showProductPicker by remember { mutableStateOf(false) }
    var showCustomerPicker by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(JiupuColors.background)
                .padding(padding)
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
                Text("销售出库", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                SectionHeader("选择商品")
                GroupCard {
                    ListRow(
                        title = selectedProduct?.name ?: "点击选择商品",
                        subtitle = selectedProduct?.let { "当前库存 ${it.stockDisplay()}" },
                        showArrow = true,
                        onClick = { showProductPicker = true }
                    )
                }

                if (selectedProduct != null) {
                    val p = selectedProduct!!
                    Spacer(modifier = Modifier.height(16.dp))
                    SectionHeader("销售数量（可组合）")
                    GroupCard {
                        if (p.unitsPerCase > 0) {
                            NumberField(cases, { cases = it }, "箱数")
                            ThinDivider()
                        }
                        if (p.unitsPerBarrel > 0) {
                            NumberField(barrels, { barrels = it }, "桶数")
                            ThinDivider()
                        }
                        NumberField(units, { units = it }, "${p.baseUnit}数")
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    SectionHeader("价格与收款")
                    GroupCard {
                        MoneyField(
                            unitPrice.ifEmpty {
                                if (p.retailPrice > 0) p.retailPrice.toString() else ""
                            }.also { if (unitPrice.isEmpty() && p.retailPrice > 0) unitPrice = it },
                            { unitPrice = it },
                            "销售单价（/${p.baseUnit}）"
                        )
                        // 计算应收
                        val totalUnitsCalc = p.calcTotalUnits(
                            cases.toIntOrNull() ?: 0,
                            barrels.toIntOrNull() ?: 0,
                            units.toIntOrNull() ?: 0
                        )
                        val receivable = totalUnitsCalc * (unitPrice.toDoubleOrNull() ?: 0.0)
                        ThinDivider()
                        ListRow(
                            title = "应收金额",
                            value = "¥${"%.2f".format(receivable)}"
                        )
                        ThinDivider()
                        // 实收：默认等于应收，可改（抹零/多付）
                        LaunchedEffect(receivable) {
                            if (paidAmount.isEmpty() || paidAmount == "0" || paidAmount == "0.0") {
                                if (receivable > 0) paidAmount = "%.2f".format(receivable)
                            }
                        }
                        MoneyField(
                            paidAmount,
                            { paidAmount = it },
                            if (isCredit) "本次实收（可小于应收）" else "实收金额（可抹零或多付）"
                        )
                        val paid = paidAmount.toDoubleOrNull() ?: 0.0
                        if (!isCredit && receivable > 0 && paid > 0) {
                            when {
                                paid < receivable - 0.01 -> Text(
                                    "抹零 ¥${"%.2f".format(receivable - paid)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = JiupuColors.orange,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                                )
                                paid > receivable + 0.01 -> Text(
                                    "多收 ¥${"%.2f".format(paid - receivable)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = JiupuColors.green,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                                )
                            }
                        }
                        ThinDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("结账方式", modifier = Modifier.weight(1f))
                            FilterChip(
                                selected = !isCredit,
                                onClick = { isCredit = false },
                                label = { Text("现结") }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            FilterChip(
                                selected = isCredit,
                                onClick = { isCredit = true },
                                label = { Text("赊账") }
                            )
                        }
                        if (isCredit) {
                            ThinDivider()
                            ListRow(
                                title = selectedCustomerName.ifEmpty { "选择客户" },
                                showArrow = true,
                                onClick = { showCustomerPicker = true }
                            )
                        }
                        ThinDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("收款方式", style = MaterialTheme.typography.bodyMedium)
                        }
                        AccountType.PAYMENT_METHODS.chunked(3).forEach { row ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                row.forEach { acc ->
                                    FilterChip(
                                        selected = paymentAccount == acc,
                                        onClick = { paymentAccount = acc },
                                        label = { Text(acc) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(3 - row.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                        if (paymentAccount == "收款码") {
                            val feePreview = paid * AccountType.QR_FEE_RATE
                            Text(
                                "手续费约 ¥${"%.2f".format(feePreview)}，实到银行卡约 ¥${"%.2f".format(paid - feePreview)}（次日到账）",
                                style = MaterialTheme.typography.bodySmall,
                                color = JiupuColors.secondaryLabel,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    FormTextField(remark, { remark = it }, "备注")

                    Spacer(modifier = Modifier.height(24.dp))
                    PrimaryButton("确认销售") {
                        val price = unitPrice.toDoubleOrNull()
                        if (price == null || price < 0) {
                            scope.launch { snackbarHostState.showSnackbar("请输入正确单价") }
                            return@PrimaryButton
                        }
                        if (isCredit && selectedCustomerId == null) {
                            scope.launch { snackbarHostState.showSnackbar("赊账请选择客户") }
                            return@PrimaryButton
                        }
                        scope.launch {
                            val result = vm.doSale(
                                productId = p.id,
                                cases = cases.toIntOrNull() ?: 0,
                                barrels = barrels.toIntOrNull() ?: 0,
                                units = units.toIntOrNull() ?: 0,
                                unitPrice = price,
                                customerId = selectedCustomerId,
                                customerName = selectedCustomerName,
                                isCredit = isCredit,
                                paidAmount = paidAmount.toDoubleOrNull() ?: 0.0,
                                paymentAccount = paymentAccount,
                                remark = remark
                            )
                            result.onSuccess {
                                snackbarHostState.showSnackbar("销售成功")
                                navController.popBackStack()
                            }.onFailure {
                                snackbarHostState.showSnackbar(it.message ?: "失败")
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    if (showProductPicker) {
        ProductPickerDialog(
            products = products,
            onSelect = {
                selectedProduct = it
                unitPrice = if (it.retailPrice > 0) it.retailPrice.toString() else ""
                showProductPicker = false
            },
            onDismiss = { showProductPicker = false }
        )
    }

    if (showCustomerPicker) {
        CustomerPickerDialog(
            customers = customers,
            onSelect = { c ->
                selectedCustomerId = c.id
                selectedCustomerName = c.name
                showCustomerPicker = false
            },
            onDismiss = { showCustomerPicker = false }
        )
    }
}

@Composable
private fun ProductPickerDialog(
    products: List<Product>,
    onSelect: (Product) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择商品") },
        text = {
            if (products.isEmpty()) {
                Text("暂无商品，请先添加")
            } else {
                Column {
                    products.forEach { p ->
                        ListRow(
                            title = p.name,
                            subtitle = "库存 ${p.stockDisplay()}",
                            onClick = { onSelect(p) }
                        )
                        ThinDivider()
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

@Composable
private fun CustomerPickerDialog(
    customers: List<com.jiupu.manager.data.entity.Customer>,
    onSelect: (com.jiupu.manager.data.entity.Customer) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择客户") },
        text = {
            if (customers.isEmpty()) {
                Text("暂无客户，请先在客户管理中添加")
            } else {
                Column {
                    customers.forEach { c ->
                        ListRow(
                            title = c.name,
                            subtitle = if (c.totalCredit > 0) "欠款 ¥${"%.0f".format(c.totalCredit)}" else null,
                            onClick = { onSelect(c) }
                        )
                        ThinDivider()
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}
