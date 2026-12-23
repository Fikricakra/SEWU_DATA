package com.example.sewu_data.data.export

/** Data transfer object used by the PDF and Excel report exporters. */
data class ReportExportRow(
    val label: String,
    val transactionCount: Int,
    val keping: Long,
    val omzet: Long,
    val deduction: Long,
    val netIncome: Long
)

data class ReportExportData(
    val title: String,
    val filterDescription: String,
    val generatedAt: String,
    val rows: List<ReportExportRow>,
    val totalTransactions: Int,
    val totalKeping: Long,
    val totalOmzet: Long,
    val totalDeduction: Long,
    val totalNetIncome: Long
)
