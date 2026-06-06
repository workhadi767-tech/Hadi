package com.example.utils

import android.os.Build
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.util.Calendar

data class HijriDateInfo(
    val day: Int,
    val month: Int,
    val monthName: String,
    val year: Int,
    val formatted: String
)

object TimeUtils {

    val ISLAMIC_MONTHS = arrayOf(
        "Muharram",
        "Safar",
        "Rabi' al-Awwal",
        "Rabi' al-Thani",
        "Jumada al-Awwal",
        "Jumada al-Thani",
        "Rajab",
        "Sha'ban",
        "Ramadan",
        "Shawwal",
        "Dhu al-Qadah",
        "Dhu al-Hijjah"
    )

    val GREGORIAN_MONTHS = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    val DAYS_OF_WEEK = arrayOf(
        "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
    )

    fun getIslamicMonthName(monthNumber: Int): String {
        val idx = (monthNumber - 1).coerceIn(0, 11)
        return ISLAMIC_MONTHS[idx]
    }

    /**
     * Gets the Hijri Date for the current instant.
     */
    fun getHijriDate(): HijriDateInfo {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val hijrahDate = HijrahDate.now()
                val hYear = hijrahDate.get(ChronoField.YEAR)
                val hMonth = hijrahDate.get(ChronoField.MONTH_OF_YEAR)
                val hDay = hijrahDate.get(ChronoField.DAY_OF_MONTH)
                val mName = getIslamicMonthName(hMonth)
                return HijriDateInfo(
                    day = hDay,
                    month = hMonth,
                    monthName = mName,
                    year = hYear,
                    formatted = "$hDay $mName $hYear AH"
                )
            } catch (e: Exception) {
                // Fall back to math logic below
            }
        }

        // Tabular fallback for older Android SDK or internal exceptions
        val cal = Calendar.getInstance()
        val gYear = cal.get(Calendar.YEAR)
        val gMonth = cal.get(Calendar.MONTH) + 1
        val gDay = cal.get(Calendar.DAY_OF_MONTH)

        val (hYear, hMonth, hDay) = calculateTabularHijri(gYear, gMonth, gDay)
        val mName = getIslamicMonthName(hMonth)
        return HijriDateInfo(
            day = hDay,
            month = hMonth,
            monthName = mName,
            year = hYear,
            formatted = "$hDay $mName $hYear AH"
        )
    }

    /**
     * Estimates standard civil Hijri year mapping for any future Gregorian year
     */
    fun estimateHijriYearForGregorianYear(gYear: Int): Int {
        if (gYear < 622) return 0
        // Tabular formula: Hijri Era epoch starts in Greg 622
        return Math.floor((gYear - 621.57) * 365.2422 / 354.367).toInt()
    }

    /**
     * Conversion based on high-precision Julian Day and Tabular Islamic Calendar
     */
    fun calculateTabularHijri(gYear: Int, gMonth: Int, gDay: Int): Triple<Int, Int, Int> {
        var y = gYear
        var m = gMonth
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = Math.floor(y / 100.0)
        val b = 2 - a + Math.floor(a / 4.0)
        val jd = Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + gDay + b - 1524.5

        val l = jd - 1948440 + 10632
        val n = Math.floor((l - 1) / 10631.0)
        val remainder1 = l - (10631 * n)
        val j = Math.floor((10631 - remainder1) / 30.0)
        val remainder2 = remainder1 + j - 10631
        var hijriYear = (30 * n) + 30 - Math.floor((10631 - remainder1) / 354.367)
        var hijriMonth = Math.floor((remainder2 + 30) / 29.5)
        var hijriDay = remainder2 - Math.floor(29.5 * hijriMonth) + 1

        if (hijriDay < 1) hijriDay = 1.0
        if (hijriMonth < 1) hijriMonth = 1.0
        if (hijriMonth > 12) {
            hijriMonth = 12.0
        }
        return Triple(hijriYear.toInt(), hijriMonth.toInt(), hijriDay.toInt())
    }
}
