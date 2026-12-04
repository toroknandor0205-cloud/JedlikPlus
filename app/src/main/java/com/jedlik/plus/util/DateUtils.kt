package com.jedlik.plus.util

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

object DateUtils {
    private val hungarianLocale = Locale("hu", "HU")

    fun todayDayOfWeek(): Int {
        val dow = LocalDate.now().dayOfWeek
        return when (dow) {
            DayOfWeek.MONDAY -> 1
            DayOfWeek.TUESDAY -> 2
            DayOfWeek.WEDNESDAY -> 3
            DayOfWeek.THURSDAY -> 4
            DayOfWeek.FRIDAY -> 5
            else -> 1
        }
    }

    fun dayName(dayOfWeek: Int): String = when (dayOfWeek) {
        1 -> "Hétfő"
        2 -> "Kedd"
        3 -> "Szerda"
        4 -> "Csütörtök"
        5 -> "Péntek"
        else -> ""
    }

    fun shortDayName(dayOfWeek: Int): String = when (dayOfWeek) {
        1 -> "H"
        2 -> "K"
        3 -> "Sze"
        4 -> "Cs"
        5 -> "P"
        else -> ""
    }

    fun currentDayName(): String {
        return LocalDate.now().dayOfWeek.getDisplayName(TextStyle.FULL, hungarianLocale)
            .replaceFirstChar { it.uppercase() }
    }

    fun todayIso(): String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

    fun nowMinutes(): Int {
        val now = LocalTime.now()
        return now.hour * 60 + now.minute
    }

    fun isCurrentPeriod(start: String, end: String): Boolean {
        return try {
            val now = LocalTime.now()
            val s = LocalTime.parse(start)
            val e = LocalTime.parse(end)
            !now.isBefore(s) && now.isBefore(e)
        } catch (e: Exception) {
            false
        }
    }

    fun minutesUntil(start: String): Long? {
        return try {
            val now = LocalTime.now()
            val s = LocalTime.parse(start)
            if (now.isBefore(s)) {
                java.time.Duration.between(now, s).toMinutes()
            } else null
        } catch (e: Exception) {
            null
        }
    }

    fun weekLabel(weekType: String): String = if (weekType == "A") "A hét" else "B hét"
}
