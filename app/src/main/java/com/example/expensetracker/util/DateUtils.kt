package com.example.expensetracker.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Date helpers. Expenses are stored in local time; the Material 3 date pickers
 * work in UTC midnight millis, so we convert between the two here.
 */
object DateUtils {

    private val utc: TimeZone = TimeZone.getTimeZone("UTC")

    private fun local(millis: Long): Calendar =
        Calendar.getInstance().apply { timeInMillis = millis }

    fun startOfDay(millis: Long): Long = local(millis).apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun endOfDay(millis: Long): Long = local(millis).apply {
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
    }.timeInMillis

    fun startOfCurrentMonth(now: Long = System.currentTimeMillis()): Long =
        startOfDay(local(now).apply { set(Calendar.DAY_OF_MONTH, 1) }.timeInMillis)

    /** Start of the day exactly [months] months before [now]. */
    fun monthsAgo(months: Int, now: Long = System.currentTimeMillis()): Long =
        startOfDay(local(now).apply { add(Calendar.MONTH, -months) }.timeInMillis)

    /** Midday, [days] days before [now] (midday avoids time-zone edge cases). */
    fun daysAgoNoon(days: Int, now: Long = System.currentTimeMillis()): Long =
        local(now).apply {
            add(Calendar.DAY_OF_YEAR, -days)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    /** Local date -> the UTC-midnight millis that the date picker expects. */
    fun localToPickerUtc(localMillis: Long): Long {
        val l = local(localMillis)
        return Calendar.getInstance(utc).apply {
            clear()
            set(l.get(Calendar.YEAR), l.get(Calendar.MONTH), l.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
    }

    /** Date picker UTC millis -> local midday of that calendar day. */
    fun pickerUtcToLocalNoon(utcMillis: Long): Long {
        val u = Calendar.getInstance(utc).apply { timeInMillis = utcMillis }
        return Calendar.getInstance().apply {
            clear()
            set(u.get(Calendar.YEAR), u.get(Calendar.MONTH), u.get(Calendar.DAY_OF_MONTH), 12, 0, 0)
        }.timeInMillis
    }

    fun pickerUtcToLocalStart(utcMillis: Long): Long = startOfDay(pickerUtcToLocalNoon(utcMillis))

    fun pickerUtcToLocalEnd(utcMillis: Long): Long = endOfDay(pickerUtcToLocalNoon(utcMillis))

    fun format(millis: Long): String =
        SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(millis))

    fun formatMoney(amount: Double): String = "\$%.2f".format(amount)
}
