package com.expertpos.app.data.repository

import android.content.Context
import com.expertpos.app.data.dao.DashboardDao
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.DashboardStats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DashboardRepository(private val context: Context) {
    private val dbHelper = POSDatabaseHelper.getInstance(context)
    private val dashboardDao = DashboardDao(dbHelper)

    // Inject other repositories
    private val saleRepository = SaleRepository(context)
    private val stockRepository = StockRepository(context)
    private val customerRepository = CustomerRepository(context)

    // ===================================================================
    // DASHBOARD OPERATIONS
    // ===================================================================
    
    fun getDashboardStats(sysNo: Long): Flow<DashboardStats> = flow {
        // Get cached stats
        dashboardDao.getDashboardStats(sysNo).collect { cached ->
            if (cached != null && isCacheValid(cached.updatedAt)) {
                emit(cached)
            } else {
                // Calculate fresh stats
                val freshStats = calculateStats(sysNo)
                
                // Cache fresh stats
                dashboardDao.cacheDashboardStats(freshStats, sysNo)
                
                emit(freshStats)
            }
        }
    }
    
    suspend fun refreshDashboard(sysNo: Long): DashboardStats = withContext(Dispatchers.IO) {
        val freshStats = calculateStats(sysNo)
        dashboardDao.cacheDashboardStats(freshStats, sysNo)
        freshStats
    }

    // ===================================================================
    // PRIVATE METHODS
    // ===================================================================
    
    private suspend fun calculateStats(sysNo: Long): DashboardStats {
        val today = getTodayDate()
        val monthStart = getMonthStart()
        
        val dailySales = saleRepository.getDailySales(today, sysNo)
        val monthlySales = saleRepository.getSalesByDate(monthStart, today, sysNo).first().sumOf { it.totalAmount }
        val dailyTransactions = saleRepository.getSalesByDate(today, today, sysNo).first().size
        val lowStockCount = stockRepository.getLowStockProducts(sysNo).size
        val debtors = customerRepository.getCustomersWithCredit(sysNo)
        val debtorsCount = debtors.size
        val totalCredit = debtors.sumOf { it.creditBalance }
        val dailyProfit = calculateDailyProfit(today, sysNo)
        val topProducts = getTopProducts(today, sysNo)
        
        return DashboardStats(
            dailySales = dailySales,
            monthlySales = monthlySales,
            dailyTransactions = dailyTransactions,
            lowStockCount = lowStockCount,
            debtorsCount = debtorsCount,
            totalCredit = totalCredit,
            dailyProfit = dailyProfit,
            topProducts = topProducts
        )
    }
    
    private fun isCacheValid(updatedAt: String): Boolean {
        // Check if cache is less than 5 minutes old
        val cacheTime = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(updatedAt).time
        return System.currentTimeMillis() - cacheTime < 5 * 60 * 1000
    }
    
    private suspend fun calculateDailyProfit(date: String, sysNo: Long): Double {
        val sales = saleRepository.getSalesByDate(date, date, sysNo).first()
        var profit = 0.0
        for (sale in sales) {
            val items = saleRepository.getSaleItems(sale.id)
            for (item in items) {
                val product = productRepository.getProductById(item.productId)
                if (product != null) {
                    profit += (item.unitPrice - product.costPrice) * item.quantity
                }
            }
        }
        return profit
    }
    
    private suspend fun getTopProducts(date: String, sysNo: Long): List<String> {
        // Implement query for top 5 products by sales
        return listOf("Product1", "Product2") // Placeholder
    }
    
    private fun getTodayDate(): String {
        return java.text.SimpleDateFormat("yyyy-MM-dd").format(java.util.Date())
    }
    
    private fun getMonthStart(): String {
        val calendar = java.util.Calendar.getInstance()
        calendar.set(java.util.Calendar.DAY_OF_MONTH, 1)
        return java.text.SimpleDateFormat("yyyy-MM-dd").format(calendar.time)
    }

    fun close() {
        dashboardDao.close()
    }
}