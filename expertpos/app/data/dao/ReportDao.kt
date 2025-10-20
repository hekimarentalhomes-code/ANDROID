package com.expertpos.app.data.dao

import android.content.ContentValues
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.Report
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * ReportDao - SQLite Implementation
 */
class ReportDao(private val dbHelper: POSDatabaseHelper) {

    // ===================================================================
    // READ OPERATIONS
    // ===================================================================
    
    /** Get report by ID */
    fun getReportById(reportId: Long): Report? {
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        return try {
            val query = "SELECT * FROM reports WHERE id = ? LIMIT 1"
            cursor = db.rawQuery(query, arrayOf(reportId.toString()))
            
            if (cursor.moveToFirst()) {
                cursorToReport(cursor)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            cursor?.close()
        }
    }
    
    /** Get all reports by type */
    fun getReportsByType(type: String, sysNo: Long): Flow<List<Report>> = flow {
        val reports = mutableListOf<Report>()
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
        
        try {
            val query = "SELECT * FROM reports WHERE type = ? AND sys_no = ? ORDER BY generated_at DESC"
            cursor = db.rawQuery(query, arrayOf(type, sysNo.toString()))
            
            while (cursor.moveToNext()) {
                reports.add(cursorToReport(cursor))
            }
            emit(reports)
        } catch (e: Exception) {
            emit(emptyList())
        } finally {
            cursor?.close()
        }
    }

    // ===================================================================
    // WRITE OPERATIONS
    // ===================================================================
    
    /** Insert report */
    fun insertReport(report: Report): Long {
        val db = dbHelper.writableDatabase
        return db.insertWithOnConflict(
            "reports",
            null,
            reportToContentValues(report),
            android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    // ===================================================================
    // HELPER METHODS
    // ===================================================================
    
    private fun cursorToReport(cursor: android.database.Cursor): Report {
        return Report(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
            type = cursor.getString(cursor.getColumnIndexOrThrow("type")) ?: "",
            title = cursor.getString(cursor.getColumnIndexOrThrow("title")) ?: "",
            content = cursor.getString(cursor.getColumnIndexOrThrow("content")) ?: "",
            startDate = cursor.getString(cursor.getColumnIndexOrThrow("start_date")) ?: "",
            endDate = cursor.getString(cursor.getColumnIndexOrThrow("end_date")) ?: "",
            generatedBy = cursor.getLong(cursor.getColumnIndexOrThrow("generated_by")),
            generatedAt = cursor.getString(cursor.getColumnIndexOrThrow("generated_at")) ?: "",
            sysNo = cursor.getLong(cursor.getColumnIndexOrThrow("sys_no"))
        )
    }
    
    private fun reportToContentValues(report: Report): ContentValues {
        return ContentValues().apply {
            put("id", report.id)
            put("type", report.type)
            put("title", report.title)
            put("content", report.content)
            put("start_date", report.startDate)
            put("end_date", report.endDate)
            put("generated_by", report.generatedBy)
            put("generated_at", report.generatedAt)
            put("sys_no", report.sysNo)
        }
    }
    
    private fun getCurrentTimestamp(): String {
        return java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
            .format(java.util.Date())
        }
    
    fun close() {
        dbHelper.close()
    }
}