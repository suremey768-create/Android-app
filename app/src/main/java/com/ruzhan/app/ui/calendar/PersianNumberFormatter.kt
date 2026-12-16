package com.ruzhan.app.ui.calendar

/**
 * Formats numeric values with Persian digits and preserves their left-to-right
 * order when embedded in right-to-left Persian text.
 */
internal object PersianNumberFormatter {
    fun digits(value: Int): String =
        value.toString().map { digit ->
            if (digit in '0'..'9') ('۰'.code + (digit - '0')).toChar() else digit
        }.joinToString(separator = "")

    fun isolate(value: Int): String = "\u2066${digits(value)}\u2069"
}
