package com.example.solstice.widget

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.*

data class SolarTimes(
    val sunrise: LocalTime?,
    val sunset: LocalTime?,
    val goldenEvening: LocalTime?,
    val daylightMinutes: Int
) {
    val daylightFormatted: String
        get() = "${daylightMinutes / 60}h ${daylightMinutes % 60}m"
}

/**
 * Offline NOAA solar calculator — zero API keys or internet requests required.
 */
object SolarCalculator {

    fun calculate(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        zoneId: ZoneId
    ): SolarTimes {
        val offsetMin = zoneId.rules.getOffset(date.atStartOfDay(zoneId).toInstant()).totalSeconds / 60.0
        val jd = toJulianDay(date.year, date.monthValue, date.dayOfMonth) + 0.5 - offsetMin / 1440.0
        val t = (jd - 2451545.0) / 36525.0

        val l0 = normalizeDeg(280.46646 + t * (36000.76983 + 0.0003032 * t))
        val m = 357.52911 + t * (35999.05029 - 0.0001537 * t)
        val e = 0.016708634 - t * (0.000042037 + 0.0000001267 * t)

        val mRad = Math.toRadians(m)
        val c = sin(mRad) * (1.914602 - t * (0.004817 + 0.000014 * t)) +
            sin(2 * mRad) * (0.019993 - 0.000101 * t) +
            sin(3 * mRad) * 0.000289

        val omega = 125.04 - 1934.136 * t
        val lambda = (l0 + c) - 0.00569 - 0.00478 * sin(Math.toRadians(omega))
        val obliq = 23.0 + (26.0 + (21.448 - t * 46.815) / 60.0) / 60.0 +
            0.00256 * cos(Math.toRadians(omega))

        val declRad = asin(sin(Math.toRadians(obliq)) * sin(Math.toRadians(lambda)))
        val y = tan(Math.toRadians(obliq / 2.0)).pow(2)
        val l0Rad = Math.toRadians(l0)

        val eqTime = 4.0 * Math.toDegrees(
            y * sin(2 * l0Rad) -
                2 * e * sin(mRad) +
                4 * e * y * sin(mRad) * cos(2 * l0Rad) -
                0.5 * y * y * sin(4 * l0Rad) -
                1.25 * e * e * sin(2 * mRad)
        )

        val solarNoonMin = 720.0 - 4.0 * longitude - eqTime + offsetMin
        val haRise = hourAngleDeg(latitude, declRad, 90.833)
        val haGolden = hourAngleDeg(latitude, declRad, 84.0)

        val sunrise = haRise?.let { minutesToLocalTime(solarNoonMin - it * 4.0) }
        val sunset = haRise?.let { minutesToLocalTime(solarNoonMin + it * 4.0) }
        val goldenEve = haGolden?.let { minutesToLocalTime(solarNoonMin + it * 4.0) }
        val daylightMin = haRise?.let { (it * 8.0).roundToInt() } ?: 0

        return SolarTimes(
            sunrise = sunrise,
            sunset = sunset,
            goldenEvening = goldenEve,
            daylightMinutes = daylightMin
        )
    }

    fun nextEventLabel(now: LocalTime, solar: SolarTimes): String {
        val nowMin = now.hour * 60 + now.minute
        val riseMin = solar.sunrise?.let { it.hour * 60 + it.minute } ?: return "Polar day"
        val setMin = solar.sunset?.let { it.hour * 60 + it.minute } ?: return "Polar day"

        val (label, diff) = when {
            nowMin < riseMin -> "Sunrise" to (riseMin - nowMin)
            nowMin < setMin -> "Sunset" to (setMin - nowMin)
            else -> "Sunrise" to (1440 - nowMin + riseMin)
        }
        return "$label in ${diff / 60}h ${diff % 60}m"
    }

    private fun hourAngleDeg(lat: Double, declRad: Double, zenithDeg: Double): Double? {
        val latRad = Math.toRadians(lat)
        val cosHa = cos(Math.toRadians(zenithDeg)) / (cos(latRad) * cos(declRad)) -
            tan(latRad) * tan(declRad)
        if (cosHa !in -1.0..1.0) return null
        return Math.toDegrees(acos(cosHa))
    }

    private fun toJulianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) { y -= 1; m += 12 }
        val a = y / 100
        val b = 2 - a + a / 4
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun minutesToLocalTime(min: Double): LocalTime {
        val norm = ((min.roundToInt() % 1440) + 1440) % 1440
        return LocalTime.of(norm / 60, norm % 60)
    }

    private fun normalizeDeg(deg: Double): Double = ((deg % 360.0) + 360.0) % 360.0
}
