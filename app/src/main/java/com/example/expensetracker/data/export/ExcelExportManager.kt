package com.example.expensetracker.data.export

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.expensetracker.ui.model.Transaction
import com.example.expensetracker.ui.model.TransactionType
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExcelExportManager {

    fun exportAndShareTransactions(
        context: Context,
        transactions: List<Transaction>,
        totalIncome: Double,
        totalExpense: Double,
        netBalance: Double,
        currencySymbol: String = "$",
        accountHolder: String = "Account Holder"
    ) {
        if (transactions.isEmpty()) {
            Toast.makeText(context, "No transactions available to export", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val exportDir = File(context.cacheDir, "exports")
            if (!exportDir.exists()) {
                exportDir.mkdirs()
            }

            val fileDateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
            val displayDateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val currentDateStr = displayDateFormat.format(Date())
            val fileName = "PouchPals_Statement_${fileDateFormat.format(Date())}.csv"
            val file = File(exportDir, fileName)

            val fos = FileOutputStream(file)
            // Write UTF-8 Byte Order Mark (BOM) so Microsoft Excel opens it cleanly in columns
            fos.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))

            val writer = OutputStreamWriter(fos, Charsets.UTF_8)
            val csvBuilder = StringBuilder()

            // Header Summary Section for Excel
            csvBuilder.append("EXPENSE TRACKER FINANCIAL STATEMENT\n")
            csvBuilder.append("Export Date:,${escapeCsv(currentDateStr)}\n")
            csvBuilder.append("Account Holder:,${escapeCsv(accountHolder)}\n")
            csvBuilder.append("Total Income:,$currencySymbol${String.format(Locale.US, "%.2f", totalIncome)}\n")
            csvBuilder.append("Total Expenses:,$currencySymbol${String.format(Locale.US, "%.2f", totalExpense)}\n")
            csvBuilder.append("Net Balance:,$currencySymbol${String.format(Locale.US, "%.2f", netBalance)}\n")
            csvBuilder.append("\n")

            // Table Header Row
            csvBuilder.append("Transaction ID,Date & Time,Title,Details / Subtitle,Category,Type,Amount ($currencySymbol)\n")

            // Table Data Rows
            transactions.forEach { t ->
                val typeLabel = if (t.type == TransactionType.INCOME) "INCOME" else "EXPENSE"
                val amountStr = if (t.type == TransactionType.INCOME) {
                    "+${String.format(Locale.US, "%.2f", t.amount)}"
                } else {
                    "-${String.format(Locale.US, "%.2f", t.amount)}"
                }

                csvBuilder.append("${escapeCsv(t.id)},")
                    .append("${escapeCsv(t.date)},")
                    .append("${escapeCsv(t.title)},")
                    .append("${escapeCsv(t.subtitle)},")
                    .append("${escapeCsv(t.category)},")
                    .append("${escapeCsv(typeLabel)},")
                    .append("${escapeCsv(amountStr)}\n")
            }

            writer.write(csvBuilder.toString())
            writer.flush()
            writer.close()
            fos.close()

            // Generate FileProvider Content URI
            val authority = "${context.packageName}.fileprovider"
            val fileUri = FileProvider.getUriForFile(context, authority, file)

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/comma-separated-values"
                putExtra(Intent.EXTRA_STREAM, fileUri)
                putExtra(Intent.EXTRA_SUBJECT, "PouchPals Excel Statement")
                putExtra(Intent.EXTRA_TEXT, "Attached is your exported PouchPals financial statement.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "Open / Share Excel Statement")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)

            Toast.makeText(context, "PouchPals statement generated successfully!", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Export failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    private fun escapeCsv(value: String): String {
        return if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}
