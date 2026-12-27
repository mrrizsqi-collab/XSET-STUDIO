package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object FormatUtils {
    private val indonesiaLocale: Locale = Locale.Builder()
        .setLanguage("id")
        .setRegion("ID")
        .build()

    fun formatRupiah(amount: Long): String {
        val nf = NumberFormat.getNumberInstance(indonesiaLocale)
        return "Rp ${nf.format(amount)}"
    }

    fun formatRupiahCompact(amount: Long): String {
        return when {
            amount >= 1_000_000_000L -> {
                val valNum = amount / 1_000_000_000.0
                String.format(indonesiaLocale, "Rp %.1f M", valNum)
            }
            amount >= 1_000_000L -> {
                val valNum = amount / 1_000_000.0
                String.format(indonesiaLocale, "Rp %.1f Jt", valNum)
            }
            amount >= 1_000L -> {
                val valNum = amount / 1_000.0
                if (amount % 1_000L == 0L) {
                    "Rp ${amount / 1_000L} Rb"
                } else {
                    String.format(indonesiaLocale, "Rp %.0f Rb", valNum)
                }
            }
            else -> formatRupiah(amount)
        }
    }

    fun formatDigitsOnly(raw: String): String = raw.filter { it.isDigit() }.take(13)

    fun parseAmount(rawDigits: String): Long = rawDigits.filter { it.isDigit() }.toLongOrNull() ?: 0L

    fun formatGroupedNumber(rawDigits: String): String {
        val clean = rawDigits.filter { it.isDigit() }
        if (clean.isEmpty()) return ""
        val number = clean.toLongOrNull() ?: return clean
        val nf = NumberFormat.getNumberInstance(indonesiaLocale)
        return nf.format(number)
    }

    private fun isoFormat(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private fun displayFormat(): SimpleDateFormat =
        SimpleDateFormat("dd MMM yyyy", indonesiaLocale)

    private fun displayShortFormat(): SimpleDateFormat =
        SimpleDateFormat("dd MMM", indonesiaLocale)

    private fun timestampFormat(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)

    private fun fileStampFormat(): SimpleDateFormat =
        SimpleDateFormat("yyyyMMdd_HHmm", Locale.US)

    fun todayIso(): String = isoFormat().format(Date())

    fun nowTimestampIso(): String = timestampFormat().format(Date())

    fun fileTimestamp(): String = fileStampFormat().format(Date())

    fun daysAgoIso(days: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -days)
        return isoFormat().format(cal.time)
    }

    fun startOfCurrentMonthIso(): String {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        return isoFormat().format(cal.time)
    }

    fun formatDisplayDate(isoDate: String): String {
        return try {
            val today = todayIso()
            val yesterday = daysAgoIso(1)
            when (isoDate) {
                today -> "Hari ini (${formatShortDate(isoDate)})"
                yesterday -> "Kemarin (${formatShortDate(isoDate)})"
                else -> {
                    val parsed = isoFormat().parse(isoDate) ?: return isoDate
                    displayFormat().format(parsed)
                }
            }
        } catch (_: Exception) {
            isoDate
        }
    }

    fun formatShortDate(isoDate: String): String {
        return try {
            val parsed = isoFormat().parse(isoDate) ?: return isoDate
            displayShortFormat().format(parsed)
        } catch (_: Exception) {
            isoDate
        }
    }

    fun isoToUtcMillis(isoDate: String): Long {
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            fmt.parse(isoDate)?.time ?: System.currentTimeMillis()
        } catch (_: Exception) {
            System.currentTimeMillis()
        }
    }

    fun utcMillisToIso(millis: Long): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return fmt.format(Date(millis))
    }

    fun currentMonthLabel(): String {
        return SimpleDateFormat("MMMM yyyy", indonesiaLocale).format(Date())
    }
}
