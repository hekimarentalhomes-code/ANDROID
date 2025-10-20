package com.expertpos.app.data.repository

import com.expertpos.app.data.entity.ApiConfig
import com.expertpos.app.network.ApiClient
import com.expertpos.app.network.MpesaStkRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class ApiRepository(private val context: Context) {
    
    private val apiService = ApiClient.apiService
    private val settingsRepository = SettingsRepository(context)
    
    // ===================================================================
    // M-PESA INTEGRATION
    // ===================================================================
    
    suspend fun initiateMpesaPayment(
        phoneNumber: String,
        amount: Double,
        accountReference: String,
        transactionDesc: String,
        sysNo: Long
    ): MpesaResponse? = withContext(Dispatchers.IO) {
        try {
            val config = getApiConfig(sysNo)
            val token = getAuthToken(config)
            
            val request = MpesaStkRequest(
                businessShortCode = config.mpesaShortcode ?: "",
                password = generateMpesaPassword(config),
                timestamp = getCurrentTimestamp(),
                transactionType = "CustomerPayBillOnline",
                amount = amount.toInt(),
                partyA = phoneNumber,
                partyB = config.mpesaShortcode ?: "",
                phoneNumber = phoneNumber,
                callBackURL = "${config.baseUrl}mpesa/callback",
                accountReference = accountReference,
                transactionDesc = transactionDesc
            )
            
            val response = apiService.initiateMpesaPayment(request, "Bearer $token")
            if (response.isSuccessful) {
                response.body()
            } else {
                null
            }
        } catch (e: HttpException) {
            null
        } catch (e: IOException) {
            null
        } catch (e: Exception) {
            null
        }
    }
    
    // ===================================================================
    // CLOUD SYNC
    // ===================================================================
    
    suspend fun syncSalesToCloud(sales: List<Sale>, sysNo: Long): Boolean = 
        withContext(Dispatchers.IO) {
            try {
                val config = getApiConfig(sysNo)
                val token = getAuthToken(config)
                
                val response = apiService.syncSales(sales, "Bearer $token")
                response.isSuccessful
            } catch (e: Exception) {
                false
            }
        }
    
    suspend fun syncProductsToCloud(products: List<Product>, sysNo: Long): Boolean = 
        withContext(Dispatchers.IO) {
            try {
                val config = getApiConfig(sysNo)
                val token = getAuthToken(config)
                
                val response = apiService.syncProducts(products, "Bearer $token")
                response.isSuccessful
            } catch (e: Exception) {
                false
            }
        }
    
    // ===================================================================
    // CLOUD BACKUP
    // ===================================================================
    
    suspend fun uploadBackupToCloud(backupData: BackupData, sysNo: Long): Boolean = 
        withContext(Dispatchers.IO) {
            try {
                val config = getApiConfig(sysNo)
                val token = getAuthToken(config)
                
                val response = apiService.uploadBackup(backupData, "Bearer $token")
                response.isSuccessful
            } catch (e: Exception) {
                false
            }
        }
    
    // ===================================================================
    // PRIVATE METHODS
    // ===================================================================
    
    private suspend fun getApiConfig(sysNo: Long): ApiConfig {
        // Get from settings or create default
        return ApiConfig(
            baseUrl = "https://api.expertpos.cloud/v1/",
            apiKey = "your-api-key",
            mpesaConsumerKey = "your-consumer-key",
            mpesaConsumerSecret = "your-consumer-secret",
            mpesaShortcode = "174379",
            mpesaPasskey = "your-passkey",
            cloudSyncEnabled = true,
            sysNo = sysNo
        )
    }
    
    private suspend fun getAuthToken(config: ApiConfig): String {
        // Implement OAuth2 token refresh
        return "dummy-token" // Replace with real implementation
    }
    
    private fun generateMpesaPassword(config: ApiConfig): String {
        val shortcode = config.mpesaShortcode ?: ""
        val passkey = config.mpesaPasskey ?: ""
        val timestamp = getCurrentTimestamp().replace(":", "").replace("-", "").replace(" ", "")
        val data = shortcode + passkey + timestamp
        return data // Base64 encode in production
    }
    
    private fun getCurrentTimestamp(): String {
        return java.text.SimpleDateFormat("yyyyMMddHHmmss", java.util.Locale.getDefault())
            .format(java.util.Date())
    }
}