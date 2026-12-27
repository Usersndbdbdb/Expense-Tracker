package com.tj.expensetracker.importstatement

import com.tj.expensetracker.util.CurrencyFormatter
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ParsedStatementTransaction(
    val rawLine: String,
    val timestamp: Long,
    val amountPaise: Long,
    val type: String, // "Income" or "Expense"
    val category: String,
    val account: String,
    val note: String?,
    val referenceId: String?,
    val isDuplicate: Boolean = false,
    val isSelected: Boolean = true
)

data class StatementImportPreview(
    val totalDetected: Int,
    val validCount: Int,
    val duplicateCount: Int,
    val totalIncomePaise: Long,
    val totalExpensePaise: Long,
    val transactions: List<ParsedStatementTransaction>
)

object StatementParser {

    fun parseCsvStatement(
        inputStream: InputStream,
        existingReferenceIds: Set<String> = emptySet()
    ): StatementImportPreview {
        val reader = BufferedReader(InputStreamReader(inputStream, StandardCharsets.UTF_8))
        val lines = reader.readLines()

        if (lines.isEmpty()) {
            return StatementImportPreview(0, 0, 0, 0L, 0L, emptyList())
        }

        val parsedList = mutableListOf<ParsedStatementTransaction>()

        val dateFormats = listOf(
            // PhonePe & GPay Date-Time Formats
            SimpleDateFormat("MMM dd, yyyy hh:mm:ss a", Locale.US),
            SimpleDateFormat("MMM dd, yyyy, hh:mm:ss a", Locale.US),
            SimpleDateFormat("MMM dd, yyyy hh:mm a", Locale.US),
            SimpleDateFormat("MMM dd, yyyy, hh:mm a", Locale.US),
            SimpleDateFormat("MMM d, yyyy hh:mm:ss a", Locale.US),
            SimpleDateFormat("MMM d, yyyy, hh:mm:ss a", Locale.US),
            SimpleDateFormat("MMM d, yyyy hh:mm a", Locale.US),
            SimpleDateFormat("MMM d, yyyy, hh:mm a", Locale.US),
            SimpleDateFormat("dd MMM yyyy, hh:mm:ss a", Locale.US),
            SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US),
            SimpleDateFormat("dd MMM yyyy hh:mm a", Locale.US),
            SimpleDateFormat("dd-MMM-yyyy, hh:mm a", Locale.US),
            SimpleDateFormat("dd-MMM-yyyy hh:mm a", Locale.US),

            // PhonePe & Bank Date-Only Formats
            SimpleDateFormat("MMM dd, yyyy", Locale.US),
            SimpleDateFormat("MMM d, yyyy", Locale.US),
            SimpleDateFormat("dd MMM yyyy", Locale.US),
            SimpleDateFormat("d MMM yyyy", Locale.US),
            SimpleDateFormat("dd-MMM-yyyy", Locale.US),
            SimpleDateFormat("dd-MMM-yy", Locale.US),

            // ISO & Numeric Date-Time Formats
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US),
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US),
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US),
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US),
            SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.US),
            SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US),
            SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.US),
            SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.US),

            // Numeric Date-Only Formats
            SimpleDateFormat("yyyy-MM-dd", Locale.US),
            SimpleDateFormat("dd/MM/yyyy", Locale.US),
            SimpleDateFormat("dd-MM-yyyy", Locale.US),
            SimpleDateFormat("dd/MM/yy", Locale.US),
            SimpleDateFormat("dd-MM-yy", Locale.US),
            SimpleDateFormat("yyyy/MM/dd", Locale.US)
        )

        // Find header line
        var headerIndex = -1
        var dateIdx = -1
        var typeIdx = -1
        var amountIdx = -1
        var statusIdx = -1
        var descIdx = -1
        var refIdx = -1

        for (i in 0 until minOf(10, lines.size)) {
            val tokens = parseCsvLine(lines[i])
            val lowerTokens = tokens.map { it.lowercase() }
            if (lowerTokens.any { it.contains("date") || it.contains("time") || it.contains("amount") || it.contains("type") || it.contains("description") }) {
                headerIndex = i
                for (j in lowerTokens.indices) {
                    val t = lowerTokens[j]
                    if (t.contains("date") || t.contains("time") || t.contains("timestamp")) dateIdx = j
                    else if (t.contains("type") || t.contains("transaction type") || t.contains("cr/dr")) typeIdx = j
                    else if (t.contains("amount") || t.contains("value") || t.contains("paid")) amountIdx = j
                    else if (t.contains("status")) statusIdx = j
                    else if (t.contains("description") || t.contains("note") || t.contains("merchant") || t.contains("particulars") || t.contains("remark") || t.contains("biller")) descIdx = j
                    else if (t.contains("ref") || t.contains("reference") || t.contains("txn") || t.contains("transaction id") || t.contains("utr")) refIdx = j
                }
                break
            }
        }

        val dataLines = if (headerIndex != -1) lines.drop(headerIndex + 1) else lines

        for (line in dataLines) {
            if (line.isBlank()) continue
            val tokens = parseCsvLine(line)
            if (tokens.size < 2) continue

            // Ignore failed / cancelled transactions
            if (statusIdx in tokens.indices) {
                val st = tokens[statusIdx].uppercase()
                if (st.contains("FAIL") || st.contains("CANCEL") || st.contains("DECLINE") || st.contains("REJECT")) {
                    continue
                }
            }

            var timestamp = -1L
            var amountPaise = 0L
            var type = "Expense"
            var description = ""
            var referenceId: String? = null

            if (headerIndex != -1) {
                // Header-guided parsing
                if (dateIdx in tokens.indices) {
                    val rawDate = tokens[dateIdx]
                        .replace("\"", "")
                        .replace("IST", "")
                        .replace("UTC", "")
                        .trim()

                    for (fmt in dateFormats) {
                        runCatching {
                            val parsed = fmt.parse(rawDate)
                            if (parsed != null) {
                                timestamp = parsed.time
                            }
                        }
                        if (timestamp != -1L) break
                    }
                }

                if (typeIdx in tokens.indices) {
                    val rawType = tokens[typeIdx].uppercase()
                    if (rawType.contains("INCOME") || rawType.contains("CREDIT") || rawType.contains("RECEIVED") || rawType.startsWith("+")) {
                        type = "Income"
                    }
                }

                if (amountIdx in tokens.indices) {
                    val paise = CurrencyFormatter.rupeesToPaise(tokens[amountIdx].replace("₹", "").replace(",", "").trim())
                    if (paise != null) amountPaise = paise
                }

                if (descIdx in tokens.indices) {
                    description = tokens[descIdx]
                }

                if (refIdx in tokens.indices) {
                    referenceId = tokens[refIdx].ifBlank { null }
                }
            } else {
                // Fallback token scanner
                for (token in tokens) {
                    val clean = token
                        .replace("\"", "")
                        .replace("IST", "")
                        .replace("UTC", "")
                        .trim()

                    if (timestamp == -1L) {
                        for (fmt in dateFormats) {
                            runCatching {
                                val parsed = fmt.parse(clean)
                                if (parsed != null) {
                                    timestamp = parsed.time
                                }
                            }
                            if (timestamp != -1L) break
                        }
                    }

                    if (amountPaise == 0L) {
                        val paise = CurrencyFormatter.rupeesToPaise(clean.replace("₹", "").replace(",", "").trim())
                        if (paise != null && paise > 0L) amountPaise = paise
                    }

                    if (clean.equals("CREDIT", ignoreCase = true) || clean.equals("INCOME", ignoreCase = true) || clean.equals("RECEIVED", ignoreCase = true)) {
                        type = "Income"
                    }

                    if (clean.matches(Regex("^[0-9A-Za-z]{10,24}$")) && referenceId == null) {
                        referenceId = clean
                    } else if (clean.length > 3 && description.isEmpty() && !clean.contains("₹")) {
                        description = clean
                    }
                }
            }

            // Fallback timestamp if parsing fails
            val finalTimestamp = if (timestamp != -1L) timestamp else System.currentTimeMillis()

            if (amountPaise > 0L) {
                val category = if (type == "Income") {
                    if (description.lowercase().contains("salary")) "Salary" else "Other"
                } else {
                    inferCategoryFromDescription(description)
                }

                val refKey = referenceId ?: "TX_${finalTimestamp}_${amountPaise}"
                val isDup = existingReferenceIds.contains(refKey)

                parsedList.add(
                    ParsedStatementTransaction(
                        rawLine = line,
                        timestamp = finalTimestamp,
                        amountPaise = amountPaise,
                        type = type,
                        category = category,
                        account = "UPI",
                        note = description.ifBlank { "Imported Payment" },
                        referenceId = referenceId,
                        isDuplicate = isDup,
                        isSelected = !isDup
                    )
                )
            }
        }

        val totalInc = parsedList.filter { it.type == "Income" && !it.isDuplicate }.sumOf { it.amountPaise }
        val totalExp = parsedList.filter { it.type == "Expense" && !it.isDuplicate }.sumOf { it.amountPaise }
        val dupCount = parsedList.count { it.isDuplicate }

        return StatementImportPreview(
            totalDetected = parsedList.size,
            validCount = parsedList.size - dupCount,
            duplicateCount = dupCount,
            totalIncomePaise = totalInc,
            totalExpensePaise = totalExp,
            transactions = parsedList
        )
    }

    private fun inferCategoryFromDescription(desc: String): String {
        val lower = desc.lowercase()
        return when {
            lower.contains("zomato") || lower.contains("swiggy") || lower.contains("food") || lower.contains("restaurant") || lower.contains("cafe") -> "Food"
            lower.contains("blinkit") || lower.contains("zepto") || lower.contains("mart") || lower.contains("grocery") || lower.contains("supermarket") -> "Groceries"
            lower.contains("uber") || lower.contains("ola") || lower.contains("rapido") || lower.contains("fuel") || lower.contains("petrol") || lower.contains("auto") -> "Travel"
            lower.contains("amazon") || lower.contains("flipkart") || lower.contains("myntra") || lower.contains("retail") -> "Shopping"
            lower.contains("recharge") || lower.contains("jio") || lower.contains("airtel") || lower.contains("wifi") || lower.contains("broadband") -> "Mobile & Internet"
            lower.contains("bill") || lower.contains("electricity") || lower.contains("water") || lower.contains("gas") -> "Bills"
            lower.contains("rent") || lower.contains("house") -> "Housing"
            lower.contains("medical") || lower.contains("pharmacy") || lower.contains("hospital") || lower.contains("doctor") -> "Health"
            lower.contains("movie") || lower.contains("netflix") || lower.contains("hotstar") || lower.contains("cinema") -> "Entertainment"
            else -> "Other"
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        val tokens = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false

        for (ch in line) {
            when (ch) {
                '"' -> inQuotes = !inQuotes
                ',' -> {
                    if (inQuotes) {
                        sb.append(ch)
                    } else {
                        tokens.add(sb.toString().trim())
                        sb.setLength(0)
                    }
                }
                else -> sb.append(ch)
            }
        }
        tokens.add(sb.toString().trim())
        return tokens
    }
}
