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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.jiupu.manager.data.entity.Product
import com.jiupu.manager.ui.components.*
import com.jiupu.manager.ui.navigation.Screen
import com.jiupu.manager.ui.theme.JiupuColors
import com.jiupu.manager.viewmodel.ProductViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(navController: NavController) {
    val vm: ProductViewModel = viewModel()
    val products by vm.products.collectAsState()
    val keyword by vm.searchKeyword.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JiupuColors.background)
    ) {
        // 顶部栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "商品管理",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { navController.navigate(Screen.ProductEdit.create()) }) {
                Icon(Icons.Default.Add, contentDescription = "新增", tint = JiupuColors.primary)
            }
        }

        // 搜索
        OutlinedTextField(
            value = keyword,
            onValueChange = { vm.setSearch(it) },
            placeholder = { Text("搜索商品") },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = JiupuColors.secondaryLabel) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = JiupuColors.card,
                unfocusedContainerColor = JiupuColors.card,
                focusedBorderColor = JiupuColors.primary,
                unfocusedBorderColor = JiupuColors.separator
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (products.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("暂无商品，点击右上角添加", color = JiupuColors.secondaryLabel)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(products, key = { it.id }) { product ->
                    ProductItem(product) {
                        navController.navigate(Screen.ProductEdit.create(product.id))
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductItem(product: Product, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(JiupuColors.card)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(product.name, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                buildString {
                    if (product.brand.isNotEmpty()) append(product.brand)
                    if (product.degree.isNotEmpty()) {
                        if (isNotEmpty()) append(" · ")
                        append(product.degree)
                    }
                    if (product.volume.isNotEmpty()) {
                        if (isNotEmpty()) append(" · ")
                        append(product.volume)
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = JiupuColors.secondaryLabel
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                product.stockDisplay(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (product.isLowStock()) JiupuColors.red else JiupuColors.label
            )
            Text(
                "¥${"%.1f".format(product.retailPrice)}/${product.baseUnit}",
                style = MaterialTheme.typography.bodySmall,
                color = JiupuColors.secondaryLabel
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductEditScreen(navController: NavController, productId: Long?) {
    val vm: ProductViewModel = viewModel()
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(productId != null) }

    var name by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var degree by remember { mutableStateOf("") }
    var volume by remember { mutableStateOf("") }
    var baseUnit by remember { mutableStateOf("瓶") }
    var unitsPerCase by remember { mutableStateOf("6") }
    var unitsPerBarrel by remember { mutableStateOf("0") }
    var purchasePrice by remember { mutableStateOf("") }
    var retailPrice by remember { mutableStateOf("") }
    var stockUnits by remember { mutableStateOf("0") }
    var alertThreshold by remember { mutableStateOf("12") }
    var remark by remember { mutableStateOf("") }

    LaunchedEffect(productId) {
        if (productId != null) {
            val p = vm.getProduct(productId)
            if (p != null) {
                name = p.name
                brand = p.brand
                degree = p.degree
                volume = p.volume
                baseUnit = p.baseUnit
                unitsPerCase = p.unitsPerCase.toString()
                unitsPerBarrel = p.unitsPerBarrel.toString()
                purchasePrice = if (p.defaultPurchasePrice > 0) p.defaultPurchasePrice.toString() else ""
                retailPrice = if (p.retailPrice > 0) p.retailPrice.toString() else ""
                stockUnits = p.stockUnits.toString()
                alertThreshold = p.alertThreshold.toString()
                remark = p.remark
            }
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JiupuColors.background)
    ) {
        // 顶栏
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
                if (productId == null) "新增商品" else "编辑商品",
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
                .padding(horizontal = 16.dp)
        ) {
            SectionHeader("基本信息")
            GroupCard {
                FormTextField(name, { name = it }, "商品名称 *")
                ThinDivider()
                FormTextField(brand, { brand = it }, "品牌")
                ThinDivider()
                FormTextField(degree, { degree = it }, "度数")
                ThinDivider()
                FormTextField(volume, { volume = it }, "容量（如500ml）")
            }

            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader("单位设置")
            GroupCard {
                // 最小单位选择
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("最小单位", modifier = Modifier.weight(1f))
                    FilterChip(
                        selected = baseUnit == "瓶",
                        onClick = { baseUnit = "瓶" },
                        label = { Text("瓶") }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = baseUnit == "斤",
                        onClick = { baseUnit = "斤" },
                        label = { Text("斤") }
                    )
                }
                ThinDivider()
                NumberField(unitsPerCase, { unitsPerCase = it }, "1箱 = 多少${baseUnit}（0表示不用）")
                ThinDivider()
                NumberField(unitsPerBarrel, { unitsPerBarrel = it }, "1桶 = 多少${baseUnit}（0表示不用）")
            }

            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader("价格与库存")
            GroupCard {
                MoneyField(purchasePrice, { purchasePrice = it }, "默认进货价（/${baseUnit}）")
                ThinDivider()
                MoneyField(retailPrice, { retailPrice = it }, "零售价（/${baseUnit}）")
                ThinDivider()
                NumberField(stockUnits, { stockUnits = it }, "当前库存（${baseUnit}）")
                ThinDivider()
                NumberField(alertThreshold, { alertThreshold = it }, "库存预警阈值（${baseUnit}）")
            }

            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader("备注")
            GroupCard {
                FormTextField(remark, { remark = it }, "备注", singleLine = false)
            }

            Spacer(modifier = Modifier.height(24.dp))
            PrimaryButton("保存") {
                if (name.isBlank()) return@PrimaryButton
                val product = Product(
                    id = productId ?: 0,
                    name = name.trim(),
                    brand = brand.trim(),
                    degree = degree.trim(),
                    volume = volume.trim(),
                    baseUnit = baseUnit,
                    unitsPerCase = unitsPerCase.toIntOrNull() ?: 0,
                    unitsPerBarrel = unitsPerBarrel.toIntOrNull() ?: 0,
                    defaultPurchasePrice = purchasePrice.toDoubleOrNull() ?: 0.0,
                    retailPrice = retailPrice.toDoubleOrNull() ?: 0.0,
                    stockUnits = stockUnits.toIntOrNull() ?: 0,
                    alertThreshold = alertThreshold.toIntOrNull() ?: 12,
                    remark = remark.trim()
                )
                vm.saveProduct(product) { success ->
                    if (success) navController.popBackStack()
                }
            }

            if (productId != null) {
                Spacer(modifier = Modifier.height(12.dp))
                SecondaryButton("删除商品") {
                    vm.deleteProduct(productId) {
                        navController.popBackStack()
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
