package com.expertpos.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.expertpos.app.data.repository.ProductRepository
import com.expertpos.app.data.repository.StockRepository
import kotlinx.coroutines.flow.combine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    stockRepository: StockRepository,
    productRepository: ProductRepository,
    sysNo: Long
) {
    var inventoryItems by remember { mutableStateOf(listOf<InventoryItem>()) }
    
    LaunchedEffect(Unit) {
        combine(
            productRepository.getAllProductsFlow(sysNo),
            stockRepository.getStockLevels(sysNo)
        ) { products, stockLevels ->
            products.map { product ->
                val stockLevel = stockLevels[product.id] ?: 0.0
                InventoryItem(
                    product = product,
                    currentStock = stockLevel,
                    isLowStock = stockLevel < 10
                )
            }
        }.collectLatest { items ->
            inventoryItems = items
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Inventory") })
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(inventoryItems) { item ->
                InventoryItemRow(item)
            }
        }
    }
}

data class InventoryItem(
    val product: com.expertpos.app.data.entity.Product,
    val currentStock: Double,
    val isLowStock: Boolean
)

@Composable
fun InventoryItemRow(item: InventoryItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isLowStock) Color(0xFFFFF3E0) else CardDefaults.tonalElevationColors()
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.product.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Code: ${item.product.code}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            
            Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Inventory2,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = if (item.isLowStock) MaterialTheme.colorScheme.error 
                        else MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${item.currentStock.toInt()}",
                        fontWeight = FontWeight.Bold,
                        color = if (item.isLowStock) MaterialTheme.colorScheme.error 
                        else MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "KES ${"%.2f".format(item.product.unitPrice)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}