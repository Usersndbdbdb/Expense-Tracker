package com.tj.expensetracker.util

import java.util.Locale

object CurrencyFormatter {

    /**
     * Losslessly converts a rupee string representation into integer paise (Long).
     *
     * Examples:
     * - "1.00" -> 100L
     * - "1.10" -> 110L
     * - "1.25" -> 125L
     * - "99.99" -> 9999L
     * - "1000.50" -> 100050L
     * - "5" -> 500L
     * - "0.05" -> 5L
     *
     * Returns null for invalid, negative, malformed, or >2 decimal inputs.
     */
    fun rupeesToPaise(input: String): Long? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null

        // Must match optional digits, optional single dot, optional 1-2 digits
        if (!trimmed.matches(Regex("^\\d+(\\.\\d{1,2})?$"))) {
            return null
        }

        val parts = trimmed.split(".")
        val rupeesStr = parts[0]
        val rupees = rupeesStr.toLongOrNull() ?: return null

        val paise = if (parts.size == 2) {
            val decimalStr = parts[1]
            when (decimalStr.length) {
                1 -> (decimalStr[0] - '0') * 10L
                2 -> decimalStr.toLongOrNull() ?: return null
                else -> return null
            }
        } else {
            0L
        }

        return try {
            Math.addExact(Math.multiplyExact(rupees, 100L), paise)
        } catch (e: ArithmeticException) {
            null
        }
    }

    /**
     * Formats integer paise into a standard Indian Rupee string using Indian grouping system.
     *
     * Examples:
     * - 12345678L -> "₹1,23,456.78"
     * - 9999L     -> "₹99.99"
     * - 100050L   -> "₹1,000.50"
     * - 100L      -> "₹1.00"
     * - -5000L    -> "-₹50.00"
     */
    fun formatInr(
        amountPaise: Long,
        includeSymbol: Boolean = true,
        showDecimals: Boolean = true
    ): String {
        val isNegative = amountPaise < 0
        val absPaise = if (amountPaise == Long.MIN_VALUE) Long.MAX_VALUE else Math.abs(amountPaise)
        val rupees = absPaise / 100L
        val paise = absPaise % 100L

        val rupeesFormatted = formatIndianRupees(rupees)
        val paiseFormatted = "%02d".format(Locale.US, paise)

        val numberString = if (showDecimals || paise != 0L) {
            "$rupeesFormatted.$paiseFormatted"
        } else {
            rupeesFormatted
        }

        val symbol = if (includeSymbol) "₹" else ""
        val sign = if (isNegative) "-" else ""

        return "$sign$symbol$numberString"
    }

    private fun formatIndianRupees(rupees: Long): String {
        val str = rupees.toString()
        val len = str.length
        if (len <= 3) return str

        val lastThree = str.substring(len - 3)
        val rest = str.substring(0, len - 3)

        val sb = StringBuilder()
        var count = 0
        for (i in rest.length - 1 downTo 0) {
            if (count > 0 && count % 2 == 0) {
                sb.append(',')
            }
            sb.append(rest[i])
            count++
        }

        return sb.reverse().append(',').append(lastThree).toString()
    }
}
