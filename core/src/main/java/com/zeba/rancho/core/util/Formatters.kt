package com.zeba.rancho.core.util

import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object Formatters {
    private val locale: Locale = Locale.forLanguageTag("es-MX")
    private val shortDateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", locale)
    private val dayMonthFormatter = DateTimeFormatter.ofPattern("d MMM", locale)
    private val weekdayFormatter = DateTimeFormatter.ofPattern("EEE", locale)
    private val longDateFormatter = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", locale)

    fun currency(value: Double): String = NumberFormat.getCurrencyInstance(locale).format(value)

    /** Moneda sin decimales para tarjetas compactas. */
    fun currencyCompact(value: Double): String =
        NumberFormat.getCurrencyInstance(locale).apply { maximumFractionDigits = 0 }.format(value)

    fun parseDate(iso: String?): LocalDate? =
        iso?.takeIf { it.isNotBlank() }?.let { runCatching { LocalDate.parse(it.take(10)) }.getOrNull() }

    fun shortDate(iso: String?): String = parseDate(iso)?.format(shortDateFormatter) ?: "—"

    fun shortDate(date: LocalDate?): String = date?.format(shortDateFormatter) ?: ""

    fun dayMonth(iso: String?): String = parseDate(iso)?.format(dayMonthFormatter) ?: "—"

    fun weekday(iso: String?): String =
        parseDate(iso)?.format(weekdayFormatter)?.replaceFirstChar { it.uppercase() } ?: "—"

    fun todayLong(): String =
        LocalDate.now().format(longDateFormatter).replaceFirstChar { it.uppercase() }

    fun greeting(): String = when (LocalDateTime.now().hour) {
        in 5..11 -> "Buenos días"
        in 12..18 -> "Buenas tardes"
        else -> "Buenas noches"
    }

    fun firstName(fullName: String): String = fullName.trim().substringBefore(' ').ifBlank { fullName }

    fun initials(fullName: String): String =
        fullName.trim().split(' ').filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercase() }.ifBlank { "?" }

    fun weight(kg: Double?): String = kg?.let { "${it.toBigDecimal().stripTrailingZeros().toPlainString()} kg" } ?: "—"
}
