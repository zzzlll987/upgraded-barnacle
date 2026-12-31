package com.jiupu.manager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.jiupu.manager.ui.navigation.Screen
import com.jiupu.manager.ui.theme.JiupuColors
import com.jiupu.manager.viewmodel.HomeViewModel

@Composable
fun HomeScreen(navController: NavController) {
    val vm: HomeViewModel = viewModel()
    val productCount by vm.productCount.collectAsState()
    val lowStockCount by vm.lowStockCount.collectAsState()
    val unpaidCustomer by vm.unpaidCustomerAmount.collectAsState()
    val unpaidPurchase by vm.unpaidPurchaseAmount.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JiupuColors.background)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            "酒铺管家",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MiniStat("商品", "$productCount", Modifier.weight(1f))
            MiniStat(
                "预警",
                "$lowStockCount",
                Modifier.weight(1f),
                valueColor = if (lowStockCount > 0) JiupuColors.red else JiupuColors.label
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MiniStat(
                "客户欠款",
                "¥${"%.0f".format(unpaidCustomer)}",
                Modifier.weight(1f),
                valueColor = if (unpaidCustomer > 0) JiupuColors.orange else JiupuColors.label
            )
            MiniStat(
                "应付",
                "¥${"%.0f".format(unpaidPurchase)}",
                Modifier.weight(1f),
                valueColor = if (unpaidPurchase > 0) JiupuColors.orange else JiupuColors.label
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            "常用功能",
            style = MaterialTheme.typography.titleMedium,
            color = JiupuColors.secondaryLabel,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))

        val actions = listOf(
            QuickAction("进货", Icons.Default.AddBox, Screen.Purchase.route, JiupuColors.green),
            QuickAction("销售", Icons.Default.ShoppingCart, Screen.Sale.route, JiupuColors.primary),
            QuickAction("库存", Icons.Default.Inventory, Screen.Stock.route, JiupuColors.orange),
            QuickAction("客户", Icons.Default.People, Screen.Customers.route, Color(0xFFAF52DE)),
            QuickAction("资金", Icons.Default.AccountBalanceWallet, Screen.Finance.route, Color(0xFF5856D6)),
            QuickAction("报表", Icons.Default.BarChart, Screen.Reports.route, Color(0xFF32ADE6)),
            QuickAction("记录", Icons.Default.History, Screen.Records.route, Color(0xFF8E8E93)),
            QuickAction("商品", Icons.Default.Category, Screen.Products.route, Color(0xFF30B0C7))
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            userScrollEnabled = false
        ) {
            items(actions) { action ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { navController.navigate(action.route) }
                        .padding(4.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(action.color.copy(alpha = 0.12f))
                    ) {
                        Icon(
                            action.icon,
                            contentDescription = action.label,
                            tint = action.color,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        action.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = JiupuColors.label
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun MiniStat(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = JiupuColors.label
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(JiupuColors.card)
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Text(title, style = MaterialTheme.typography.bodySmall, color = JiupuColors.secondaryLabel)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = valueColor
        )
    }
}

private data class QuickAction(
    val label: String,
    val icon: ImageVector,
    val route: String,
    val color: Color
)
