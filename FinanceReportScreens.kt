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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.jiupu.manager.data.entity.AccountType
import com.jiupu.manager.data.entity.FinanceRecord
import com.jiupu.manager.data.entity.FinanceType
import com.jiupu.manager.ui.components.*
import com.jiupu.manager.ui.theme.JiupuColors
import com.jiupu.manager.viewmodel.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun FinanceScreen(navController: NavController) {
    val vm: FinanceViewModel = viewModel()
    val balances by vm.balances.collectAsState()
    val records by vm.records.collectAsState()
    var showAddExpense by remember { mutableStateOf(false) }
    var showAddIncome by remember { mutableStateOf(false) }
    var adjustAccount by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JiupuColors.background)
    ) {
        Text(
            "资金",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 8.dp)
        )

        // 账户余额（点击可调整）
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(JiupuColors.card)
                .padding(16.dp)
        ) {
            Text("账户余额", style = MaterialTheme.typography.titleMedium)
            Text(
                "点击账户可修改余额",
                style = MaterialTheme.typography.bodySmall,
                color = JiupuColors.secondaryLabel
            )
            Spacer(modifier = Modifier.height(12.dp))
            AccountType.ALL.forEach { acc ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { adjustAccount = acc }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(acc, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "¥${"%.2f".format(balances[acc] ?: 0.0)}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = JiupuColors.primary
                    )
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = JiupuColors.separator)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("合计", fontWeight = FontWeight.SemiBold)
                Text(
                    "¥${"%.2f".format(balances.values.sum())}",
                    fontWeight = FontWeight.Bold,
                    color = JiupuColors.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { showAddIncome = true },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = JiupuColors.green)
            ) { Text("记收入") }
            Button(
                onClick = { showAddExpense = true },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = JiupuColors.red)
            ) { Text("记支出") }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "最近流水",
            style = MaterialTheme.typography.titleMedium,
            color = JiupuColors.secondaryLabel,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(records.take(50), key = { it.id }) { record ->
                FinanceItem(record)
            }
        }
    }

    if (showAddExpense) {
        SimpleFinanceDialog(
            title = "记支出",
            onConfirm = { category, amount, account, remark ->
                vm.addExpense(category, amount, account, remark)
                showAddExpense = false
            },
            onDismiss = { showAddExpense = false }
        )
    }
    if (showAddIncome) {
        SimpleFinanceDialog(
            title = "记收入",
            onConfirm = { category, amount, account, remark ->
                vm.addIncome(category, amount, account, remark)
                showAddIncome = false
            },
            onDismiss = { showAddIncome = false }
        )
    }

    adjustAccount?.let { account ->
        AdjustBalanceDialog(
            account = account,
            currentBalance = balances[account] ?: 0.0,
            onConfirm = { newBalance, remark ->
                vm.adjustBalance(account, newBalance, remark) {
                    adjustAccount = null
                }
            },
            onDismiss = { adjustAccount = null }
        )
    }
}

@Composable
private fun AdjustBalanceDialog(
    account: String,
    currentBalance: Double,
    onConfirm: (Double, String) -> Unit,
    onDismiss: () -> Unit
) {
    var newBalance by remember { mutableStateOf("%.2f".format(currentBalance)) }
    var remark by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("调整 $account 余额") },
        text = {
            Column {
                Text(
                    "当前余额：¥${"%.2f".format(currentBalance)}",
                    color = JiupuColors.secondaryLabel
                )
                Spacer(modifier = Modifier.height(12.dp))
                MoneyField(newBalance, { newBalance = it }, "调整后余额")
                Spacer(modifier = Modifier.height(8.dp))
                FormTextField(remark, { remark = it }, "备注（可选）")
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val v = newBalance.toDoubleOrNull()
                if (v != null && v >= 0) onConfirm(v, remark)
            }) { Text("确定") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

@Composable
private fun FinanceItem(record: FinanceRecord) {
    val isIncome = record.type in listOf(FinanceType.INCOME, FinanceType.REPAYMENT, FinanceType.ADJUST)
    val dateStr = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(record.recordDate))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(JiupuColors.card)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(record.category, style = MaterialTheme.typography.bodyLarge)
            Text(
                "$dateStr · ${record.account}" + if (record.remark.isNotEmpty()) " · ${record.remark}" else "",
                style = MaterialTheme.typography.bodySmall,
                color = JiupuColors.secondaryLabel
            )
        }
        Text(
            (if (isIncome) "+" else "-") + "¥${"%.2f".format(record.amount)}",
            fontWeight = FontWeight.SemiBold,
            color = if (isIncome) JiupuColors.green else JiupuColors.red
        )
    }
}

