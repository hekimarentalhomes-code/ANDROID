package com.expertpos.app.data.repository

import android.content.Context
import com.expertpos.app.data.dao.BackupDao
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.Backup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BackupRepository(private val context: Context) {
    private val dbHelper = POSDatabaseHelper.getInstance(context)
    private val backupDao = BackupDao(dbHelper)

    // ===================================================================
    // BACKUP OPERATIONS
    // ===================================================================
    
    suspend fun getBackupById(backupId: Long): Backup? = withContext(Dispatchers.IO) {
        backupDao.getBackupById(backupId)
    }
    
    fun getAllBackups(sysNo: Long) = backupDao.getAllBackups(sysNo)
    
    suspend fun createBackup(type: String, sysNo: Long): Long = withContext(Dispatchers.IO) {
        // Generate backup file
        val filePath = generateDatabaseBackup()
        val fileSize = getFileSize(filePath)
        
        val backup = Backup(
            id = 0L,
            type = type,
            filePath = filePath,
            size = fileSize,
            isEncrypted = false, // Implement encryption if needed
            sysNo = sysNo
        )
        
        backupDao.insertBackup(backup)
    }
    
    suspend fun restoreBackup(backupId: Long): Boolean = withContext(Dispatchers.IO) {
        val backup = backupDao.getBackupById(backupId)
        if (backup != null) {
            restoreDatabaseFromFile(backup.filePath)
            true
        } else {
            false
        }
    }
    
    // ===================================================================
    // PRIVATE METHODS
    // ===================================================================
    
    private fun generateDatabaseBackup(): String {
        // Copy database file to external storage
        val dbPath = context.getDatabasePath("expert_pos_database").absolutePath
        val backupPath = context.externalFilesDir(null)?.absolutePath + "/backup_${System.currentTimeMillis()}.db"
        
        java.io.File(dbPath).copyTo(java.io.File(backupPath))
        return backupPath
    }
    
    private fun getFileSize(filePath: String): Long {
        return java.io.File(filePath).length()
    }
    
    private fun restoreDatabaseFromFile(backupPath: String): Boolean {
        try {
            val dbPath = context.getDatabasePath("expert_pos_database").absolutePath
            java.io.File(backupPath).copyTo(java.io.File(dbPath), overwrite = true)
            return true
        } catch (e: Exception) {
            return false
        }
    }

    fun close() {
        backupDao.close()
    }
}