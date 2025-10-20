package com.expertpos.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.expertpos.app.data.repository.ApiRepository
import com.expertpos.app.data.repository.BackupRepository
import com.expertpos.app.data.repository.SettingsRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settingsRepository: SettingsRepository,
    backupRepository: BackupRepository,
    apiRepository: ApiRepository,
    sysNo: Long
) {
    var cloudSyncEnabled by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        val syncSetting = settingsRepository.getSettingByKey("cloud_sync_enabled", sysNo)
        cloudSyncEnabled = syncSetting?.value?.toBoolean() ?: false
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Settings") })
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                SettingsSection(title = "Store Settings") {
                    SettingItem(
                        title = "Store Name",
                        description = "ExpertPOS Store",
                        icon = Icons.Default.Store
                    )
                    SettingItem(
                        title = "Tax Rate",
                        description = "16%",
                        icon = Icons.Default.AttachMoney
                    )
                }
            }
            
            item {
                SettingsSection(title = "Backup & Sync") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Cloud Sync",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Sync data to cloud automatically",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = cloudSyncEnabled,
                            onCheckedChange = { enabled ->
                                cloudSyncEnabled = enabled
                                // Save setting
                            }
                        )
                    }
                    
                    Button(
                        onClick = { backupRepository.createBackup("manual", sysNo) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row {
                            Icon(Icons.Default.Backup, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Create Backup")
                        }
                    }
                }
            }
            
            item {
                SettingsSection(title = "Payment Methods") {
                    SettingItem(
                        title = "Cash",
                        description = "💵 Cash Payments",
                        icon = Icons.Default.Payment
                    )
                    SettingItem(
                        title = "M-Pesa",
                        description = "📱 Mobile Money",
                        icon = Icons.Default.Phone
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column {
            Text(
                text = title,
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Divider()
            Column(content = content)
        }
    }
}

@Composable
fun SettingItem(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(description) },
        leadingContent = {
            Icon(icon, contentDescription = null)
        },
        modifier = Modifier.fillMaxWidth()
    )
}