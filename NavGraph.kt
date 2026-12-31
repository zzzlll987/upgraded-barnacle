package com.jiupu.manager.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.jiupu.manager.ui.screens.*

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Products : Screen("products")
    object ProductEdit : Screen("product_edit?id={id}") {
        fun create(id: Long = -1) = "product_edit?id=$id"
    }
    object Purchase : Screen("purchase")
    object Sale : Screen("sale")
    object Stock : Screen("stock")
    object Customers : Screen("customers")
    object CustomerEdit : Screen("customer_edit?id={id}") {
        fun create(id: Long = -1) = "customer_edit?id=$id"
    }
    object Finance : Screen("finance")
    object Reports : Screen("reports")
    object Records : Screen("records")
}

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) { HomeScreen(navController) }
        composable(Screen.Products.route) { ProductListScreen(navController) }
        composable(
            route = "product_edit?id={id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = -1L })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id") ?: -1L
            ProductEditScreen(navController, productId = if (id > 0) id else null)
        }
        composable(Screen.Purchase.route) { PurchaseScreen(navController) }
        composable(Screen.Sale.route) { SaleScreen(navController) }
        composable(Screen.Stock.route) { StockScreen(navController) }
        composable(Screen.Customers.route) { CustomerListScreen(navController) }
        composable(
            route = "customer_edit?id={id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = -1L })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id") ?: -1L
            CustomerEditScreen(navController, customerId = if (id > 0) id else null)
        }
        composable(Screen.Finance.route) { FinanceScreen(navController) }
        composable(Screen.Reports.route) { ReportScreen(navController) }
        composable(Screen.Records.route) { RecordListScreen(navController) }
    }
}
