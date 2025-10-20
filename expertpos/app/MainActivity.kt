package com.expertpos.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.repository.*
import com.expertpos.app.ui.theme.ExpertPOSTheme
import com.expertpos.app.ui.navigation.AppNavigation
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    
    // Repositories
    private lateinit var dashboardRepository: DashboardRepository
    private lateinit var saleRepository: SaleRepository
    private lateinit var cartRepository: CartRepository
    private lateinit var productRepository: ProductRepository
    private lateinit var customerRepository: CustomerRepository
    private lateinit var paymentRepository: PaymentRepository
    private lateinit var receiptRepository: ReceiptRepository
    private lateinit var stockRepository: StockRepository
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var backupRepository: BackupRepository
    private lateinit var apiRepository: ApiRepository
    
    // Constants
    private val sysNo: Long = 281718L
    private val currentUserId: Long = 1L
    private val scope = MainScope()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        initializeRepositories()
        initializeDatabase()
        setupAutoBackup()
        setupCloudSync()
        
        setContent {
            ExpertPOSTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        dashboardRepository = dashboardRepository,
                        saleRepository = saleRepository,
                        cartRepository = cartRepository,
                        productRepository = productRepository,
                        customerRepository = customerRepository,
                        paymentRepository = paymentRepository,
                        receiptRepository = receiptRepository,
                        stockRepository = stockRepository,
                        settingsRepository = settingsRepository,
                        backupRepository = backupRepository,
                        apiRepository = apiRepository,
                        sysNo = sysNo,
                        currentUserId = currentUserId
                    )
                }
            }
        }
    }

    private fun initializeRepositories() {
        dashboardRepository = DashboardRepository(this)
        saleRepository = SaleRepository(this)
        cartRepository = CartRepository(this)
        productRepository = ProductRepository(this)
        customerRepository = CustomerRepository(this)
        paymentRepository = PaymentRepository(this)
        receiptRepository = ReceiptRepository(this)
        stockRepository = StockRepository(this)
        settingsRepository = SettingsRepository(this)
        backupRepository = BackupRepository(this)
        apiRepository = ApiRepository(this)
    }

    private fun initializeDatabase() {
        scope.launch {
            initializeSettings()
            initializePaymentMethods()
            loadDemoProducts()
            loadDemoCustomers()
        }
    }

    private suspend fun initializeSettings() {
        settingsRepository.saveSetting(Setting(
            key = "store_name", value = "ExpertPOS Store", group = "store", sysNo = sysNo
        ))
        settingsRepository.saveSetting(Setting(
            key = "tax_rate", value = "16.0", type = "double", group = "tax", sysNo = sysNo
        ))
        settingsRepository.saveSetting(Setting(
            key = "currency_code", value = "KES", group = "currency", sysNo = sysNo
        ))
    }

    private suspend fun initializePaymentMethods() {
        paymentRepository.savePaymentMethod(PaymentMethod(
            name = "Cash", code = "CASH", displayName = "💵 Cash", sortOrder = 1, sysNo = sysNo
        ))
        paymentRepository.savePaymentMethod(PaymentMethod(
            name = "M-Pesa", code = "MPESA", displayName = "📱 M-Pesa", 
            requiresTransactionId = true, sortOrder = 2, sysNo = sysNo
        ))
    }

    private suspend fun loadDemoProducts() {
        productRepository.saveProduct(Product(
            id = 0L, name = "Coca Cola 500ml", code = "CC500", categoryId = 1L,
            unitPrice = 50.0, costPrice = 35.0, stockQuantity = 100.0, sysNo = sysNo
        ))
        productRepository.saveProduct(Product(
            id = 0L, name = "Bread Loaf", code = "BR001", categoryId = 2L,
            unitPrice = 60.0, costPrice = 40.0, stockQuantity = 50.0, sysNo = sysNo
        ))
    }

    private suspend fun loadDemoCustomers() {
        customerRepository.saveCustomer(Customer(
            id = 0L, name = "John Doe", phone = "254711223344", email = "john@example.com",
            creditBalance = 0.0, sysNo = sysNo
        ))
    }

    private fun setupAutoBackup() {
        scope.launch {
            backupRepository.createBackup("daily", sysNo)
        }
    }

    private fun setupCloudSync() {
        scope.launch {
            val cloudSyncEnabled = settingsRepository.getSettingByKey("cloud_sync_enabled", sysNo)?.value?.toBoolean() ?: false
            if (cloudSyncEnabled) {
                syncDataToCloud()
            }
        }
    }

    private suspend fun syncDataToCloud() {
        try {
            val recentSales = saleRepository.getRecentSales(sysNo).first()
            apiRepository.syncSalesToCloud(recentSales, sysNo)
            Toast.makeText(this, "✅ Cloud sync complete!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "❌ Sync failed", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        listOf(
            dashboardRepository, saleRepository, cartRepository, productRepository,
            customerRepository, paymentRepository, receiptRepository, stockRepository,
            settingsRepository, backupRepository, apiRepository
        ).forEach { it.close() }
    }
}