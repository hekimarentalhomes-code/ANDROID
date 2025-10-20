package com.expertpos.app.network

import com.expertpos.app.data.entity.Sale
import retrofit2.Response
import retrofit2.http.*
import retrofit2.http.Body
import retrofit2.http.Header

/**
 * API Service Interface
 */
interface ApiService {

    // ===================================================================
    // AUTHENTICATION
    // ===================================================================
    
    @POST("auth/login")
    suspend fun login(
        @Body credentials: LoginRequest,
        @Header("Authorization") apiKey: String
    ): Response<AuthResponse>

    // ===================================================================
    // SALES SYNC
    // ===================================================================
    
    @POST("sales/sync")
    suspend fun syncSales(
        @Body sales: List<Sale>,
        @Header("Authorization") token: String
    ): Response<SyncResponse>

    @GET("sales/{sysNo}/{date}")
    suspend fun getSalesFromCloud(
        @Path("sysNo") sysNo: Long,
        @Path("date") date: String,
        @Header("Authorization") token: String
    ): Response<List<Sale>>

    // ===================================================================
    // M-PESA INTEGRATION
    // ===================================================================
    
    @POST("mpesa/stk-push")
    suspend fun initiateMpesaPayment(
        @Body mpesaRequest: MpesaStkRequest,
        @Header("Authorization") token: String
    ): Response<MpesaResponse>

    @POST("mpesa/callback")
    suspend fun handleMpesaCallback(
        @Body callback: MpesaCallback,
        @Header("Authorization") token: String
    ): Response<Unit>

    // ===================================================================
    // PRODUCTS SYNC
    // ===================================================================
    
    @POST("products/sync")
    suspend fun syncProducts(
        @Body products: List<Product>,
        @Header("Authorization") token: String
    ): Response<SyncResponse>

    // ===================================================================
    // BACKUP
    // ===================================================================
    
    @POST("backup/upload")
    suspend fun uploadBackup(
        @Body backupData: BackupData,
        @Header("Authorization") token: String
    ): Response<BackupResponse>

    @GET("backup/download/{backupId}")
    suspend fun downloadBackup(
        @Path("backupId") backupId: String,
        @Header("Authorization") token: String
    ): Response<BackupData>
}