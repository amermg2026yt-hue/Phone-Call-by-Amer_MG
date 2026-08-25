package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Formatters {
    fun formatDuration(seconds: Int): String {
        val hrs = seconds / 3600
        val mins = (seconds % 3600) / 60
        val secs = seconds % 60
        return if (hrs > 0) {
            String.format(Locale.getDefault(), "%02d:%02d:%02d", hrs, mins, secs)
        } else {
            String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
        }
    }

    fun formatRelativeTime(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp

        val calNow = Calendar.getInstance().apply { timeInMillis = now }
        val calThen = Calendar.getInstance().apply { timeInMillis = timestamp }

        val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
        val dateFormat = SimpleDateFormat("MMM d", Locale.getDefault())

        return when {
            diff < 60 * 1000L -> "Just now"
            calNow.get(Calendar.YEAR) == calThen.get(Calendar.YEAR) &&
                    calNow.get(Calendar.DAY_OF_YEAR) == calThen.get(Calendar.DAY_OF_YEAR) -> {
                "Today, ${timeFormat.format(Date(timestamp))}"
            }
            calNow.get(Calendar.YEAR) == calThen.get(Calendar.YEAR) &&
                    calNow.get(Calendar.DAY_OF_YEAR) - calThen.get(Calendar.DAY_OF_YEAR) == 1 -> {
                "Yesterday, ${timeFormat.format(Date(timestamp))}"
            }
            else -> {
                "${dateFormat.format(Date(timestamp))}, ${timeFormat.format(Date(timestamp))}"
            }
        }
    }

    fun formatPhoneNumber(input: String): String {
        val digits = input.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
        if (digits.startsWith("+") || digits.contains("*") || digits.contains("#")) {
            return digits
        }
        val clean = digits.filter { it.isDigit() }
        return when {
            clean.length == 10 -> "(${clean.substring(0, 3)}) ${clean.substring(3, 6)}-${clean.substring(6)}"
            clean.length == 11 && clean.startsWith("1") -> "+1 (${clean.substring(1, 4)}) ${clean.substring(4, 7)}-${clean.substring(7)}"
            clean.length == 7 -> "${clean.substring(0, 3)}-${clean.substring(3)}"
            clean.length == 3 -> clean
            else -> digits
        }
    }

    // T9 Key mapping for predictive search
    private val t9Map = mapOf(
        '2' to listOf('a', 'b', 'c'),
        '3' to listOf('d', 'e', 'f'),
        '4' to listOf('g', 'h', 'i'),
        '5' to listOf('j', 'k', 'l'),
        '6' to listOf('m', 'n', 'o'),
        '7' to listOf('p', 'q', 'r', 's'),
        '8' to listOf('t', 'u', 'v'),
        '9' to listOf('w', 'x', 'y', 'z')
    )

    fun matchesT9(contactName: String, contactPhone: String, dialerDigits: String): Boolean {
        if (dialerDigits.isEmpty()) return false
        val cleanPhone = contactPhone.filter { it.isDigit() }
        if (cleanPhone.contains(dialerDigits)) return true

        val lowerName = contactName.lowercase(Locale.getDefault())
        // Check if words in name match T9 sequence
        val nameWords = lowerName.split(" ", "-", "_", ".")
        for (word in nameWords) {
            if (wordMatchesT9Prefix(word, dialerDigits)) return true
        }
        return wordMatchesT9Prefix(lowerName, dialerDigits)
    }

    private fun wordMatchesT9Prefix(word: String, digits: String): Boolean {
        if (word.length < digits.length) return false
        for (i in digits.indices) {
            val d = digits[i]
            val validChars = t9Map[d] ?: listOf(d)
            if (word[i] !in validChars) return false
        }
        return true
    }
}
