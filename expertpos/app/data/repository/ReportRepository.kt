package com.expertpos.app.data.repository

import android.content.Context
import com.expertpos.app.data.dao.ReportDao
import com.expertpos.app.data.database.POSDatabaseHelper
import com.expertpos.app.data.entity.Report
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ReportRepository(private val context: Context) {
    private val dbHelper = POSDatabaseHelper.getInstance(context)
    private val reportDao = ReportDao(dbHelper)

    // ===================================================================
    // REPORT OPERATIONS
    // ===================================================================
    
    suspend fun getReportById(reportId: Long): Report? = withContext(Dispatchers.IO) {
        reportDao.getReportById(reportId)
    }
    
    fun getReportsByType(type: String, sysNo: Long) = reportDao.getReportsByType(type, sysNo)
    
    suspend fun saveReport(report: Report): Long = withContext(Dispatchers.IO) {
        reportDao.insertReport(report)
    }
    
    // ===================================================================
    // ANALYTICS METHODS
    // ===================================================================
    
    /** Generate daily sales report */
    suspend fun generateDailySalesReport(date: String, sysNo: Long): Report {
        val sales = saleRepository.getSalesByDate(date, date, sysNo).first()
        
        val content = buildString {
            append("Daily Sales Report - $date\n")
            append("Total Sales: ${sales.size}\n")
            append("Total Amount: ${sales.sumOf { it.totalAmount }}\n")
            append("Total Paid: ${sales.sumOf { it.paidAmount }}\n")
            // Add more details
        }
        
        val report = Report(
            id = 0L,
            type = "sales_daily",
            title = "Daily Sales - $date",
            content = content,
            startDate = date,
            endDate = date,
            generatedBy = currentUserId,
            sysNo = sysNo
        )
        
        saveReport(report)
        return report
    }

    // More report generation methods...

    fun close() {
        reportDao.close()
    }
}