package com.utb.subscriptionmanager.ui.stats

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.utb.subscriptionmanager.R
import com.utb.subscriptionmanager.domain.Subscription
import com.utb.subscriptionmanager.ui.common.labelRes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

object CsvExporter {

    private const val EXPORTS_DIR = "exports"
    private const val EXPORT_FILE_NAME = "predplatna.csv"
    private const val UTF8_BOM = "\uFEFF"

    suspend fun exportAndShare(
        context: Context,
        subscriptions: List<Subscription>
    ): Boolean {
        val file = try {
            withContext(Dispatchers.IO) {
                val exportsDir = File(context.cacheDir, EXPORTS_DIR).apply { mkdirs() }
                val targetFile = File(exportsDir, EXPORT_FILE_NAME)
                val csvContent = buildCsv(context, subscriptions)
                targetFile.writeText(csvContent, Charsets.UTF_8)
                targetFile
            }
        } catch (_: Exception) {
            return false
        }

        return try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.stats_export_share_subject))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(
                Intent.createChooser(
                    shareIntent,
                    context.getString(R.string.stats_export_chooser_title)
                )
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun buildCsv(context: Context, subscriptions: List<Subscription>): String {
        val header = listOf(
            context.getString(R.string.csv_header_name),
            context.getString(R.string.csv_header_price),
            context.getString(R.string.csv_header_currency),
            context.getString(R.string.csv_header_period),
            context.getString(R.string.csv_header_next_date),
            context.getString(R.string.csv_header_category),
            context.getString(R.string.csv_header_note)
        )

        return buildString {
            append(UTF8_BOM)
            appendLine(header.joinToString(separator = ",") { escapeCsvField(it) })
            for (sub in subscriptions) {
                val row = listOf(
                    sub.name,
                    String.format(Locale.US, "%.2f", sub.price),
                    sub.currency.name,
                    context.getString(sub.billingPeriod.labelRes()),
                    sub.nextBillingDate.toString(),
                    context.getString(sub.category.labelRes()),
                    sub.note
                )
                appendLine(row.joinToString(separator = ",") { escapeCsvField(it) })
            }
        }
    }

    private fun escapeCsvField(value: String): String {
        return if (value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}
