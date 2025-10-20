package com.expertpos.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.expertpos.app.data.entity.CartItem
import com.expertpos.app.data.repository.CartRepository
import com.expertpos.app.data.repository.ProductRepository
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    cartRepository: CartRepository,
    productRepository: ProductRepository,
    sysNo: Long,
    currentUserId: Long,
    onCheckoutComplete: (Long) -> Unit,
    onBackToDashboard: () -> Unit
) {
    var cartItems by remember { mutableStateOf(listOf<CartItem>()) }
    var totals by remember { mutableStateOf(Totals(0.0, 0.0, 0.0)) }
    
    LaunchedEffect(Unit) {
        cartRepository.getCartItemsFlow(currentUserId, sysNo).collectLatest { items ->
            cartItems = items
            totals = calculateTotals(items)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cart (${cartItems.size} items)") },
                navigationIcon = {
                    IconButton(onClick = onBackToDashboard) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Search products */ }) {
                        Icon(Icons.Default.Search, "Search")
                    }
                }
            )
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                CartBottomBar(totals = totals, onCheckout = { onCheckoutComplete(123L) })
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (cartItems.isEmpty()) {
                EmptyCartState(onAddProducts = { /* Navigate to products */ })
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(cartItems) { item ->
                        CartItemRow(
                            cartItem = item,
                            onQuantityChange = { qty -> /* Update quantity */ },
                            onRemove = { /* Remove item */ }
                        )
                    }
                }
            }
        }
    }
}

data class Totals(val subtotal: Double, val tax: Double, val total: Double)

@Composable
fun CartItemRow(
    cartItem: CartItem,
    onQuantityChange: (Int) -> Unit,
    onRemove: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cartItem.productName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = cartItem.productCode,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "KES ${"%.2f".format(cartItem.unitPrice)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.width(200.dp)) {
                // Quantity Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(48.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onQuantityChange((cartItem.quantity - 1).coerceAtLeast(1)) },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(Icons.Default.Remove, null, Modifier.size(20.dp))
                    }
                    Text(
                        text = "${cartItem.quantity}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    IconButton(
                        onClick = { onQuantityChange(cartItem.quantity + 1) },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(Icons.Default.Add, null, Modifier.size(20.dp))
                    }
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "KES ${"%.2f".format(cartItem.subtotal)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onRemove) {
                        Icon(
                            Icons.Default.Delete,
                            "Remove",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CartBottomBar(totals: Totals, onCheckout: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        tonalElevation = 8.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Subtotal", style = MaterialTheme.typography.titleMedium)
                Text("KES ${"%.2f".format(totals.subtotal)}", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Tax (16%)")
                Text("KES ${"%.2f".format(totals.tax)}")
            }
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("TOTAL", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(
                    "KES ${"%.2f".format(totals.total)}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Button(
                onClick = onCheckout,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .height(56.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Payment, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Proceed to Checkout", fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun EmptyCartState(onAddProducts: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Default.ShoppingCart,
                null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.outline
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Your cart is empty",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Add products to get started",
                color = MaterialTheme.colorScheme.outline
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onAddProducts) {
                Text("Browse Products")
            }
        }
    }
}

private fun calculateTotals(items: List<CartItem>): Totals {
    val subtotal = items.sumOf { it.subtotal }
    val tax = subtotal * 0.16
    val total = subtotal + tax
    return Totals(subtotal, tax, total)
}