@Composable
private fun SimpleFinanceDialog(
    title: String,
    onConfirm: (String, Double, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var category by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var account by remember { mutableStateOf("现金") }
    var remark by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                FormTextField(category, { category = it }, "分类（如房租、工资）")
                Spacer(modifier = Modifier.height(8.dp))
                MoneyField(amount, { amount = it }, "金额")
                Spacer(modifier = Modifier.height(8.dp))
                Text("账户")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AccountType.ALL.forEach { acc ->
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
                val a = amount.toDoubleOrNull()
                if (category.isNotBlank() && a != null && a > 0) {
                    onConfirm(category, a, account, remark)
                }
            }) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

@Composable
fun ReportScreen(navController: NavController) {
    val vm: FinanceViewModel = viewModel()
    val todayIncome by vm.todayIncome.collectAsState()
    val todayExpense by vm.todayExpense.collectAsState()
    val monthIncome by vm.monthIncome.collectAsState()
    val monthExpense by vm.monthExpense.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JiupuColors.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("经营报表", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(20.dp))

        SectionHeader("今日")
        GroupCard {
            ListRow("收入", value = "¥${"%.2f".format(todayIncome)}", valueColor = JiupuColors.green)
            ThinDivider()
            ListRow("支出", value = "¥${"%.2f".format(todayExpense)}", valueColor = JiupuColors.red)
            ThinDivider()
            ListRow(
                "结余",
                value = "¥${"%.2f".format(todayIncome - todayExpense)}",
                valueColor = if (todayIncome - todayExpense >= 0) JiupuColors.green else JiupuColors.red
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        SectionHeader("本月")
        GroupCard {
            ListRow("收入", value = "¥${"%.2f".format(monthIncome)}", valueColor = JiupuColors.green)
            ThinDivider()
            ListRow("支出", value = "¥${"%.2f".format(monthExpense)}", valueColor = JiupuColors.red)
            ThinDivider()
            ListRow(
                "结余",
                value = "¥${"%.2f".format(monthIncome - monthExpense)}",
                valueColor = if (monthIncome - monthExpense >= 0) JiupuColors.green else JiupuColors.red
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            "提示：更详细的进销存利润分析可在后续版本中完善。当前报表基于资金流水统计。",
            style = MaterialTheme.typography.bodySmall,
            color = JiupuColors.secondaryLabel
        )
    }
}

@Composable
fun RecordListScreen(navController: NavController) {
    val vm: FinanceViewModel = viewModel()
    val purchases by vm.purchases.collectAsState()
    val sales by vm.sales.collectAsState()
    var tab by remember { mutableStateOf(0) } // 0销售 1进货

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
            Text("全部记录", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        }

        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("销售") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("进货") })
        }

        val dateFmt = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (tab == 0) {
                items(sales, key = { it.id }) { s ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(JiupuColors.card)
                            .padding(14.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.productName, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                dateFmt.format(Date(s.saleDate)) +
                                        if (s.isCredit) " · 赊账" else "" +
                                        if (s.customerName.isNotEmpty()) " · ${s.customerName}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = JiupuColors.secondaryLabel
                            )
                        }
                        Text(
                            "¥${"%.0f".format(s.totalAmount)}",
                            fontWeight = FontWeight.SemiBold,
                            color = JiupuColors.green
                        )
                    }
                }
            } else {
                items(purchases, key = { it.id }) { p ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(JiupuColors.card)
                            .padding(14.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.productName, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                dateFmt.format(Date(p.purchaseDate)) +
                                        if (p.isCredit) " · 欠账" else " · 现结" +
                                        if (p.supplier.isNotEmpty()) " · ${p.supplier}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = JiupuColors.secondaryLabel
                            )
                        }
                        Text(
                            "¥${"%.0f".format(p.totalAmount)}",
                            fontWeight = FontWeight.SemiBold,
                            color = JiupuColors.red
                        )
                    }
                }
            }
        }
    }
}
