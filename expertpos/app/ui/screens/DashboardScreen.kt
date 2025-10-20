package com.expertpos.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.expertpos.app.data.entity.DashboardStats
import com.expertpos.app.data.repository.DashboardRepository
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    dashboardRepository: DashboardRepository,
    sysNo: Long,
    onNewSaleClick: () -> Unit,
    onReportsClick: () -> Unit
) {
    var stats by remember { mutableStateOf<DashboardStats?>(null) }
    
    LaunchedEffect(Unit) {
        dashboardRepository.getDashboardStats(sysNo).collectLatest { dashboardStats ->
            stats = dashboardStats
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ExpertPOS Dashboard", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onReportsClick) {
                        Icon(Icons.Default.Assessment, contentDescription = "Reports")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNewSaleClick) {
                Icon(Icons.Default.AddShoppingCart, "New Sale")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Stats Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                stats?.let { s ->
                    items(listOf(
                        StatCard("Daily Sales", "KES ${"%.2f".format(s.dailySales)}", Icons.Default.AttachMoney, Color.Green),
                        StatCard("Monthly Sales", "KES ${"%.2f".format(s.monthlySales)}", Icons.Default.Trend, Color.Blue),
                        StatCard("Transactions", s.dailyTransactions.toString(), Icons.Default.Receipt, Color.Cyan),
                        StatCard("Low Stock", s.lowStockCount.toString(), Icons.Default.Inventory, Color.Red),
                        StatCard("Debtors", s.debtorsCount.toString(), Icons.Default.People, Color.Orange),
                        StatCard("Profit", "KES ${"%.2f".format(s.dailyProfit)}", Icons.Default.EmojiEvents, Color(0xFF4CAF50))
                    )) { card ->
                        StatCardItem(card)
                    }
                }
            }
        }
    }
}

data class StatCard(
    val title: String,
    val value: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color
)

@Composable
fun StatCardItem(card: StatCard) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = card.value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = card.color
                )
            }
            Icon(
                imageVector = card.icon,
                contentDescription = null,
                tint = card.color,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}