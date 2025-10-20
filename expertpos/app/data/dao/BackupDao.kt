package com.expertpos.app.data.dao

import android.content.ContentValues
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.Backup
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * BackupDao - SQLite Implementation for tracking backups
 */
class BackupDao(private val dbHelper: POSDatabaseHelper) {

    // ===================================================================
    // READ OPERATIONS
    // ===================================================================
    
    /** Get backup by ID */
    fun getBackupById(backupId: Long): Backup? {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        return try {
            val query = "SELECT * FROM backups WHERE id = ? LIMIT 1"
            cursor = db.rawQuery(query, arrayOf(backupId.toString()))
            
            if (cursor.moveToFirst()) {
                cursorToBackup(cursor)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            cursor?.close()
        }
    }
    
    /** Get all backups */
    fun getAllBackups(sysNo: Long): Flow<List<Backup>> = flow {
        val backups = mutableListOf<Backup>()
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        try {
            val query = "SELECT * FROM backups WHERE sys_no = ? ORDER BY created_at DESC"
            cursor = db.rawQuery(query, arrayOf(sysNo.toString()))
            
            while (cursor.moveToNext()) {
                backups.add(cursorToBackup(cursor))
            }
            emit(backups)
        } catch (e: Exception) {
            emit(emptyList())
        } finally {
            cursor?.close()
        }
    }

    // ===================================================================
    // WRITE OPERATIONS
    // ===================================================================
    
    /** Insert backup record */
    fun insertBackup(backup: Backup): Long {
        val db = dbHelper.writableDatabase
        return db.insertWithOnConflict(
            "backups",
            null,
            backupToContentValues(backup),
            android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    // ===================================================================
    // HELPER METHODS
    // ===================================================================
    
    private fun cursorToBackup(cursor: android.database.Cursor): Backup {
        return Backup(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
            type = cursor.getString(cursor.getColumnIndexOrThrow("type")) ?: "full",
            filePath = cursor.getString(cursor.getColumnIndexOrThrow("file_path")) ?: "",
            size = cursor.getLong(cursor.getColumnIndexOrThrow("size")),
            isEncrypted = cursor.getInt(cursor.getColumnIndexOrThrow("is_encrypted")) == 1,
            notes = cursor.getString(cursor.getColumnIndexOrThrow("notes")),
            createdAt = cursor.getString(cursor.getColumnIndexOrThrow("created_at")) ?: "",
            sysNo = cursor.getLong(cursor.getColumnIndexOrThrow("sys_no"))
        )
    }
    
    private fun backupToContentValues(backup: Backup): ContentValues {
        return ContentValues().apply {
            put("id", backup.id)
            put("type", backup.type)
            put("file_path", backup.filePath)
            put("size", backup.size)
            put("is_encrypted", if (backup.isEncrypted) 1 else 0)
            put("notes", backup.notes)
            put("created_at", backup.createdAt)
            put("sys_no", backup.sysNo)
        }
    }
    
    fun close() {
        dbHelper.close()
    }
}