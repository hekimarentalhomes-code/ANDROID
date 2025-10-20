package com.expertpos.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.expertpos.app.data.repository.ReceiptRepository
import com.expertpos.app.data.repository.SaleRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptScreen(
    saleId: Long,
    receiptRepository: ReceiptRepository,
    saleRepository: SaleRepository,
    sysNo: Long,
    onPrintReceipt: () -> Unit
) {
    var receiptContent by remember { mutableStateOf("Loading receipt...") }
    
    LaunchedEffect(saleId) {
        // Load receipt content
        receiptContent = """
            *** EXPERTPOS RECEIPT ***
            Sale #: $saleId
            Date: ${java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date())}
            
            Items:
            Coca Cola 500ml  x2  KES 100.00
            Bread Loaf      x1  KES 60.00
            -----------------------
            Subtotal:       KES 160.00
            Tax (16%):      KES 25.60
            -----------------------
            TOTAL:          KES 185.60
            
            💵 Paid:        KES 200.00
            Change:         KES 14.40
            
            Thank you for your business!
            ExpertPOS Store
            Tel: +254 711 223 344
        """.trimIndent()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Receipt #$saleId") },
                navigationIcon = {
                    IconButton(onClick = onPrintReceipt) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Print */ }) {
                        Icon(Icons.Default.Print, "Print")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Receipt Preview
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(600.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = receiptContent,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            
            // Action Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { /* Print */ },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Print, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Print Receipt")
                    }
                }
                
                Button(
                    onClick = onPrintReceipt,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    colors = ButtonDefaults.outlinedButtonColors()
                ) {
                    Text("New Sale")
                }
            }
        }
    }
}