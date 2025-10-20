package com.expertpos.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.expertpos.app.data.repository.DashboardRepository
import com.expertpos.app.data.repository.SaleRepository
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    saleRepository: SaleRepository,
    dashboardRepository: DashboardRepository,
    sysNo: Long
) {
    var stats by remember { mutableStateOf<ReportStats?>(null) }
    
    LaunchedEffect(Unit) {
        dashboardRepository.getDashboardStats(sysNo).collectLatest { dashboardStats ->
            stats = ReportStats(
                dailySales = dashboardStats.dailySales,
                monthlySales = dashboardStats.monthlySales,
                totalSales = dashboardStats.totalSales,
                avgTransaction = dashboardStats.totalSales / maxOf(1, dashboardStats.dailyTransactions.toDouble())
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Reports & Analytics") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            stats?.let { s ->
                ReportStatCards(stats = s)
            } ?: run {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

data class ReportStats(
    val dailySales: Double,
    val monthlySales: Double,
    val totalSales: Double,
    val avgTransaction: Double
)

@Composable
fun ReportStatCards(stats: ReportStats) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "Sales Overview",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            ReportCard(
                title = "Today",
                amount = stats.dailySales,
                icon = Icons.Default.Today,
                color = Color(0xFF4CAF50)
            )
            ReportCard(
                title = "This Month",
                amount = stats.monthlySales,
                icon = Icons.Default.CalendarMonth,
                color = Color(0xFF2196F3)
            )
        }
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            ReportCard(
                title = "Total Sales",
                amount = stats.totalSales,
                icon = Icons.Default.AttachMoney,
                color = Color(0xFFFF9800)
            )
            ReportCard(
                title = "Avg Transaction",
                amount = stats.avgTransaction,
                icon = Icons.Default.Leaderboard,
                color = Color(0xFF9C27B0)
            )
        }
    }
}

@Composable
fun ReportCard(
    title: String,
    amount: Double,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Card(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = color
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "KES ${"%.2f".format(amount)}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}