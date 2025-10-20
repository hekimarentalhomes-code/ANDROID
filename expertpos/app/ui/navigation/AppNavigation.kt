package com.expertpos.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.expertpos.app.data.repository.*
import com.expertpos.app.ui.screens.*

@Composable
fun AppNavigation(
    dashboardRepository: DashboardRepository,
    saleRepository: SaleRepository,
    cartRepository: CartRepository,
    productRepository: ProductRepository,
    customerRepository: CustomerRepository,
    paymentRepository: PaymentRepository,
    receiptRepository: ReceiptRepository,
    stockRepository: StockRepository,
    settingsRepository: SettingsRepository,
    backupRepository: BackupRepository,
    apiRepository: ApiRepository,
    sysNo: Long,
    currentUserId: Long,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = "dashboard",
        modifier = modifier
    ) {
        // ✅ DASHBOARD
        composable("dashboard") {
            DashboardScreen(
                dashboardRepository = dashboardRepository,
                sysNo = sysNo,
                onNewSaleClick = { navController.navigate("cart") },
                onReportsClick = { navController.navigate("reports") }
            )
        }
        
        // ✅ CART & CHECKOUT
        composable("cart") {
            CartScreen(
                cartRepository = cartRepository,
                productRepository = productRepository,
                sysNo = sysNo,
                currentUserId = currentUserId,
                onCheckoutComplete = { saleId ->
                    navController.navigate("receipt/$saleId")
                },
                onBackToDashboard = { navController.popBackStack("dashboard", false) }
            )
        }
        
        // ✅ SALES HISTORY
        composable("sales") {
            SalesScreen(
                saleRepository = saleRepository,
                sysNo = sysNo,
                onSaleDetails = { saleId -> navController.navigate("sale_details/$saleId") }
            )
        }
        
        // ✅ PRODUCTS
        composable("products") {
            ProductsScreen(
                productRepository = productRepository,
                sysNo = sysNo,
                onAddToCart = { productId, quantity ->
                    // Add to cart logic
                    navController.navigate("cart")
                }
            )
        }
        
        // ✅ CUSTOMERS
        composable("customers") {
            CustomersScreen(
                customerRepository = customerRepository,
                sysNo = sysNo
            )
        }
        
        // ✅ STOCK/INVENTORY
        composable("inventory") {
            InventoryScreen(
                stockRepository = stockRepository,
                productRepository = productRepository,
                sysNo = sysNo
            )
        }
        
        // ✅ REPORTS
        composable("reports") {
            ReportsScreen(
                saleRepository = saleRepository,
                dashboardRepository = dashboardRepository,
                sysNo = sysNo
            )
        }
        
        // ✅ SETTINGS
        composable("settings") {
            SettingsScreen(
                settingsRepository = settingsRepository,
                backupRepository = backupRepository,
                apiRepository = apiRepository,
                sysNo = sysNo
            )
        }
        
        // ✅ RECEIPT
        composable("receipt/{saleId}") { backStackEntry ->
            val saleId = backStackEntry.arguments?.getString("saleId")?.toLongOrNull() ?: 0L
            ReceiptScreen(
                saleId = saleId,
                receiptRepository = receiptRepository,
                saleRepository = saleRepository,
                sysNo = sysNo,
                onPrintReceipt = { navController.popBackStack("dashboard", false) }
            )
        }
        
        // ✅ SALE DETAILS
        composable("sale_details/{saleId}") { backStackEntry ->
            val saleId = backStackEntry.arguments?.getString("saleId")?.toLongOrNull() ?: 0L
            SaleDetailsScreen(
                saleId = saleId,
                saleRepository = saleRepository,
                sysNo = sysNo
            )
        }
    }
}